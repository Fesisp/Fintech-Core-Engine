package com.banco.model;

public enum TipoTransacao {
    DEPOSITO("Depósito em Conta"),
    SAQUE("Saque em Caixas"),
    PIX_ENVIADO("PIX Enviado"),
    PIX_RECEBIDO("PIX Recebido"),
    INVESTIMENTO("Aplicação de Investimento"),
    RESGATE("Resgate de Investimento"),
    RENDIMENTO("Rendimento de Poupança/Investimento"),
    TAXA_MANUTENCAO("Taxa de Manutenção");

    private final String descricao;

    TipoTransacao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}