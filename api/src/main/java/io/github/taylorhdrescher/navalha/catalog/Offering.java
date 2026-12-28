package io.github.taylorhdrescher.navalha.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** Um serviço oferecido pela barbearia (corte, barba...). */
@Entity
public class Offering {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 80)
	private String name;

	@Column(nullable = false, length = 200)
	private String description;

	@Column(nullable = false)
	private int durationMinutes;

	/** Preço em centavos: 4500 = R$ 45,00. */
	@Column(nullable = false)
	private int priceCents;

	@Column(nullable = false)
	private boolean active = true;

	protected Offering() {
	}

	public Offering(String name, String description, int durationMinutes, int priceCents) {
		this.name = name;
		this.description = description;
		this.durationMinutes = durationMinutes;
		this.priceCents = priceCents;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public int getDurationMinutes() {
		return durationMinutes;
	}

	public int getPriceCents() {
		return priceCents;
	}

	public boolean isActive() {
		return active;
	}
}
