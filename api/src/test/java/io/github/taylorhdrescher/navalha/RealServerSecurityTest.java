package io.github.taylorhdrescher.navalha;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/**
 * Sobe a API num servidor Tomcat DE VERDADE (porta aleatória) e faz
 * pedidos HTTP reais.
 *
 * Por que além do ApiSecurityTest? O MockMvc simula o servidor e pula
 * algumas etapas, como o encaminhamento interno para /error. Foi assim
 * que descobrimos que um 403 virava 401 no servidor real.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestClockConfig.class)
class RealServerSecurityTest {

	@LocalServerPort
	int port;

	private record Response(int status, String body, HttpURLConnection connection) {
	}

	private Response postJson(String path, String json) throws Exception {
		HttpURLConnection connection = (HttpURLConnection) URI.create("http://localhost:" + port + path).toURL()
				.openConnection();
		connection.setRequestMethod("POST");
		connection.setRequestProperty("Content-Type", "application/json");
		connection.setDoOutput(true);
		try (OutputStream out = connection.getOutputStream()) {
			out.write(json.getBytes(StandardCharsets.UTF_8));
		}
		int status = connection.getResponseCode();
		InputStream stream = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
		String body = stream == null ? "" : new String(stream.readAllBytes(), StandardCharsets.UTF_8);
		return new Response(status, body, connection);
	}

	@Test
	void pedidoSemTokenCsrfRecebe403DeVerdade() throws Exception {
		Response response = postJson("/api/appointments", """
				{"barberId":1,"offeringId":1,"date":"2027-01-05","time":"11:00",
				 "customerName":"Robo","customerPhone":"11987654321"}""");

		assertThat(response.status()).isEqualTo(403);
		// E a resposta de erro não entrega detalhes internos do Java.
		assertThat(response.body()).doesNotContain("Exception", "trace", "org.springframework");
	}

	@Test
	void respostaNaoRevelaTecnologiaETemCabecalhosDeSeguranca() throws Exception {
		Response response = postJson("/api/appointments", "{}");

		assertThat(response.connection().getHeaderField("Server")).isNull();
		assertThat(response.connection().getHeaderField("X-Powered-By")).isNull();
		assertThat(response.connection().getHeaderField("X-Content-Type-Options")).isEqualTo("nosniff");
	}
}
