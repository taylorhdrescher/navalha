package io.github.taylorhdrescher.navalha.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * O "relógio" da aplicação, no fuso da barbearia.
 *
 * Em vez de chamar LocalDateTime.now() direto, o código pede a hora a este
 * Clock. Nos testes trocamos por um relógio parado numa data fixa, e assim
 * os testes dão o mesmo resultado em qualquer dia e em qualquer computador.
 */
@Configuration
public class ClockConfig {

	@Bean
	Clock clock(ShopProperties shop) {
		return Clock.system(shop.zone());
	}
}
