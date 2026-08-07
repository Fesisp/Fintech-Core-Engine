package com.banco.repository;

import com.banco.model.Cliente;
import java.util.List;
import java.util.Optional;

public interface ClienteRepository {
    void salvar(Cliente cliente);
    Optional<Cliente> buscarPorCpf(String cpf);
    List<Cliente> listarTodos();
    void atualizar(Cliente cliente);
    boolean deletar(String cpf);
    boolean existePorCpf(String cpf);
}