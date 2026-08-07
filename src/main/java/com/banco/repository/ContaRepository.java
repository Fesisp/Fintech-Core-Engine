package com.banco.repository;

import com.banco.model.Conta;
import java.util.List;
import java.util.Optional;

public interface ContaRepository {
    void salvar(Conta conta);
    Optional<Conta> buscarPorNumero(String numero);
    Optional<Conta> buscarPorChavePix(String chavePix);
    List<Conta> buscarPorCpfTitular(String cpf);
    List<Conta> listarTodas();
    void atualizar(Conta conta);
    boolean deletar(String numero);
    boolean existePorNumero(String numero);
}