package com.banco.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ContaPoupanca extends Conta implements Rendivel {
    private static final BigDecimal TAXA_JUROS_PADRAO = new BigDecimal("0.005"); // 0.5% ao mês
    private final BigDecimal taxaJurosMensal;

    public ContaPoupanca(String numero, Cliente titular) {
        this(numero, titular, TAXA_JUROS_PADRAO);
    }

    public ContaPoupanca(String numero, Cliente titular, BigDecimal taxaJurosMensal) {
        super(numero, titular);
        this.taxaJurosMensal = taxaJurosMensal != null ? taxaJurosMensal : TAXA_JUROS_PADRAO;
    }

    public BigDecimal getTaxaJurosMensal() {
        return taxaJurosMensal;
    }

    @Override
    public BigDecimal getSaldoTotalDisponivel() {
        return getSaldo();
    }

    @Override
    public synchronized BigDecimal aplicarRendimento() {
        if (getSaldo().compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal rendimento = getSaldo().multiply(taxaJurosMensal)
                .setScale(2, RoundingMode.HALF_EVEN);
        setSaldo(getSaldo().add(rendimento));
        registrarTransacao(new Transacao(TipoTransacao.RENDIMENTO, rendimento, null, null, "Rendimento mensal da poupança (0.5%)"));
        return rendimento;
    }
}