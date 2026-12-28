package io.github.taylorhdrescher.navalha.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Capa da documentação interativa (http://localhost:8080/swagger-ui.html). */
@Configuration
public class OpenApiConfig {

	@Bean
	OpenAPI navalhaOpenApi() {
		return new OpenAPI().info(new Info()
				.title("Navalha API")
				.version("1.0")
				.description("""
						API de agendamento da barbearia Navalha.
						Rotas que alteram dados (POST/DELETE) exigem o cabeçalho anti-CSRF \
						X-XSRF-TOKEN: chame GET /api/auth/csrf primeiro.""")
				.license(new License().name("MIT")));
	}
}
