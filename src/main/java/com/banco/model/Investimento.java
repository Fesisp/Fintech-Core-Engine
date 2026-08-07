package com.banco.model;

import com.banco.util.ValidationUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

public class Investimento {
    private final String id;
    private final TipoInvestimento tipo;
    private final BigDecimal valorAplicado;
    private BigDecimal valorAtual;
    private final LocalDateTime dataAplicacao;

    public Investimento(TipoInvestimento tipo, BigDecimal valorAplicado) {
        ValidationUtils.validarValorPositivo(valorAplicado, "investimento");
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo de investimento é obrigatório.");
        }
        this.id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.tipo = tipo;
        this.valorAplicado = valorAplicado;
        this.valorAtual = valorAplicado;
        this.dataAplicacao = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public TipoInvestimento getTipo() {
        return tipo;
    }

    public BigDecimal getValorAplicado() {
        return valorAplicado;
    }

    public BigDecimal getValorAtual() {
        return valorAtual;
    }

    public LocalDateTime getDataAplicacao() {
        return dataAplicacao;
    }

    public BigDecimal calcularRendimentoAcumulado() {
        return valorAtual.subtract(valorAplicado);
    }

    public BigDecimal simularRendimentoMensal() {
        BigDecimal rendimento = valorAtual.multiply(tipo.getTaxaRendimentoMensal())
                .setScale(2, RoundingMode.HALF_EVEN);
        this.valorAtual = this.valorAtual.add(rendimento);
        return rendimento;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | Aplicado: R$ %.2f | Atual: R$ %.2f",
                id, tipo.getNomeExibicao(), valorAplicado, valorAtual);
    }
}
