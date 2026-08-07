package com.banco.model;

import com.banco.exception.ChavePixInvalidaException;
import com.banco.exception.ChavePixJaCadastradaException;
import com.banco.exception.SaldoInsuficienteException;
import com.banco.util.ValidationUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public abstract class Conta {
    private final String numero;
    private final String agencia;
    private final Cliente titular;
    private BigDecimal saldo;
    private final Set<String> chavesPix;
    private final List<Transacao> historico;
    private final LocalDateTime dataCriacao;
    private boolean ativa;

    public Conta(String numero, Cliente titular) {
        this(numero, "0001", titular);
    }

    public Conta(String numero, String agencia, Cliente titular) {
        if (numero == null || numero.trim().isEmpty()) {
            throw new IllegalArgumentException("Número da conta é obrigatório.");
        }
        if (titular == null) {
            throw new IllegalArgumentException("Titular da conta é obrigatório.");
        }
        this.numero = numero.trim();
        this.agencia = agencia != null ? agencia.trim() : "0001";
        this.titular = titular;
        this.saldo = BigDecimal.ZERO;
        this.chavesPix = new HashSet<>();
        this.historico = Collections.synchronizedList(new ArrayList<>());
        this.dataCriacao = LocalDateTime.now();
        this.ativa = true;
    }

    public String getNumero() {
        return numero;
    }

    public String getAgencia() {
        return agencia;
    }

    public Cliente getTitular() {
        return titular;
    }

    public synchronized BigDecimal getSaldo() {
        return saldo;
    }

    protected synchronized void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }

    public Set<String> getChavesPix() {
        return Collections.unmodifiableSet(chavesPix);
    }

    public List<Transacao> getHistorico() {
        return Collections.unmodifiableList(new ArrayList<>(historico));
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public boolean isAtiva() {
        return ativa;
    }

    public void setAtiva(boolean ativa) {
        this.ativa = ativa;
    }

    public abstract BigDecimal getSaldoTotalDisponivel();

    public synchronized void depositar(BigDecimal valor) {
        depositar(valor, new Transacao(TipoTransacao.DEPOSITO, valor));
    }

    public synchronized void depositar(BigDecimal valor, Transacao transacaoCustomizada) {
        ValidationUtils.validarValorPositivo(valor, "depósito");
        this.saldo = this.saldo.add(valor);
        registrarTransacao(transacaoCustomizada);
    }

    public synchronized void sacar(BigDecimal valor) {
        sacar(valor, new Transacao(TipoTransacao.SAQUE, valor));
    }

    public synchronized void sacar(BigDecimal valor, Transacao transacaoCustomizada) {
        ValidationUtils.validarValorPositivo(valor, "saque");
        if (valor.compareTo(getSaldoTotalDisponivel()) > 0) {
            throw new SaldoInsuficienteException(
                String.format("Saldo insuficiente. Solicitado: R$ %.2f, Disponível: R$ %.2f",
                    valor, getSaldoTotalDisponivel()));
        }
        this.saldo = this.saldo.subtract(valor);
        registrarTransacao(transacaoCustomizada);
    }

    public synchronized void adicionarChavePix(String chave) {
        if (chave == null || chave.trim().isEmpty()) {
            throw new ChavePixInvalidaException("A chave PIX não pode ser vazia.");
        }
        String chaveLimpa = chave.trim().toLowerCase();
        if (chavesPix.contains(chaveLimpa)) {
            throw new ChavePixJaCadastradaException("Chave PIX '" + chave + "' já está vinculada a esta conta.");
        }
        chavesPix.add(chaveLimpa);
    }

    public synchronized void removerChavePix(String chave) {
        if (chave != null) {
            chavesPix.remove(chave.trim().toLowerCase());
        }
    }

    public void registrarTransacao(Transacao transacao) {
        if (transacao != null) {
            this.historico.add(transacao);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Conta conta = (Conta) o;
        return Objects.equals(numero, conta.numero);
    }

    @Override
    public int hashCode() {
        return Objects.hash(numero);
    }

    @Override
    public String toString() {
        return String.format("%s - N° %s (Ag: %s) | Titular: %s | Saldo: R$ %.2f",
                getClass().getSimpleName(), numero, agencia, titular.getNome(), saldo);
    }
}