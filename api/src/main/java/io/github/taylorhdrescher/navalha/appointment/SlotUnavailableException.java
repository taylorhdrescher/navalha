package io.github.taylorhdrescher.navalha.appointment;

/** O horário pedido não está livre (HTTP 409 Conflict). */
public class SlotUnavailableException extends RuntimeException {

	public SlotUnavailableException() {
		super("Esse horário não está mais disponível. Escolha outro, por favor.");
	}
}
