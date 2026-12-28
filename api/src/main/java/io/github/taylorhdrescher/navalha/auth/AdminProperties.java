package io.github.taylorhdrescher.navalha.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** E-mail e senha do primeiro administrador, vindos do ambiente (.env). */
@ConfigurationProperties("navalha.admin")
public record AdminProperties(String email, String password, String name) {
}
