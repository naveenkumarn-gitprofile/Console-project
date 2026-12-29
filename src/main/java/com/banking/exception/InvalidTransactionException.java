package com.banking.exception;

public class InvalidTransactionException extends BankingException {

	private static final long serialVersionUID = 1L;

	public InvalidTransactionException(String message) {
		super(message);
	}

	public InvalidTransactionException(String message, Throwable cause) {
		super(message, cause);
	}
}
