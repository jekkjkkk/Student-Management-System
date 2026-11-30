package com.mycompany.schoolmanagement.exception;

public class ValidationException extends SmsException {
    private static final long serialVersionUID = 1L;

    public ValidationException(String message) { super(message); }
}
