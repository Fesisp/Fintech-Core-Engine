package com.banco.repository;

import com.banco.exception.ContaJaExisteException;
import com.banco.exception.ContaNaoEncontradaException;
import com.banco.model.Conta;
import com.banco.util.CpfValidator;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryContaRepository implements ContaRepository {
    private final Map<String, Conta> contasPorNumero = new ConcurrentHashMap<>();

    @Override
    public void salvar(Conta conta) {
        if (conta == null) {
            throw new IllegalArgumentException("Conta não pode ser nula.");
        }
        String numero = conta.getNumero();
        if (contasPorNumero.containsKey(numero)) {
            throw new ContaJaExisteException("Já existe uma conta cadastrada com o número: " + numero);
        }
        contasPorNumero.put(numero, conta);
    }

    @Override
    public Optional<Conta> buscarPorNumero(String numero) {
        if (numero == null || numero.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(contasPorNumero.get(numero.trim()));
    }

    @Override
    public Optional<Conta> buscarPorChavePix(String chavePix) {
        if (chavePix == null || chavePix.isBlank()) {
            return Optional.empty();
        }
        String chaveLimpa = chavePix.trim().toLowerCase();
        return contasPorNumero.values().stream()
                .filter(c -> c.getChavesPix().contains(chaveLimpa))
                .findFirst();
    }

    @Override
    public List<Conta> buscarPorCpfTitular(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            return Collections.emptyList();
        }
        String cpfLimpo = CpfValidator.limpar(cpf);
        return contasPorNumero.values().stream()
                .filter(c -> c.getTitular().getCpfLimpo().equals(cpfLimpo))
                .toList();
    }

    @Override
    public List<Conta> listarTodas() {
        return new ArrayList<>(contasPorNumero.values());
    }

    @Override
    public void atualizar(Conta conta) {
        if (conta == null) {
            throw new IllegalArgumentException("Conta não pode ser nula.");
        }
        String numero = conta.getNumero();
        if (!contasPorNumero.containsKey(numero)) {
            throw new ContaNaoEncontradaException("Conta não encontrada para o número: " + numero);
        }
        contasPorNumero.put(numero, conta);
    }

    @Override
    public boolean deletar(String numero) {
        if (numero == null) return false;
        return contasPorNumero.remove(numero.trim()) != null;
    }

    @Override
    public boolean existePorNumero(String numero) {
        if (numero == null) return false;
        return contasPorNumero.containsKey(numero.trim());
    }
}
