package io.github.taylorhdrescher.navalha.appointment;

import io.github.taylorhdrescher.navalha.appointment.AppointmentDtos.AdminAppointmentResponse;
import io.github.taylorhdrescher.navalha.appointment.AppointmentDtos.AgendaResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Painel do dono. Tudo em /api/admin/** exige login de administrador
 * (regra no SecurityConfig). Aqui não precisa repetir a checagem.
 */
@RestController
@RequestMapping("/api/admin")
@Tag(name = "Painel do dono", description = "Agenda do dia e cancelamentos (exige login)")
public class AdminController {

	private final AppointmentService service;

	public AdminController(AppointmentService service) {
		this.service = service;
	}

	@GetMapping("/agenda")
	@Operation(summary = "Agenda completa de um dia, com resumo de faturamento")
	public AgendaResponse agenda(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
		return service.agenda(date);
	}

	@PostMapping("/appointments/{id}/cancel")
	@Operation(summary = "Cancela qualquer agendamento")
	public AdminAppointmentResponse cancel(@PathVariable Long id) {
		return service.cancelByAdmin(id);
	}
}
