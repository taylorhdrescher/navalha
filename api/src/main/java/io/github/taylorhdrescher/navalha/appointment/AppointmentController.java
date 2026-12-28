package io.github.taylorhdrescher.navalha.appointment;

import io.github.taylorhdrescher.navalha.appointment.AppointmentDtos.AppointmentResponse;
import io.github.taylorhdrescher.navalha.appointment.AppointmentDtos.AvailabilityResponse;
import io.github.taylorhdrescher.navalha.appointment.AppointmentDtos.BookingRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints públicos que o cliente usa para marcar e ver o horário. */
@RestController
@RequestMapping("/api")
@Tag(name = "Agendamentos", description = "Consultar horários livres, agendar e cancelar")
public class AppointmentController {

	private final AppointmentService service;

	public AppointmentController(AppointmentService service) {
		this.service = service;
	}

	@GetMapping("/availability")
	@Operation(summary = "Horários livres de um barbeiro para um serviço num dia")
	public AvailabilityResponse availability(
			@RequestParam Long barberId,
			@RequestParam Long offeringId,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
		return new AvailabilityResponse(date, barberId, offeringId, service.availableSlots(barberId, offeringId, date));
	}

	@PostMapping("/appointments")
	@Operation(summary = "Marca um horário e devolve o código do agendamento")
	public ResponseEntity<AppointmentResponse> book(@Valid @RequestBody BookingRequest request) {
		AppointmentResponse created = service.book(request);
		return ResponseEntity.created(URI.create("/api/appointments/" + created.code())).body(created);
	}

	@GetMapping("/appointments/{code}")
	@Operation(summary = "Consulta um agendamento pelo código")
	public AppointmentResponse find(@PathVariable String code) {
		return service.findByCode(code);
	}

	@DeleteMapping("/appointments/{code}")
	@Operation(summary = "O cliente cancela o próprio agendamento")
	public AppointmentResponse cancel(@PathVariable String code) {
		return service.cancelByCustomer(code);
	}
}
