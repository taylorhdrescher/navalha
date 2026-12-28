package io.github.taylorhdrescher.navalha.appointment;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * O "coração" da agenda: calcula quais horários estão livres.
 *
 * É uma função pura: não acessa banco, não depende da hora do computador.
 * Recebe tudo por parâmetro e devolve uma lista. Isso a deixa fácil de
 * entender e de testar (veja SlotCalculatorTest).
 */
public final class SlotCalculator {

	private SlotCalculator() {
	}

	/** Um intervalo de tempo ocupado: [início, fim). */
	public record TimeRange(LocalDateTime start, LocalDateTime end) {

		/**
		 * Dois intervalos se sobrepõem se cada um começa antes do outro
		 * terminar. Encostar não conta: um corte que termina 10:00 e outro
		 * que começa 10:00 podem conviver.
		 */
		boolean overlaps(LocalDateTime otherStart, LocalDateTime otherEnd) {
			return start.isBefore(otherEnd) && otherStart.isBefore(end);
		}
	}

	/**
	 * @param opensAt       quando a barbearia abre nesse dia
	 * @param closesAt      quando fecha (o serviço precisa TERMINAR até aqui)
	 * @param step          de quanto em quanto tempo começa um horário
	 * @param duration      quanto tempo o serviço leva
	 * @param busy          horários já ocupados do barbeiro
	 * @param earliestStart nada pode começar antes disso (agora + antecedência)
	 * @return os horários de início livres, em ordem
	 */
	public static List<LocalTime> freeSlots(
			LocalDateTime opensAt,
			LocalDateTime closesAt,
			Duration step,
			Duration duration,
			List<TimeRange> busy,
			LocalDateTime earliestStart) {

		List<LocalTime> free = new ArrayList<>();
		for (LocalDateTime start = opensAt; !start.plus(duration).isAfter(closesAt); start = start.plus(step)) {
			LocalDateTime end = start.plus(duration);
			if (start.isBefore(earliestStart)) {
				continue;
			}
			final LocalDateTime candidateStart = start;
			boolean taken = busy.stream().anyMatch(range -> range.overlaps(candidateStart, end));
			if (!taken) {
				free.add(start.toLocalTime());
			}
		}
		return free;
	}
}
