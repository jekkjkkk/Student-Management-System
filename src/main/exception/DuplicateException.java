package com.mycompany.schoolmanagement.exception;

public class DuplicateException extends SmsException {
    private static final long serialVersionUID = 1L;

    public DuplicateException(String message) { super(message); }
}
