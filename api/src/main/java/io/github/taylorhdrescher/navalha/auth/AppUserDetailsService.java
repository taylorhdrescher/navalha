package io.github.taylorhdrescher.navalha.auth;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Ensina o Spring Security a achar um usuário pelo e-mail. A comparação da
 * senha com o hash quem faz é o próprio Spring Security, do jeito certo
 * (inclusive levando o mesmo tempo quando o e-mail não existe, para não
 * entregar quais e-mails estão cadastrados).
 */
@Service
public class AppUserDetailsService implements UserDetailsService {

	private final AppUserRepository users;

	public AppUserDetailsService(AppUserRepository users) {
		this.users = users;
	}

	@Override
	public UserDetails loadUserByUsername(String email) {
		AppUser user = users.findByEmailIgnoreCase(email.strip())
				.orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
		return User.withUsername(user.getEmail())
				.password(user.getPasswordHash())
				.roles(user.getRole())
				.build();
	}
}
