package com.banco.exception;

public class ContaNaoEncontradaException extends FinancialSystemException {
    public ContaNaoEncontradaException(String message) {
        super(message);
    }
}
