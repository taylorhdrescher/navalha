package io.github.taylorhdrescher.navalha;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * Relógio parado para os testes: segunda-feira, 4 de janeiro de 2027,
 * 08:00 em São Paulo. Assim "hoje" é sempre o mesmo dia.
 */
@TestConfiguration
public class TestClockConfig {

	public static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");
	public static final LocalDateTime NOW = LocalDateTime.of(2027, 1, 4, 8, 0);

	@Bean
	@Primary
	Clock fixedClock() {
		return Clock.fixed(NOW.atZone(ZONE).toInstant(), ZONE);
	}
}
