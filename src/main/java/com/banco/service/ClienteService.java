package com.banco.service;

import com.banco.exception.ClienteNaoEncontradoException;
import com.banco.model.Cliente;
import com.banco.repository.ClienteRepository;

import java.util.List;

public class ClienteService {
    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public Cliente cadastrarCliente(String cpf, String nome, String email, String telefone) {
        Cliente cliente = new Cliente(cpf, nome, email, telefone);
        clienteRepository.salvar(cliente);
        return cliente;
    }

    public Cliente buscarPorCpf(String cpf) {
        return clienteRepository.buscarPorCpf(cpf)
                .orElseThrow(() -> new ClienteNaoEncontradoException("Cliente com CPF '" + cpf + "' não foi encontrado."));
    }

    public List<Cliente> listarTodos() {
        return clienteRepository.listarTodos();
    }
}
