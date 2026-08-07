package com.banco.repository;

import com.banco.exception.ClienteJaExisteException;
import com.banco.exception.ClienteNaoEncontradoException;
import com.banco.model.Cliente;
import com.banco.util.CpfValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryClienteRepository implements ClienteRepository {
    private final Map<String, Cliente> clientesPorCpf = new ConcurrentHashMap<>();

    @Override
    public void salvar(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não pode ser nulo.");
        }
        String cpfLimpo = cliente.getCpfLimpo();
        if (clientesPorCpf.containsKey(cpfLimpo)) {
            throw new ClienteJaExisteException("Já existe um cliente cadastrado com o CPF: " + cliente.getCpf());
        }
        clientesPorCpf.put(cpfLimpo, cliente);
    }

    @Override
    public Optional<Cliente> buscarPorCpf(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            return Optional.empty();
        }
        String cpfLimpo = CpfValidator.limpar(cpf);
        return Optional.ofNullable(clientesPorCpf.get(cpfLimpo));
    }

    @Override
    public List<Cliente> listarTodos() {
        return new ArrayList<>(clientesPorCpf.values());
    }

    @Override
    public void atualizar(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não pode ser nulo.");
        }
        String cpfLimpo = cliente.getCpfLimpo();
        if (!clientesPorCpf.containsKey(cpfLimpo)) {
            throw new ClienteNaoEncontradoException("Cliente não encontrado para o CPF: " + cliente.getCpf());
        }
        clientesPorCpf.put(cpfLimpo, cliente);
    }

    @Override
    public boolean deletar(String cpf) {
        if (cpf == null) return false;
        String cpfLimpo = CpfValidator.limpar(cpf);
        return clientesPorCpf.remove(cpfLimpo) != null;
    }

    @Override
    public boolean existePorCpf(String cpf) {
        if (cpf == null) return false;
        String cpfLimpo = CpfValidator.limpar(cpf);
        return clientesPorCpf.containsKey(cpfLimpo);
    }
}
