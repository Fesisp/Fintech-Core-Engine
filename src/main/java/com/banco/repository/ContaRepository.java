package com.banco.repository;

import com.banco.model.Conta;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ContaRepository {
    private final List<Conta> contas = new ArrayList<>();

    public void salvar(Conta conta) {
        if (buscarPorNumero(conta.getNumero()).isPresent()) {
            throw new IllegalArgumentException("Já existe uma conta com este número");
        }
        contas.add(conta);
    }

    public Optional<Conta> buscarPorNumero(String numero) {
        return contas.stream()
                .filter(c -> c.getNumero().equals(numero))
                .findFirst();
    }

    public List<Conta> buscarContasPorCpfTitular(String cpf) {
        return contas.stream()
                .filter(c -> c.getTitular().getCpf().equals(cpf))
                .toList();
    }

    public List<Conta> listarTodas() {
        return new ArrayList<>(contas);
    }

    public void atualizar(Conta conta) {
        Optional<Conta> contaExistente = buscarPorNumero(conta.getNumero());
        if (contaExistente.isEmpty()) {
            throw new IllegalArgumentException("Conta não encontrada");
        }
        contas.remove(contaExistente.get());
        contas.add(conta);
    }

    public void deletar(String numero) {
        contas.removeIf(c -> c.getNumero().equals(numero));
    }
}