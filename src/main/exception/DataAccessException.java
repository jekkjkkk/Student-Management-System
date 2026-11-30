package com.mycompany.schoolmanagement.exception;

/** The database could not be reached or a statement failed. */
public class DataAccessException extends SmsException {
    private static final long serialVersionUID = 1L;

    public DataAccessException(String message, Throwable cause) { super(message, cause); }
}
