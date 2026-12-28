package io.github.taylorhdrescher.navalha.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Na hora que a API liga, cria o administrador se ele ainda não existir.
 *
 * Por que não colocar o admin numa migration SQL? Porque aí a senha (ou o
 * hash dela) ficaria no GitHub. Assim, cada ambiente define a sua senha
 * em variável de ambiente.
 */
@Component
public class AdminBootstrap implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);
	static final int MIN_PASSWORD_LENGTH = 12;

	private final AdminProperties admin;
	private final AppUserRepository users;
	private final PasswordEncoder passwordEncoder;

	public AdminBootstrap(AdminProperties admin, AppUserRepository users, PasswordEncoder passwordEncoder) {
		this.admin = admin;
		this.users = users;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (!StringUtils.hasText(admin.email()) || !StringUtils.hasText(admin.password())) {
			log.info("Nenhum administrador configurado (NAVALHA_ADMIN_EMAIL / NAVALHA_ADMIN_PASSWORD).");
			return;
		}
		String email = admin.email().strip().toLowerCase();
		if (users.existsByEmailIgnoreCase(email)) {
			return;
		}
		if (admin.password().length() < MIN_PASSWORD_LENGTH) {
			throw new IllegalStateException(
					"NAVALHA_ADMIN_PASSWORD precisa ter pelo menos " + MIN_PASSWORD_LENGTH + " caracteres.");
		}
		users.save(new AppUser(email, admin.name(), passwordEncoder.encode(admin.password()), AppUser.ROLE_ADMIN));
		// Registramos o e-mail, nunca a senha.
		log.info("Administrador criado: {}", email);
	}
}
