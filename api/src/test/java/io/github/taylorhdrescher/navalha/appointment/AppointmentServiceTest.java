package io.github.taylorhdrescher.navalha.appointment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.taylorhdrescher.navalha.TestClockConfig;
import io.github.taylorhdrescher.navalha.appointment.AppointmentDtos.AppointmentResponse;
import io.github.taylorhdrescher.navalha.appointment.AppointmentDtos.BookingRequest;
import io.github.taylorhdrescher.navalha.catalog.Barber;
import io.github.taylorhdrescher.navalha.catalog.BarberRepository;
import io.github.taylorhdrescher.navalha.catalog.Offering;
import io.github.taylorhdrescher.navalha.catalog.OfferingRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/**
 * Testes das regras de agendamento com banco de verdade (H2 em memória).
 * "Hoje" nos testes é segunda, 04/01/2027, 08:00 (TestClockConfig).
 */
@SpringBootTest
@ActiveProfiles("test")
@Import(TestClockConfig.class)
class AppointmentServiceTest {

	private static final LocalDate TUESDAY = LocalDate.of(2027, 1, 5);
	private static final LocalDate SUNDAY = LocalDate.of(2027, 1, 10);

	@Autowired
	AppointmentService service;

	@Autowired
	AppointmentRepository appointments;

	@Autowired
	BarberRepository barbers;

	@Autowired
	OfferingRepository offerings;

	Barber barber;
	Offering corte; // 30 minutos
	Offering combo; // 60 minutos

	@BeforeEach
	void setUp() {
		appointments.deleteAll();
		barber = barbers.findByActiveTrueOrderByNameAsc().getFirst();
		List<Offering> all = offerings.findByActiveTrueOrderByPriceCentsAsc();
		corte = all.stream().filter(o -> o.getName().equals("Corte clássico")).findFirst().orElseThrow();
		combo = all.stream().filter(o -> o.getName().equals("Corte + barba")).findFirst().orElseThrow();
	}

	private BookingRequest request(Offering offering, LocalDate date, LocalTime time) {
		return new BookingRequest(barber.getId(), offering.getId(), date, time, "Cliente Teste", "(11) 98765-4321");
	}

	@Test
	void agendaComSucessoEGuardaPrecoETelefoneLimpo() {
		AppointmentResponse booked = service.book(request(corte, TUESDAY, LocalTime.of(10, 0)));

		assertThat(booked.code()).hasSize(22);
		assertThat(booked.status()).isEqualTo("CONFIRMED");
		assertThat(booked.priceCents()).isEqualTo(corte.getPriceCents());
		assertThat(booked.endsAt()).isEqualTo(TUESDAY.atTime(10, 30));
		assertThat(booked.customerPhoneLast4()).isEqualTo("4321");
		assertThat(appointments.findByCode(booked.code()).orElseThrow().getCustomerPhone()).isEqualTo("11987654321");
	}

	@Test
	void horarioMarcadoSomeDaDisponibilidade() {
		service.book(request(combo, TUESDAY, LocalTime.of(10, 0)));

		List<String> free = service.availableSlots(barber.getId(), corte.getId(), TUESDAY);

		assertThat(free).contains("09:30", "11:00");
		assertThat(free).doesNotContain("10:00", "10:15", "10:30", "10:45");
	}

	@Test
	void naoDeixaDoisClientesNoMesmoHorario() {
		service.book(request(corte, TUESDAY, LocalTime.of(10, 0)));

		assertThatThrownBy(() -> service.book(request(combo, TUESDAY, LocalTime.of(9, 30))))
				.isInstanceOf(SlotUnavailableException.class);
	}

	@Test
	void domingoAPassadoEForaDaJanelaNaoTemHorario() {
		assertThat(service.availableSlots(barber.getId(), corte.getId(), SUNDAY)).isEmpty();
		assertThat(service.availableSlots(barber.getId(), corte.getId(), LocalDate.of(2027, 1, 1))).isEmpty();
		assertThat(service.availableSlots(barber.getId(), corte.getId(), LocalDate.of(2027, 3, 1))).isEmpty();

		assertThatThrownBy(() -> service.book(request(corte, SUNDAY, LocalTime.of(10, 0))))
				.isInstanceOf(SlotUnavailableException.class);
	}

