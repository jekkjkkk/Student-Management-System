package com.mycompany.schoolmanagement.exception;

/** Base class for all checked errors raised by the school management system. */
public class SmsException extends Exception {
    private static final long serialVersionUID = 1L;

    public SmsException(String message) { super(message); }
    public SmsException(String message, Throwable cause) { super(message, cause); }
}
