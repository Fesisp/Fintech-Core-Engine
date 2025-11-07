package com.banco.model;

import java.math.BigDecimal;

public class ContaInvestimento extends Conta {
    private TipoInvestimento tipoInvestimento;

    public ContaInvestimento(String numero, Cliente titular, TipoInvestimento tipoInvestimento) {
        super(numero, titular);
        this.tipoInvestimento = tipoInvestimento;
    }

    public TipoInvestimento getTipoInvestimento() {
        return tipoInvestimento;
    }

    public void investir(BigDecimal valor) {
        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor do investimento deve ser maior que zero");
        }
        if (valor.compareTo(getSaldo()) > 0) {
            throw new IllegalArgumentException("Saldo insuficiente para investimento");
        }
        setSaldo(getSaldo().subtract(valor));
        BigDecimal valorInvestido = valor.multiply(BigDecimal.ONE.add(tipoInvestimento.getTaxaRendimento()));
        setSaldo(getSaldo().add(valorInvestido));
        registrarTransacao(new Transacao(TipoTransacao.INVESTIMENTO, valor));
    }

    public void resgatarInvestimento(BigDecimal valor) {
        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor do resgate deve ser maior que zero");
        }
        if (valor.compareTo(getSaldo()) > 0) {
            throw new IllegalArgumentException("Valor de resgate maior que o saldo disponível");
        }
        setSaldo(getSaldo().subtract(valor));
        registrarTransacao(new Transacao(TipoTransacao.RESGATE, valor));
    }
}