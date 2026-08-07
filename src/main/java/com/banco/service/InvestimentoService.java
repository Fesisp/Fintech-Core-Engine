package com.banco.service;

import com.banco.exception.FinancialSystemException;
import com.banco.model.Conta;
import com.banco.model.ContaInvestimento;
import com.banco.model.Investimento;
import com.banco.model.TipoInvestimento;
import com.banco.repository.ContaRepository;

import java.math.BigDecimal;
import java.util.List;

public class InvestimentoService {
    private final ContaRepository contaRepository;

    public InvestimentoService(ContaRepository contaRepository) {
        this.contaRepository = contaRepository;
    }

    public Investimento aplicar(String numeroConta, TipoInvestimento tipo, BigDecimal valor) {
        Conta conta = buscarContaInvestimentoOuFalhar(numeroConta);
        ContaInvestimento contaInv = (ContaInvestimento) conta;
        
        Investimento investimento = contaInv.investir(tipo, valor);
        contaRepository.atualizar(contaInv);
        return investimento;
    }

    public BigDecimal resgatar(String numeroConta, String investimentoId, BigDecimal valor) {
        Conta conta = buscarContaInvestimentoOuFalhar(numeroConta);
        ContaInvestimento contaInv = (ContaInvestimento) conta;

        BigDecimal valorResgatado = contaInv.resgatarInvestimento(investimentoId, valor);
        contaRepository.atualizar(contaInv);
        return valorResgatado;
    }

    public List<Investimento> listarCarteira(String numeroConta) {
        Conta conta = buscarContaInvestimentoOuFalhar(numeroConta);
        ContaInvestimento contaInv = (ContaInvestimento) conta;
        return contaInv.getCarteira();
    }

    private Conta buscarContaInvestimentoOuFalhar(String numeroConta) {
        Conta conta = contaRepository.buscarPorNumero(numeroConta)
                .orElseThrow(() -> new FinancialSystemException("Conta com número '" + numeroConta + "' não foi encontrada."));

        if (!(conta instanceof ContaInvestimento)) {
            throw new FinancialSystemException("A conta '" + numeroConta + "' não é uma Conta de Investimento.");
        }
        return conta;
    }
}