	@Test
	void hojeSoAPartirDaAntecedenciaMinima() {
		// Agora são 08:00 e a barbearia abre 09:00: o primeiro horário é 09:00.
		assertThat(service.availableSlots(barber.getId(), corte.getId(), TestClockConfig.NOW.toLocalDate()))
				.first().isEqualTo("09:00");
	}

	@Test
	void horarioForaDaGradeERecusado() {
		assertThatThrownBy(() -> service.book(request(corte, TUESDAY, LocalTime.of(10, 7))))
				.isInstanceOf(SlotUnavailableException.class);
		assertThatThrownBy(() -> service.book(request(combo, TUESDAY, LocalTime.of(18, 30))))
				.isInstanceOf(SlotUnavailableException.class);
	}

	@Test
	void telefoneSemDddERecusado() {
		var bad = new BookingRequest(barber.getId(), corte.getId(), TUESDAY, LocalTime.of(10, 0), "Cliente", "98765-4321");

		assertThatThrownBy(() -> service.book(bad)).isInstanceOf(BusinessRuleException.class);
	}

	@Test
	void clienteCancelaComAntecedenciaEOHorarioVoltaAFicarLivre() {
		AppointmentResponse booked = service.book(request(corte, TUESDAY, LocalTime.of(10, 0)));

		AppointmentResponse cancelled = service.cancelByCustomer(booked.code());

		assertThat(cancelled.status()).isEqualTo("CANCELLED");
		assertThat(cancelled.cancellableByCustomer()).isFalse();
		assertThat(service.availableSlots(barber.getId(), corte.getId(), TUESDAY)).contains("10:00");
	}

	@Test
	void clienteNaoCancelaEmCimaDaHora() {
		// Agora 08:00; horário 09:00 = só 1h de antecedência (mínimo 2h).
		AppointmentResponse booked = service.book(request(corte, TestClockConfig.NOW.toLocalDate(), LocalTime.of(9, 0)));

		assertThat(booked.cancellableByCustomer()).isFalse();
		assertThatThrownBy(() -> service.cancelByCustomer(booked.code())).isInstanceOf(BusinessRuleException.class);
	}

	@Test
	void codigoInexistenteDa404() {
		assertThatThrownBy(() -> service.findByCode("nao-existe")).isInstanceOf(NotFoundException.class);
	}

	@Test
	void agendaDoDiaSomaSoOsConfirmados() {
		service.book(request(corte, TUESDAY, LocalTime.of(9, 0)));
		AppointmentResponse second = service.book(request(combo, TUESDAY, LocalTime.of(14, 0)));
		service.cancelByCustomer(second.code());

		var agenda = service.agenda(TUESDAY);

		assertThat(agenda.appointments()).hasSize(2);
		assertThat(agenda.summary().confirmed()).isEqualTo(1);
		assertThat(agenda.summary().cancelled()).isEqualTo(1);
		assertThat(agenda.summary().expectedRevenueCents()).isEqualTo(corte.getPriceCents());
	}

	/**
	 * O teste mais importante: 10 clientes clicam em "Agendar" no MESMO
	 * horário, no MESMO instante. Só um pode conseguir.
	 */
	@Test
	void dezPedidosSimultaneosParaOMesmoHorarioSoUmGanha() throws Exception {
		int clients = 10;
		Callable<Boolean> attempt = () -> {
			try {
				service.book(request(corte, TUESDAY, LocalTime.of(15, 0)));
				return true;
			} catch (SlotUnavailableException e) {
				return false;
			}
		};

		List<Future<Boolean>> results = new ArrayList<>();
		try (ExecutorService pool = Executors.newFixedThreadPool(clients)) {
			for (int i = 0; i < clients; i++) {
				results.add(pool.submit(attempt));
			}
		}

		long winners = 0;
		for (Future<Boolean> result : results) {
			if (result.get()) {
				winners++;
			}
		}
		assertThat(winners).isEqualTo(1);
		assertThat(appointments.findAgenda(TUESDAY.atTime(15, 0), TUESDAY.atTime(15, 1))).hasSize(1);
	}
}
