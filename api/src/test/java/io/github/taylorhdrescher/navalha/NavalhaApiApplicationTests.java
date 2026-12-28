package io.github.taylorhdrescher.navalha;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/** Confere se a aplicação inteira consegue ligar (configuração, banco, migrations). */
@SpringBootTest
@ActiveProfiles("test")
@Import(TestClockConfig.class)
class NavalhaApiApplicationTests {

	@Test
	void contextLoads() {
	}

}
