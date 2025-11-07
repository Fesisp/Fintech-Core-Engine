package com.banco.model;

import java.math.BigDecimal;

public enum TipoInvestimento {
    RENDA_FIXA(new BigDecimal("0.10")), // 10% ao ano
    RENDA_VARIAVEL(new BigDecimal("0.15")), // 15% ao ano
    TESOURO_DIRETO(new BigDecimal("0.12")); // 12% ao ano

    private final BigDecimal taxaRendimento;

    TipoInvestimento(BigDecimal taxaRendimento) {
        this.taxaRendimento = taxaRendimento;
    }

    public BigDecimal getTaxaRendimento() {
        return taxaRendimento;
    }
}