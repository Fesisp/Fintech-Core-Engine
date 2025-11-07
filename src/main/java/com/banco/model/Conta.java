package com.banco.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public abstract class Conta {
    private String numero;
    private Cliente titular;
    private BigDecimal saldo;
    private List<Transacao> historico;

    public Conta() {
    }

    public Conta(String numero, Cliente titular) {
        this.numero = numero;
        this.titular = titular;
        this.saldo = BigDecimal.ZERO;
        this.historico = new ArrayList<>();
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public Cliente getTitular() {
        return titular;
    }

    public void setTitular(Cliente titular) {
        this.titular = titular;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }

    public List<Transacao> getHistorico() {
        return historico;
    }

    public void setHistorico(List<Transacao> historico) {
        this.historico = historico;
    }

    public void depositar(BigDecimal valor) {
        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor do depósito deve ser maior que zero");
        }
        this.saldo = this.saldo.add(valor);
        registrarTransacao(new Transacao(TipoTransacao.DEPOSITO, valor));
    }

    public void sacar(BigDecimal valor) {
        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor do saque deve ser maior que zero");
        }
        if (valor.compareTo(this.saldo) > 0) {
            throw new IllegalArgumentException("Saldo insuficiente");
        }
        this.saldo = this.saldo.subtract(valor);
        registrarTransacao(new Transacao(TipoTransacao.SAQUE, valor));
    }

    public void transferirPix(Conta destino, BigDecimal valor) {
        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor da transferência deve ser maior que zero");
        }
        if (valor.compareTo(this.saldo) > 0) {
            throw new IllegalArgumentException("Saldo insuficiente");
        }
        this.sacar(valor);
        destino.depositar(valor);
        registrarTransacao(new Transacao(TipoTransacao.PIX_ENVIADO, valor, destino.getNumero()));
        destino.registrarTransacao(new Transacao(TipoTransacao.PIX_RECEBIDO, valor, this.getNumero()));
    }

    protected void registrarTransacao(Transacao transacao) {
        this.historico.add(transacao);
    }
}