package com.mycompany.schoolmanagement.exception;

/** A student, course or grade that was asked for does not exist. */
public class NotFoundException extends SmsException {
    private static final long serialVersionUID = 1L;

    public NotFoundException(String message) { super(message); }
}
