package io.github.taylorhdrescher.navalha.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Clock;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Limite de tentativas por IP ("rate limit").
 *
 * Protege o login contra força bruta (robô testando senhas) e o
 * agendamento contra spam (robô lotando a agenda com horários falsos).
 *
 * Funciona com "janela fixa": cada IP tem um contador que zera a cada
 * minuto. Passou do limite, a resposta é 429 Too Many Requests.
 *
 * Limitação conhecida: o contador fica na memória, então vale por
 * servidor. Com várias instâncias, o certo é guardar no Redis.
 */
@Component
// Roda antes do Spring Security: barra o abuso antes de gastar CPU
// conferindo senha.
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class RateLimitFilter extends OncePerRequestFilter {

	private static final long WINDOW_MILLIS = 60_000;
	private static final int MAX_TRACKED_KEYS = 10_000;

	private record Rule(String method, String path, int limit) {
	}

	private record Window(long startedAt, int count) {
	}

	private final Rule[] rules;
	private final Clock clock;
	private final Map<String, Window> windows = new ConcurrentHashMap<>();

	public RateLimitFilter(RateLimitProperties props, Clock clock) {
		this.rules = new Rule[] {
				new Rule("POST", "/api/auth/login", props.loginPerMinute()),
				new Rule("POST", "/api/appointments", props.bookingPerMinute()),
		};
		this.clock = clock;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		Rule rule = matchingRule(request);
		if (rule != null && !tryConsume(rule, request.getRemoteAddr())) {
			response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
			response.setHeader("Retry-After", "60");
			response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
			response.setCharacterEncoding("UTF-8");
			response.getWriter().write("""
					{"title":"Muitas tentativas","status":429,"detail":"Você fez muitas tentativas seguidas. Espere um minuto e tente de novo."}""");
			return;
		}
		chain.doFilter(request, response);
	}

	private Rule matchingRule(HttpServletRequest request) {
		for (Rule rule : rules) {
			if (rule.method().equals(request.getMethod()) && rule.path().equals(request.getRequestURI())) {
				return rule;
			}
		}
		return null;
	}

	private boolean tryConsume(Rule rule, String ip) {
		long now = clock.millis();
		if (windows.size() > MAX_TRACKED_KEYS) {
			windows.values().removeIf(w -> now - w.startedAt() >= WINDOW_MILLIS);
		}
		Window window = windows.compute(rule.path() + "|" + ip, (key, current) -> {
			if (current == null || now - current.startedAt() >= WINDOW_MILLIS) {
				return new Window(now, 1);
			}
			return new Window(current.startedAt(), current.count() + 1);
		});
		return window.count() <= rule.limit();
	}

	/** Usado pelos testes para começar cada cenário do zero. */
	public void reset() {
		windows.clear();
	}
}
