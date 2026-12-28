package io.github.taylorhdrescher.navalha.appointment;

/** O recurso pedido não existe (HTTP 404). */
public class NotFoundException extends RuntimeException {

	public NotFoundException(String message) {
		super(message);
	}
}
