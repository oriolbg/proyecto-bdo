package com.microservicio.bdo.errorhandler.exceptions;

public class NoDataFoundException extends RuntimeException{

	private static final long serialVersionUID = 8432989488905671636L;
	
	public NoDataFoundException() {
		super();
	}

	public NoDataFoundException(String message) {
		super(message);
	}
}
