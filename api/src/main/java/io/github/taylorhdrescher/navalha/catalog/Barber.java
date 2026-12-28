package io.github.taylorhdrescher.navalha.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** Um barbeiro da casa. Cada classe @Entity corresponde a uma tabela. */
@Entity
public class Barber {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 80)
	private String name;

	@Column(nullable = false, length = 200)
	private String bio;

	@Column(nullable = false)
	private boolean active = true;

	/** Construtor vazio exigido pelo JPA. */
	protected Barber() {
	}

	public Barber(String name, String bio) {
		this.name = name;
		this.bio = bio;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getBio() {
		return bio;
	}

	public boolean isActive() {
		return active;
	}
}
