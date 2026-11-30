package com.mycompany.schoolmanagement.exception;

public class NotFoundException extends SmsException {
    private static final long serialVersionUID = 1L;

    public NotFoundException(String message) { super(message); }
}
