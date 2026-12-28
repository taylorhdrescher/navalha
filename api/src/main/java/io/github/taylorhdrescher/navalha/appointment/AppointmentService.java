package io.github.taylorhdrescher.navalha.appointment;

import io.github.taylorhdrescher.navalha.appointment.AppointmentDtos.AdminAppointmentResponse;
import io.github.taylorhdrescher.navalha.appointment.AppointmentDtos.AgendaResponse;
import io.github.taylorhdrescher.navalha.appointment.AppointmentDtos.AppointmentResponse;
import io.github.taylorhdrescher.navalha.appointment.AppointmentDtos.BookingRequest;
import io.github.taylorhdrescher.navalha.appointment.AppointmentDtos.DaySummary;
import io.github.taylorhdrescher.navalha.appointment.SlotCalculator.TimeRange;
import io.github.taylorhdrescher.navalha.catalog.Barber;
import io.github.taylorhdrescher.navalha.catalog.BarberRepository;
import io.github.taylorhdrescher.navalha.catalog.Offering;
import io.github.taylorhdrescher.navalha.catalog.OfferingRepository;
import io.github.taylorhdrescher.navalha.config.ShopProperties;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Regras de negócio dos agendamentos.
 *
 * Os controllers só recebem e devolvem HTTP; quem decide se um horário
 * pode ser marcado é esta classe. Assim a regra fica num lugar só e pode
 * ser testada sem servidor web.
 */
@Service
public class AppointmentService {

	private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");
	private static final SecureRandom RANDOM = new SecureRandom();

	private final AppointmentRepository appointments;
	private final BarberRepository barbers;
	private final OfferingRepository offerings;
	private final ShopProperties shop;
	private final Clock clock;

	public AppointmentService(
			AppointmentRepository appointments,
			BarberRepository barbers,
			OfferingRepository offerings,
			ShopProperties shop,
			Clock clock) {
		this.appointments = appointments;
		this.barbers = barbers;
		this.offerings = offerings;
		this.shop = shop;
		this.clock = clock;
	}

	// ------------------------------------------------------------------
	// Área do cliente
	// ------------------------------------------------------------------

	@Transactional(readOnly = true)
	public List<String> availableSlots(Long barberId, Long offeringId, LocalDate date) {
		Barber barber = barbers.findById(barberId).filter(Barber::isActive)
				.orElseThrow(() -> new NotFoundException("Barbeiro não encontrado."));
		Offering offering = activeOffering(offeringId);
		return computeFreeSlots(barber, offering, date).stream().map(HH_MM::format).toList();
	}

	/**
	 * Marca um horário.
	 *
	 * Tudo acontece numa transação só. O primeiro passo trava o barbeiro no
	 * banco (findByIdForUpdate): pedidos simultâneos para o MESMO barbeiro
	 * fazem fila, e cada um confere a agenda depois que o anterior terminou.
	 * Por isso é impossível dois clientes ficarem com o mesmo horário.
	 */
	@Transactional
	public AppointmentResponse book(BookingRequest request) {
		Barber barber = barbers.findByIdForUpdate(request.barberId()).filter(Barber::isActive)
				.orElseThrow(() -> new NotFoundException("Barbeiro não encontrado."));
		Offering offering = activeOffering(request.offeringId());
		String phone = normalizePhone(request.customerPhone());

		List<LocalTime> free = computeFreeSlots(barber, offering, request.date());
		if (!free.contains(request.time())) {
			throw new SlotUnavailableException();
		}

		Appointment appointment = new Appointment(
				newCode(),
				barber,
				offering,
				request.customerName().strip(),
				phone,
				request.date().atTime(request.time()),
				clock.instant());
		return toCustomerResponse(appointments.save(appointment));
	}

	@Transactional(readOnly = true)
	public AppointmentResponse findByCode(String code) {
		return toCustomerResponse(byCode(code));
	}

	/** O próprio cliente cancela, desde que com a antecedência mínima. */
	@Transactional
	public AppointmentResponse cancelByCustomer(String code) {
		Appointment appointment = byCode(code);
		if (!canCustomerCancel(appointment)) {
			throw new BusinessRuleException(
					"Cancelamento pelo site só até " + formatNotice() + " antes do horário. Fale com a barbearia.");
		}
		appointment.cancel(clock.instant());
		return toCustomerResponse(appointment);
	}

	// ------------------------------------------------------------------
	// Área do dono (painel administrativo)
	// ------------------------------------------------------------------

