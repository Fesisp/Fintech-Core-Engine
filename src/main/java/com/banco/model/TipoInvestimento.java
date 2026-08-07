package com.banco.model;

import java.math.BigDecimal;

public enum TipoInvestimento {
    CDB_FACIL("CDB Fácil (100% CDI)", new BigDecimal("0.1075"), "Baixo (Renda Fixa)"),
    TESOURO_SELIC("Tesouro Selic 2029", new BigDecimal("0.1175"), "Baixo (Soberano)"),
    LCI_LCA("LCI/LCA Isento de IR", new BigDecimal("0.0950"), "Baixo (Isento IR)"),
    FUNDO_AÇÕES("Fundo de Ações Tech Growth", new BigDecimal("0.1850"), "Alto (Renda Variável)"),
    FII_IMOBILIARIO("Fundo Imobiliário Prime", new BigDecimal("0.1250"), "Médio (FII)");

    private final String nomeExibicao;
    private final BigDecimal taxaRendimentoAnual;
    private final String nivelRisco;

    TipoInvestimento(String nomeExibicao, BigDecimal taxaRendimentoAnual, String nivelRisco) {
        this.nomeExibicao = nomeExibicao;
        this.taxaRendimentoAnual = taxaRendimentoAnual;
        this.nivelRisco = nivelRisco;
    }

    public String getNomeExibicao() {
        return nomeExibicao;
    }

    public BigDecimal getTaxaRendimentoAnual() {
        return taxaRendimentoAnual;
    }

    public BigDecimal getTaxaRendimentoMensal() {
        // Approximate monthly rate from annual rate (compound formula or linear approximation)
        // r_mensal = (1 + r_anual)^(1/12) - 1 ≈ r_anual / 12
        return taxaRendimentoAnual.divide(new BigDecimal("12"), 6, java.math.RoundingMode.HALF_EVEN);
    }

    public String getNivelRisco() {
        return nivelRisco;
    }
}