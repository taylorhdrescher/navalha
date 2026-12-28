package io.github.taylorhdrescher.navalha.config;

import io.github.taylorhdrescher.navalha.appointment.BusinessRuleException;
import io.github.taylorhdrescher.navalha.appointment.NotFoundException;
import io.github.taylorhdrescher.navalha.appointment.SlotUnavailableException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Transforma erros em respostas HTTP padronizadas (formato "Problem
 * Details", RFC 9457), sempre com uma mensagem amigável em português.
 *
 * Nunca devolvemos o "stack trace" (a pilha de erro do Java): ele entrega
 * detalhes internos que ajudam um atacante.
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	@ExceptionHandler(NotFoundException.class)
	ProblemDetail notFound(NotFoundException ex) {
		return problem(HttpStatus.NOT_FOUND, "Não encontrado", ex.getMessage());
	}

	@ExceptionHandler(SlotUnavailableException.class)
	ProblemDetail slotUnavailable(SlotUnavailableException ex) {
		return problem(HttpStatus.CONFLICT, "Horário indisponível", ex.getMessage());
	}

	@ExceptionHandler(BusinessRuleException.class)
	ProblemDetail businessRule(BusinessRuleException ex) {
		return problem(HttpStatus.UNPROCESSABLE_CONTENT, "Não foi possível concluir", ex.getMessage());
	}

	/** Muita gente disputando o mesmo barbeiro ao mesmo tempo. */
	@ExceptionHandler(PessimisticLockingFailureException.class)
	ProblemDetail lockTimeout(PessimisticLockingFailureException ex) {
		return problem(HttpStatus.CONFLICT, "Agenda ocupada", "Muita gente agendando agora. Tente de novo em instantes.");
	}

	/** Erros de validação: devolve a mensagem de cada campo. */
	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(
			MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		Map<String, String> errors = new LinkedHashMap<>();
		for (FieldError error : ex.getBindingResult().getFieldErrors()) {
			// Um campo pode quebrar várias regras ao mesmo tempo (vazio quebra
			// "obrigatório" e "tamanho mínimo"). Mostramos uma só, e
			// "obrigatório" tem prioridade, para a mensagem ser sempre a mesma.
			boolean required = "NotBlank".equals(error.getCode()) || "NotNull".equals(error.getCode());
			if (required) {
				errors.put(error.getField(), error.getDefaultMessage());
			} else {
				errors.putIfAbsent(error.getField(), error.getDefaultMessage());
			}
		}
		ProblemDetail body = problem(HttpStatus.BAD_REQUEST, "Dados inválidos", "Confira os campos destacados.");
		body.setProperty("errors", errors);
		return ResponseEntity.badRequest().body(body);
	}

	private static ProblemDetail problem(HttpStatus status, String title, String detail) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
		problem.setTitle(title);
		return problem;
	}
}
