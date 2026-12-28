package io.github.taylorhdrescher.navalha;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.taylorhdrescher.navalha.appointment.AppointmentRepository;
import io.github.taylorhdrescher.navalha.auth.AppUserRepository;
import io.github.taylorhdrescher.navalha.config.RateLimitFilter;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Testes de segurança pelo lado de fora, fazendo pedidos HTTP de verdade
 * (MockMvc), como um navegador ou um atacante fariam.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestClockConfig.class)
class ApiSecurityTest {

	private static final String BOOKING_JSON = """
			{"barberId":1,"offeringId":1,"date":"2027-01-05","time":"11:00",
			 "customerName":"Cliente","customerPhone":"(11) 98765-4321"}""";

	@Autowired
	MockMvc mvc;

	@Autowired
	RateLimitFilter rateLimitFilter;

	@Autowired
	AppointmentRepository appointments;

	@Autowired
	AppUserRepository users;

	@BeforeEach
	void setUp() {
		rateLimitFilter.reset();
		appointments.deleteAll();
	}

	@Test
	void catalogoEPublico() throws Exception {
		mvc.perform(get("/api/offerings")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(5));
		mvc.perform(get("/api/barbers")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(3));
	}

	@Test
	void painelDoDonoExigeLogin() throws Exception {
		mvc.perform(get("/api/admin/agenda").param("date", "2027-01-05")).andExpect(status().isUnauthorized());
		mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
	}

	@Test
	void pedidoSemTokenCsrfERecusado() throws Exception {
		// Simula um site malicioso tentando agendar em nome do visitante.
		mvc.perform(post("/api/appointments").contentType(MediaType.APPLICATION_JSON).content(BOOKING_JSON))
				.andExpect(status().isForbidden());
		mvc.perform(post("/api/auth/login").param("email", "dono@navalha.test").param("password", "senha-de-teste-123"))
				.andExpect(status().isForbidden());
	}

	@Test
	void agendamentoValidoComCsrfFunciona() throws Exception {
		mvc.perform(post("/api/appointments").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(BOOKING_JSON))
				.andExpect(status().isCreated())
				.andExpect(header().exists("Location"))
				.andExpect(jsonPath("$.code").isString())
				// O cliente só vê os 4 últimos dígitos do telefone.
				.andExpect(jsonPath("$.customerPhoneLast4").value("4321"))
				.andExpect(jsonPath("$.customerPhone").doesNotExist());
	}

	@Test
	void dadosInvalidosVoltamComMensagemPorCampo() throws Exception {
		mvc.perform(post("/api/appointments").with(csrf()).contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"barberId":1,"offeringId":1,"date":"2027-01-05","time":"11:00",
						 "customerName":"","customerPhone":"abc"}"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.customerName").value("Informe seu nome."))
				.andExpect(jsonPath("$.errors.customerPhone").value("Telefone inválido."));
	}

	@Test
	void loginComSenhaErradaDa401ECertaAbreOPainel() throws Exception {
		mvc.perform(post("/api/auth/login").with(csrf()).param("email", "dono@navalha.test").param("password", "errada"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.detail").value("E-mail ou senha incorretos."));
		// E-mail que não existe recebe exatamente a mesma resposta.
		mvc.perform(post("/api/auth/login").with(csrf()).param("email", "ninguem@navalha.test").param("password", "x"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.detail").value("E-mail ou senha incorretos."));

		HttpSession session = mvc.perform(post("/api/auth/login").with(csrf())
						.param("email", "dono@navalha.test").param("password", "senha-de-teste-123"))
				.andExpect(status().isNoContent())
				.andReturn().getRequest().getSession();

		mvc.perform(get("/api/admin/agenda").param("date", "2027-01-05").session((MockHttpSession) session))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.summary.confirmed").value(0));
		mvc.perform(get("/api/auth/me").session((MockHttpSession) session))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("dono@navalha.test"));
	}

	@Test
	void forcaBrutaNoLoginEBarradaDepoisDe5Tentativas() throws Exception {
		for (int i = 0; i < 5; i++) {
			mvc.perform(post("/api/auth/login").with(csrf()).param("email", "dono@navalha.test").param("password", "chute" + i))
					.andExpect(status().isUnauthorized());
		}
		// A 6ª tentativa nem chega a conferir a senha, mesmo se estiver certa.
		mvc.perform(post("/api/auth/login").with(csrf())
						.param("email", "dono@navalha.test").param("password", "senha-de-teste-123"))
				.andExpect(status().isTooManyRequests())
				.andExpect(header().string("Retry-After", "60"));
	}

	@Test
	void senhaDoAdminFicaSoComoHashBcrypt() {
		String hash = users.findByEmailIgnoreCase("dono@navalha.test").orElseThrow().getPasswordHash();

		assertThat(hash).startsWith("{bcrypt}$2").doesNotContain("senha-de-teste-123");
	}

	@Test
	void codigoInventadoDa404SemVazarNada() throws Exception {
		mvc.perform(get("/api/appointments/codigo-inventado"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Agendamento não encontrado."))
				.andExpect(jsonPath("$.trace").doesNotExist());
	}

	@Test
	void rotasDesconhecidasFicamFechadas() throws Exception {
		// Visitante sem login recebe 401; nada fora da lista liberada responde.
		mvc.perform(get("/qualquer-coisa")).andExpect(status().isUnauthorized());
		mvc.perform(get("/actuator/env")).andExpect(status().isUnauthorized());
		mvc.perform(get("/actuator/health")).andExpect(status().isOk());
	}
}
