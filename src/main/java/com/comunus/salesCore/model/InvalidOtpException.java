package com.comunus.salesCore.model;

public class InvalidOtpException extends RuntimeException {
	
	private static final long serialVersionUID = 1L;
	public InvalidOtpException(String message) {
		super(message);
	}
}