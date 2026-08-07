package com.banco.exception;

public class ContaJaExisteException extends FinancialSystemException {
    public ContaJaExisteException(String message) {
        super(message);
    }
}
