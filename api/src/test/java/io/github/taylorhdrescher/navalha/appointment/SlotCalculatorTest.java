package io.github.taylorhdrescher.navalha.appointment;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.taylorhdrescher.navalha.appointment.SlotCalculator.TimeRange;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Testes de unidade da função que calcula horários livres. Não usam banco. */
class SlotCalculatorTest {

	private static final LocalDate DAY = LocalDate.of(2027, 1, 5);
	private static final Duration STEP = Duration.ofMinutes(30);

	private static LocalDateTime at(int hour, int minute) {
		return DAY.atTime(hour, minute);
	}

	private static List<LocalTime> slots(Duration duration, List<TimeRange> busy, LocalDateTime earliest) {
		return SlotCalculator.freeSlots(at(9, 0), at(12, 0), STEP, duration, busy, earliest);
	}

	@Test
	void agendaVaziaTemTodosOsHorariosQueCabemAteFechar() {
		List<LocalTime> free = slots(Duration.ofMinutes(30), List.of(), at(0, 0));

		assertThat(free).containsExactly(
				LocalTime.of(9, 0), LocalTime.of(9, 30), LocalTime.of(10, 0),
				LocalTime.of(10, 30), LocalTime.of(11, 0), LocalTime.of(11, 30));
	}

	@Test
	void servicoLongoNaoComecaSeNaoDerTempoDeTerminarAntesDeFechar() {
		List<LocalTime> free = slots(Duration.ofMinutes(60), List.of(), at(0, 0));

		// 11:30 + 60 min = 12:30, depois do fechamento.
		assertThat(free).last().isEqualTo(LocalTime.of(11, 0));
		assertThat(free).doesNotContain(LocalTime.of(11, 30));
	}

	@Test
	void horarioOcupadoBloqueiaQuemSobrepoe() {
		var busy = List.of(new TimeRange(at(10, 0), at(10, 45)));

		List<LocalTime> free = slots(Duration.ofMinutes(30), busy, at(0, 0));

		// 9:30–10:00 encosta mas não sobrepõe: liberado.
		// 10:00 e 10:30 batem com 10:00–10:45: bloqueados.
		assertThat(free).contains(LocalTime.of(9, 30), LocalTime.of(11, 0));
		assertThat(free).doesNotContain(LocalTime.of(10, 0), LocalTime.of(10, 30));
	}

	@Test
	void servicoQueTerminaDentroDeOutroTambemEBloqueado() {
		var busy = List.of(new TimeRange(at(10, 0), at(10, 30)));

		List<LocalTime> free = slots(Duration.ofMinutes(60), busy, at(0, 0));

		// 9:30 + 60 = 10:30: atravessa o horário ocupado.
		assertThat(free).doesNotContain(LocalTime.of(9, 30), LocalTime.of(10, 0));
		assertThat(free).contains(LocalTime.of(9, 0), LocalTime.of(10, 30));
	}

	@Test
	void naoOfereceHorarioNoPassadoNemSemAntecedencia() {
		List<LocalTime> free = slots(Duration.ofMinutes(30), List.of(), at(10, 15));

		assertThat(free).first().isEqualTo(LocalTime.of(10, 30));
	}

	@Test
	void diaLotadoNaoTemHorario() {
		var busy = List.of(new TimeRange(at(9, 0), at(12, 0)));

		assertThat(slots(Duration.ofMinutes(30), busy, at(0, 0))).isEmpty();
	}
}
