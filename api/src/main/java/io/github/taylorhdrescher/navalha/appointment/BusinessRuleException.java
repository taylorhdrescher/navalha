package io.github.taylorhdrescher.navalha.appointment;

/** O pedido faz sentido, mas quebra uma regra da barbearia (HTTP 422). */
public class BusinessRuleException extends RuntimeException {

	public BusinessRuleException(String message) {
		super(message);
	}
}
