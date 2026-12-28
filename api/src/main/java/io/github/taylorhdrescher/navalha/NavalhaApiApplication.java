package io.github.taylorhdrescher.navalha;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Ponto de partida da API. O Spring Boot procura todas as classes deste
 * pacote (e subpacotes) e monta a aplicação sozinho.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class NavalhaApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(NavalhaApiApplication.class, args);
	}

}
