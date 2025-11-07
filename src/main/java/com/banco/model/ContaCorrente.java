package com.banco.model;

import java.math.BigDecimal;

public class ContaCorrente extends Conta {
    private BigDecimal limiteChequeEspecial;

    public BigDecimal getLimiteChequeEspecial() {
        return limiteChequeEspecial;
    }

    public ContaCorrente(String numero, Cliente titular, BigDecimal limiteChequeEspecial) {
        super(numero, titular);
        this.limiteChequeEspecial = limiteChequeEspecial;
    }

    @Override
    public void sacar(BigDecimal valor) {
        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor do saque deve ser maior que zero");
        }
        BigDecimal saldoDisponivel = getSaldo().add(limiteChequeEspecial);
        if (valor.compareTo(saldoDisponivel) > 0) {
            throw new IllegalArgumentException("Saldo insuficiente, mesmo com cheque especial");
        }
        setSaldo(getSaldo().subtract(valor));
        registrarTransacao(new Transacao(TipoTransacao.SAQUE, valor));
    }
}