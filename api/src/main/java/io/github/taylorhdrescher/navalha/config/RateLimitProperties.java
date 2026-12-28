package io.github.taylorhdrescher.navalha.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Quantas tentativas por minuto, por IP, em cada rota sensível. */
@ConfigurationProperties("navalha.rate-limit")
public record RateLimitProperties(int loginPerMinute, int bookingPerMinute) {
}
