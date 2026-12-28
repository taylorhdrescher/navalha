package io.github.taylorhdrescher.navalha.appointment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Os formatos de entrada e saída da API (DTOs).
 *
 * A entrada é validada ANTES de chegar na regra de negócio: as anotações
 * (@NotBlank, @Size...) recusam dados errados com HTTP 400 e uma mensagem
 * clara para cada campo.
 */
public final class AppointmentDtos {

	private AppointmentDtos() {
	}

	public record BookingRequest(
			@NotNull(message = "Escolha um barbeiro.") Long barberId,
			@NotNull(message = "Escolha um serviço.") Long offeringId,
			@NotNull(message = "Escolha o dia.") LocalDate date,
			@NotNull(message = "Escolha o horário.") LocalTime time,
			@NotBlank(message = "Informe seu nome.")
			@Size(min = 2, max = 80, message = "O nome precisa ter entre 2 e 80 letras.")
			String customerName,
			@NotBlank(message = "Informe seu telefone.")
			@Pattern(regexp = "^[0-9()+\\-\\s]{10,20}$", message = "Telefone inválido.")
			String customerPhone) {
	}

	public record AvailabilityResponse(LocalDate date, Long barberId, Long offeringId, List<String> slots) {
	}

	/** O que o CLIENTE vê do próprio agendamento. Telefone só os 4 finais. */
	public record AppointmentResponse(
			String code,
			String status,
			String customerName,
			String customerPhoneLast4,
			String barberName,
			String offeringName,
			LocalDateTime startsAt,
			LocalDateTime endsAt,
			int priceCents,
			boolean cancellableByCustomer) {
	}

	/** O que o DONO vê na agenda (precisa do telefone para contato). */
	public record AdminAppointmentResponse(
			Long id,
			String status,
			String customerName,
			String customerPhone,
			Long barberId,
			String barberName,
			String offeringName,
			LocalDateTime startsAt,
			LocalDateTime endsAt,
			int priceCents) {
	}

	public record DaySummary(int confirmed, int cancelled, long expectedRevenueCents) {
	}

	public record AgendaResponse(LocalDate date, DaySummary summary, List<AdminAppointmentResponse> appointments) {
	}
}
