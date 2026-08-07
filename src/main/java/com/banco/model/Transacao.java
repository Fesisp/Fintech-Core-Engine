package com.banco.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Transacao {
    private final String id;
    private final TipoTransacao tipo;
    private final BigDecimal valor;
    private final LocalDateTime data;
    private final String contaOrigem;
    private final String contaDestino;
    private final String descricao;

    public Transacao(TipoTransacao tipo, BigDecimal valor) {
        this(tipo, valor, null, null, tipo.getDescricao());
    }

    public Transacao(TipoTransacao tipo, BigDecimal valor, String contaDestino) {
        this(tipo, valor, null, contaDestino, tipo.getDescricao());
    }

    public Transacao(TipoTransacao tipo, BigDecimal valor, String contaOrigem, String contaDestino, String descricao) {
        this.id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.tipo = tipo;
        this.valor = valor;
        this.data = LocalDateTime.now();
        this.contaOrigem = contaOrigem;
        this.contaDestino = contaDestino;
        this.descricao = descricao;
    }

    public String getId() {
        return id;
    }

    public TipoTransacao getTipo() {
        return tipo;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDateTime getData() {
        return data;
    }

    public String getContaOrigem() {
        return contaOrigem;
    }

    public String getContaDestino() {
        return contaDestino;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | R$ %.2f | %s", id, tipo, valor, data);
    }
}