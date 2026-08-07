package com.banco.model;

import com.banco.util.ValidationUtils;

import java.math.BigDecimal;

public class ContaCorrente extends Conta implements Tributavel {
    private BigDecimal limiteChequeEspecial;
    private final BigDecimal taxaManutencaoMensal;

    public ContaCorrente(String numero, Cliente titular, BigDecimal limiteChequeEspecial) {
        this(numero, titular, limiteChequeEspecial, new BigDecimal("15.00"));
    }

    public ContaCorrente(String numero, Cliente titular, BigDecimal limiteChequeEspecial, BigDecimal taxaManutencaoMensal) {
        super(numero, titular);
        if (limiteChequeEspecial != null && limiteChequeEspecial.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("O limite de cheque especial não pode ser negativo.");
        }
        this.limiteChequeEspecial = limiteChequeEspecial != null ? limiteChequeEspecial : BigDecimal.ZERO;
        this.taxaManutencaoMensal = taxaManutencaoMensal != null ? taxaManutencaoMensal : BigDecimal.ZERO;
    }

    public BigDecimal getLimiteChequeEspecial() {
        return limiteChequeEspecial;
    }

    public void setLimiteChequeEspecial(BigDecimal limiteChequeEspecial) {
        if (limiteChequeEspecial != null && limiteChequeEspecial.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("O limite não pode ser negativo.");
        }
        this.limiteChequeEspecial = limiteChequeEspecial != null ? limiteChequeEspecial : BigDecimal.ZERO;
    }

    @Override
    public BigDecimal getSaldoTotalDisponivel() {
        return getSaldo().add(limiteChequeEspecial);
    }

    @Override
    public BigDecimal calcularImpostoOuTaxa() {
        return taxaManutencaoMensal;
    }

    public synchronized void cobrarTaxaManutencao() {
        if (taxaManutencaoMensal.compareTo(BigDecimal.ZERO) > 0) {
            setSaldo(getSaldo().subtract(taxaManutencaoMensal));
            registrarTransacao(new Transacao(TipoTransacao.TAXA_MANUTENCAO, taxaManutencaoMensal));
        }
    }
}