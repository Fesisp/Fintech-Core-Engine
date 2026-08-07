package com.banco.exception;

public class CpfInvalidoException extends FinancialSystemException {
    public CpfInvalidoException(String message) {
        super(message);
    }
}
