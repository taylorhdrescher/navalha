package io.github.taylorhdrescher.navalha.auth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Quem pode entrar no painel (o dono da barbearia). */
@Entity
@Table(name = "app_user")
public class AppUser {

	public static final String ROLE_ADMIN = "ADMIN";

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 120)
	private String email;

	@Column(nullable = false, length = 80)
	private String name;

	/** Hash BCrypt. A senha original nunca é guardada. */
	@Column(nullable = false)
	private String passwordHash;

	@Column(nullable = false, length = 20)
	private String role;

	protected AppUser() {
	}

	public AppUser(String email, String name, String passwordHash, String role) {
		this.email = email;
		this.name = name;
		this.passwordHash = passwordHash;
		this.role = role;
	}

	public Long getId() {
		return id;
	}

	public String getEmail() {
		return email;
	}

	public String getName() {
		return name;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public String getRole() {
		return role;
	}
}