	@Transactional(readOnly = true)
	public AgendaResponse agenda(LocalDate date) {
		List<Appointment> day = appointments.findAgenda(date.atStartOfDay(), date.plusDays(1).atStartOfDay());
		int confirmed = 0;
		int cancelled = 0;
		long revenue = 0;
		for (Appointment a : day) {
			if (a.isConfirmed()) {
				confirmed++;
				revenue += a.getPriceCents();
			} else {
				cancelled++;
			}
		}
		List<AdminAppointmentResponse> items = day.stream().map(AppointmentService::toAdminResponse).toList();
		return new AgendaResponse(date, new DaySummary(confirmed, cancelled, revenue), items);
	}

	@Transactional
	public AdminAppointmentResponse cancelByAdmin(Long id) {
		Appointment appointment = appointments.findById(id)
				.orElseThrow(() -> new NotFoundException("Agendamento não encontrado."));
		appointment.cancel(clock.instant());
		return toAdminResponse(appointment);
	}

	// ------------------------------------------------------------------
	// Regras internas
	// ------------------------------------------------------------------

	private List<LocalTime> computeFreeSlots(Barber barber, Offering offering, LocalDate date) {
		LocalDateTime now = LocalDateTime.now(clock);
		LocalDate today = now.toLocalDate();
		boolean outsideWindow = date.isBefore(today) || date.isAfter(today.plusDays(shop.bookingWindowDays()));
		if (outsideWindow || !shop.openDays().contains(date.getDayOfWeek())) {
			return List.of();
		}

		LocalDateTime opensAt = date.atTime(shop.opensAt());
		LocalDateTime closesAt = date.atTime(shop.closesAt());
		List<TimeRange> busy = appointments.findConfirmedOverlapping(barber.getId(), opensAt, closesAt).stream()
				.map(a -> new TimeRange(a.getStartsAt(), a.getEndsAt()))
				.toList();

		return SlotCalculator.freeSlots(
				opensAt,
				closesAt,
				Duration.ofMinutes(shop.slotMinutes()),
				Duration.ofMinutes(offering.getDurationMinutes()),
				busy,
				now.plusMinutes(shop.minNoticeMinutes()));
	}

	private Offering activeOffering(Long id) {
		return offerings.findById(id).filter(Offering::isActive)
				.orElseThrow(() -> new NotFoundException("Serviço não encontrado."));
	}

	private Appointment byCode(String code) {
		return appointments.findByCode(code)
				.orElseThrow(() -> new NotFoundException("Agendamento não encontrado."));
	}

	private boolean canCustomerCancel(Appointment appointment) {
		LocalDateTime limit = LocalDateTime.now(clock).plusMinutes(shop.customerCancelNoticeMinutes());
		return appointment.isConfirmed() && appointment.getStartsAt().isAfter(limit);
	}

	private String formatNotice() {
		int minutes = shop.customerCancelNoticeMinutes();
		return minutes % 60 == 0 ? (minutes / 60) + "h" : minutes + " minutos";
	}

	/**
	 * Guarda só os dígitos do telefone. Aceita "(11) 98765-4321",
	 * "+55 11 98765-4321" etc. Precisa sobrar DDD + número (10 ou 11 dígitos).
	 */
	static String normalizePhone(String raw) {
		String digits = raw.replaceAll("\\D", "");
		if (digits.startsWith("55") && (digits.length() == 12 || digits.length() == 13)) {
			digits = digits.substring(2);
		}
		if (digits.length() < 10 || digits.length() > 11) {
			throw new BusinessRuleException("Telefone inválido. Use DDD + número, ex.: (11) 98765-4321.");
		}
		return digits;
	}

	/** 16 bytes aleatórios = 128 bits: impossível de adivinhar. */
	private static String newCode() {
		byte[] bytes = new byte[16];
		RANDOM.nextBytes(bytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}

	private AppointmentResponse toCustomerResponse(Appointment a) {
		String phone = a.getCustomerPhone();
		return new AppointmentResponse(
				a.getCode(),
				a.getStatus().name(),
				a.getCustomerName(),
				phone.substring(phone.length() - 4),
				a.getBarber().getName(),
				a.getOffering().getName(),
				a.getStartsAt(),
				a.getEndsAt(),
				a.getPriceCents(),
				canCustomerCancel(a));
	}

	private static AdminAppointmentResponse toAdminResponse(Appointment a) {
		return new AdminAppointmentResponse(
				a.getId(),
				a.getStatus().name(),
				a.getCustomerName(),
				a.getCustomerPhone(),
				a.getBarber().getId(),
				a.getBarber().getName(),
				a.getOffering().getName(),
				a.getStartsAt(),
				a.getEndsAt(),
				a.getPriceCents());
	}
}
