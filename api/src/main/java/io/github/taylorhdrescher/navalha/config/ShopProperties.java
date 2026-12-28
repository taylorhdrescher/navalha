package io.github.taylorhdrescher.navalha.config;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Set;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Regras de funcionamento da barbearia, lidas do application.yaml
 * (bloco navalha.shop). Ficam fora do código para o dono poder mudar
 * horário sem precisar mexer em Java.
 */
@ConfigurationProperties("navalha.shop")
public record ShopProperties(
		ZoneId zone,
		LocalTime opensAt,
		LocalTime closesAt,
		Set<DayOfWeek> openDays,
		int slotMinutes,
		int bookingWindowDays,
		int minNoticeMinutes,
		int customerCancelNoticeMinutes) {

	public ShopProperties {
		if (!opensAt.isBefore(closesAt)) {
			throw new IllegalArgumentException("navalha.shop: opens-at precisa ser antes de closes-at");
		}
		if (slotMinutes <= 0) {
			throw new IllegalArgumentException("navalha.shop: slot-minutes precisa ser positivo");
		}
		openDays = Set.copyOf(openDays);
	}
}
