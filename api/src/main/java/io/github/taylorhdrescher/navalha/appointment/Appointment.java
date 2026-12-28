package io.github.taylorhdrescher.navalha.appointment;

import io.github.taylorhdrescher.navalha.catalog.Barber;
import io.github.taylorhdrescher.navalha.catalog.Offering;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.Instant;
import java.time.LocalDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Um horário marcado por um cliente. */
@Entity
public class Appointment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 32)
	private String code;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "barber_id")
	private Barber barber;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "offering_id")
	private Offering offering;

	@Column(nullable = false, length = 80)
	private String customerName;

	@Column(nullable = false, length = 20)
	private String customerPhone;

	@Column(nullable = false)
	private LocalDateTime startsAt;

	@Column(nullable = false)
	private LocalDateTime endsAt;

	@Column(nullable = false)
	private int priceCents;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(nullable = false, length = 20)
	private AppointmentStatus status = AppointmentStatus.CONFIRMED;

	@Column(nullable = false)
	private Instant createdAt;

	private Instant cancelledAt;

	protected Appointment() {
	}

	public Appointment(
			String code,
			Barber barber,
			Offering offering,
			String customerName,
			String customerPhone,
			LocalDateTime startsAt,
			Instant createdAt) {
		this.code = code;
		this.barber = barber;
		this.offering = offering;
		this.customerName = customerName;
		this.customerPhone = customerPhone;
		this.startsAt = startsAt;
		this.endsAt = startsAt.plusMinutes(offering.getDurationMinutes());
		this.priceCents = offering.getPriceCents();
		this.createdAt = createdAt;
	}

	/** Cancela o horário, liberando a agenda do barbeiro. */
	public void cancel(Instant when) {
		if (status == AppointmentStatus.CANCELLED) {
			throw new BusinessRuleException("Esse agendamento já foi cancelado.");
		}
		this.status = AppointmentStatus.CANCELLED;
		this.cancelledAt = when;
	}

	public boolean isConfirmed() {
		return status == AppointmentStatus.CONFIRMED;
	}

	public Long getId() {
		return id;
	}

	public String getCode() {
		return code;
	}

	public Barber getBarber() {
		return barber;
	}

	public Offering getOffering() {
		return offering;
	}

	public String getCustomerName() {
		return customerName;
	}

	public String getCustomerPhone() {
		return customerPhone;
	}

	public LocalDateTime getStartsAt() {
		return startsAt;
	}

	public LocalDateTime getEndsAt() {
		return endsAt;
	}

	public int getPriceCents() {
		return priceCents;
	}

	public AppointmentStatus getStatus() {
		return status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getCancelledAt() {
		return cancelledAt;
	}
}
