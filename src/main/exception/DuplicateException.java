package com.mycompany.schoolmanagement.exception;

/** An item with the same key already exists. */
public class DuplicateException extends SmsException {
    private static final long serialVersionUID = 1L;

    public DuplicateException(String message) { super(message); }
}
