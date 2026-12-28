package io.github.taylorhdrescher.navalha.config;

import io.github.taylorhdrescher.navalha.auth.AppUser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;

/**
 * Todas as regras de segurança da API num lugar só.
 *
 * Princípio: tudo começa FECHADO (denyAll) e só abrimos o que precisa.
 */
@Configuration
public class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
				.authorizeHttpRequests(auth -> auth
						// Painel do dono: só administrador.
						.requestMatchers("/api/admin/**").hasRole(AppUser.ROLE_ADMIN)
						.requestMatchers("/api/auth/me").authenticated()
						// Área pública: catálogo, horários e agendamento.
						.requestMatchers("/api/**").permitAll()
						.requestMatchers("/actuator/health", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html")
						.permitAll()
						// Página interna de erro do Spring. Se ficar fechada, um 403
						// (proibido) vira 401 no caminho e confunde o cliente.
						.requestMatchers("/error").permitAll()
						// Qualquer outra coisa: proibido.
						.anyRequest().denyAll())

				// CSRF no modo "SPA": o token vai num cookie legível (XSRF-TOKEN)
				// e o front devolve no cabeçalho X-XSRF-TOKEN. Um site malicioso
				// não consegue ler nosso cookie, então não consegue forjar pedidos.
				.csrf(csrf -> csrf.spa())

				// Login por sessão: o Spring Security confere e-mail e senha,
				// cria a sessão e TROCA o id da sessão (contra "session fixation").
				.formLogin(form -> form
						.loginProcessingUrl("/api/auth/login")
						.usernameParameter("email")
						.passwordParameter("password")
						.successHandler((request, response, authentication) -> response
								.setStatus(HttpStatus.NO_CONTENT.value()))
						// Mesma mensagem para e-mail inexistente e senha errada:
						// não entregamos quais e-mails estão cadastrados.
						.failureHandler((request, response, exception) -> {
							response.setStatus(HttpStatus.UNAUTHORIZED.value());
							response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
							response.setCharacterEncoding("UTF-8");
							response.getWriter().write("""
									{"title":"Login inválido","status":401,"detail":"E-mail ou senha incorretos."}""");
						}))
				.logout(logout -> logout
						.logoutUrl("/api/auth/logout")
						.logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))

				// API não redireciona para página de login: responde 401.
				.exceptionHandling(ex -> ex.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))

				.headers(headers -> headers
						.referrerPolicy(referrer -> referrer.policy(ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
						.permissionsPolicyHeader(permissions -> permissions.policy("camera=(), microphone=(), geolocation=()")));

		return http.build();
	}

	/** BCrypt: o padrão do Spring para guardar senhas com segurança. */
	@Bean
	PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}
}
