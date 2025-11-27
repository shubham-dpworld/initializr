package io.spring.initializr.apigen.exception;

public class ApiGenerationException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public ApiGenerationException(String message) {
		super(message);
	}

	public ApiGenerationException(String message, Throwable cause) {
		super(message, cause);
	}

}
