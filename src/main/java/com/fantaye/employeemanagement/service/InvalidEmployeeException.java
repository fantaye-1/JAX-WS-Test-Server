package com.fantaye.employeemanagement.service;

/** Thrown (and sent to SOAP clients as a fault) when an employee can't be added. */
public class InvalidEmployeeException extends Exception {

	private static final long serialVersionUID = 1L;

	public InvalidEmployeeException(String message) {
		super(message);
	}
}
