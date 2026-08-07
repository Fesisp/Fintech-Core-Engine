package com.banco.exception;

public class ClienteJaExisteException extends FinancialSystemException {
    public ClienteJaExisteException(String message) {
        super(message);
    }
}
