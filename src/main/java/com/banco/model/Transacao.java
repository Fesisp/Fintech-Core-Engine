package com.banco.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transacao {
    private TipoTransacao tipo;
    private BigDecimal valor;
    private LocalDateTime data;
    private String contaDestino; // Usado para PIX

    public Transacao() {
    }

    public Transacao(TipoTransacao tipo, BigDecimal valor, LocalDateTime data, String contaDestino) {
        this.tipo = tipo;
        this.valor = valor;
        this.data = data;
        this.contaDestino = contaDestino;
    }

    public Transacao(TipoTransacao tipo, BigDecimal valor) {
        this.tipo = tipo;
        this.valor = valor;
        this.data = LocalDateTime.now();
    }

    public Transacao(TipoTransacao tipo, BigDecimal valor, String contaDestino) {
        this(tipo, valor);
        this.contaDestino = contaDestino;
    }

    public TipoTransacao getTipo() {
        return tipo;
    }

    public void setTipo(TipoTransacao tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public LocalDateTime getData() {
        return data;
    }

    public void setData(LocalDateTime data) {
        this.data = data;
    }

    public String getContaDestino() {
        return contaDestino;
    }

    public void setContaDestino(String contaDestino) {
        this.contaDestino = contaDestino;
    }
}