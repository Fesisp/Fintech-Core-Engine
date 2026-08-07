package com.banco.exception;

public class ClienteNaoEncontradoException extends FinancialSystemException {
    public ClienteNaoEncontradoException(String message) {
        super(message);
    }
}
