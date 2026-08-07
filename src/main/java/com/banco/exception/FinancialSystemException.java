package com.banco.exception;

public class FinancialSystemException extends RuntimeException {
    public FinancialSystemException(String message) {
        super(message);
    }

    public FinancialSystemException(String message, Throwable cause) {
        super(message, cause);
    }
}
