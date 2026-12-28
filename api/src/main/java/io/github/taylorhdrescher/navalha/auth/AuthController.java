package io.github.taylorhdrescher.navalha.auth;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.security.Principal;
import java.util.Map;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Login e logout ficam no SecurityConfig (o próprio Spring Security trata).
 * Aqui só ficam duas ajudas para o front-end.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação", description = "Login do painel (POST /api/auth/login com email e password)")
public class AuthController {

	private final AppUserRepository users;

	public AuthController(AppUserRepository users) {
		this.users = users;
	}

	/**
	 * Entrega o token anti-CSRF. Ao ser lido, o Spring também grava o cookie
	 * XSRF-TOKEN. O front devolve esse valor no cabeçalho X-XSRF-TOKEN em
	 * todo POST/DELETE, provando que o pedido saiu do nosso site.
	 */
	@GetMapping("/csrf")
	@Operation(summary = "Gera o token anti-CSRF")
	public Map<String, String> csrf(CsrfToken token) {
		return Map.of("headerName", token.getHeaderName(), "token", token.getToken());
	}

	@GetMapping("/me")
	@Operation(summary = "Quem está logado (401 se ninguém)")
	public Map<String, String> me(Principal principal) {
		AppUser user = users.findByEmailIgnoreCase(principal.getName()).orElseThrow();
		return Map.of("email", user.getEmail(), "name", user.getName());
	}
}
