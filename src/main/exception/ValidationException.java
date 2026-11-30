package com.mycompany.schoolmanagement.exception;

/** Input was missing, malformed or out of range. */
public class ValidationException extends SmsException {
    private static final long serialVersionUID = 1L;

    public ValidationException(String message) { super(message); }
}
