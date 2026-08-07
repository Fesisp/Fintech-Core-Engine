package com.banco.model;

import com.banco.util.CpfValidator;
import com.banco.util.ValidationUtils;

import java.time.LocalDateTime;
import java.util.Objects;

public class Cliente {
    private final String cpf;
    private String nome;
    private String email;
    private String telefone;
    private final LocalDateTime dataCadastro;

    public Cliente(String cpf, String nome, String email, String telefone) {
        this.cpf = CpfValidator.validarEFormatar(cpf);
        
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do cliente não pode ser vazio.");
        }
        this.nome = nome.trim();

        if (email != null && !email.isBlank() && !ValidationUtils.isEmailValido(email)) {
            throw new IllegalArgumentException("Formato de e-mail inválido.");
        }
        this.email = email != null ? email.trim() : "";
        this.telefone = telefone != null ? telefone.trim() : "";
        this.dataCadastro = LocalDateTime.now();
    }

    public String getCpf() {
        return cpf;
    }

    public String getCpfLimpo() {
        return CpfValidator.limpar(cpf);
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email != null && !email.isBlank() && !ValidationUtils.isEmailValido(email)) {
            throw new IllegalArgumentException("Formato de e-mail inválido.");
        }
        this.email = email != null ? email.trim() : "";
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone != null ? telefone.trim() : "";
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Cliente cliente = (Cliente) o;
        return Objects.equals(getCpfLimpo(), cliente.getCpfLimpo());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getCpfLimpo());
    }

    @Override
    public String toString() {
        return String.format("Cliente{CPF='%s', Nome='%s', Email='%s', Tel='%s'}", cpf, nome, email, telefone);
    }
}