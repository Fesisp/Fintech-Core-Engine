package com.banco.exception;

public class SaldoInsuficienteException extends FinancialSystemException {
    public SaldoInsuficienteException(String message) {
        super(message);
    }
}
