package com.banco.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ContaPoupanca extends Conta {
    private static final BigDecimal TAXA_JUROS = new BigDecimal("0.005"); // 0.5% ao mês

    public ContaPoupanca(String numero, Cliente titular) {
        super(numero, titular);
    }

    public void aplicarRendimentoMensal() {
        BigDecimal rendimento = getSaldo().multiply(TAXA_JUROS)
                .setScale(2, RoundingMode.HALF_EVEN);
        setSaldo(getSaldo().add(rendimento));
        registrarTransacao(new Transacao(TipoTransacao.RENDIMENTO, rendimento));
    }
}