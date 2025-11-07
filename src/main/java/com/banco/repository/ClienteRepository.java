package com.banco.repository;

import com.banco.model.Cliente;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteRepository {
    private final List<Cliente> clientes = new ArrayList<>();

    public void salvar(Cliente cliente) {
        if (buscarPorCpf(cliente.getCpf()).isPresent()) {
            throw new IllegalArgumentException("Cliente já cadastrado com este CPF");
        }
        clientes.add(cliente);
    }

    public Optional<Cliente> buscarPorCpf(String cpf) {
        return clientes.stream()
                .filter(c -> c.getCpf().equals(cpf))
                .findFirst();
    }

    public List<Cliente> listarTodos() {
        return new ArrayList<>(clientes);
    }

    public void atualizar(Cliente cliente) {
        Optional<Cliente> clienteExistente = buscarPorCpf(cliente.getCpf());
        if (clienteExistente.isEmpty()) {
            throw new IllegalArgumentException("Cliente não encontrado");
        }
        clientes.remove(clienteExistente.get());
        clientes.add(cliente);
    }

    public void deletar(String cpf) {
        clientes.removeIf(c -> c.getCpf().equals(cpf));
    }
}