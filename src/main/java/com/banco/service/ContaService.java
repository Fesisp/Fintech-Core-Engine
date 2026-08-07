package com.banco.service;

import com.banco.exception.ContaNaoEncontradaException;
import com.banco.exception.FinancialSystemException;
import com.banco.exception.ValorInvalidoException;
import com.banco.model.*;
import com.banco.repository.ClienteRepository;
import com.banco.repository.ContaRepository;
import com.banco.util.ValidationUtils;

import java.math.BigDecimal;
import java.util.List;

public class ContaService {
    private final ContaRepository contaRepository;
    private final ClienteRepository clienteRepository;

    public ContaService(ContaRepository contaRepository, ClienteRepository clienteRepository) {
        this.contaRepository = contaRepository;
        this.clienteRepository = clienteRepository;
    }

    public ContaCorrente criarContaCorrente(String cpfTitular, String numero, BigDecimal limiteChequeEspecial) {
        Cliente titular = buscarClienteOuFalhar(cpfTitular);
        ContaCorrente conta = new ContaCorrente(numero, titular, limiteChequeEspecial);
        contaRepository.salvar(conta);
        return conta;
    }

    public ContaPoupanca criarContaPoupanca(String cpfTitular, String numero) {
        Cliente titular = buscarClienteOuFalhar(cpfTitular);
        ContaPoupanca conta = new ContaPoupanca(numero, titular);
        contaRepository.salvar(conta);
        return conta;
    }

    public ContaInvestimento criarContaInvestimento(String cpfTitular, String numero) {
        Cliente titular = buscarClienteOuFalhar(cpfTitular);
        ContaInvestimento conta = new ContaInvestimento(numero, titular);
        contaRepository.salvar(conta);
        return conta;
    }

    public void depositar(String numeroConta, BigDecimal valor) {
        Conta conta = buscarContaOuFalhar(numeroConta);
        conta.depositar(valor);
        contaRepository.atualizar(conta);
    }

    public void sacar(String numeroConta, BigDecimal valor) {
        Conta conta = buscarContaOuFalhar(numeroConta);
        conta.sacar(valor);
        contaRepository.atualizar(conta);
    }

    public void cadastrarChavePix(String numeroConta, String chavePix) {
        Conta conta = buscarContaOuFalhar(numeroConta);
        // Check if key is already registered in another account
        contaRepository.buscarPorChavePix(chavePix).ifPresent(c -> {
            if (!c.getNumero().equals(conta.getNumero())) {
                throw new FinancialSystemException("A chave PIX '" + chavePix + "' já está cadastrada em outra conta.");
            }
        });

        conta.adicionarChavePix(chavePix);
        contaRepository.atualizar(conta);
    }

    public void transferirPix(String identificadorOrigem, String identificadorDestino, BigDecimal valor) {
        ValidationUtils.validarValorPositivo(valor, "transferência PIX");

        Conta origem = buscarPorNumeroOuChavePix(identificadorOrigem);
        Conta destino = buscarPorNumeroOuChavePix(identificadorDestino);

        if (origem.getNumero().equals(destino.getNumero())) {
            throw new ValorInvalidoException("A conta de origem e destino da transferência não podem ser a mesma.");
        }

        // Deadlock-free locking order based on unique account number comparison
        Conta firstLock = origem.getNumero().compareTo(destino.getNumero()) < 0 ? origem : destino;
        Conta secondLock = origem.getNumero().compareTo(destino.getNumero()) < 0 ? destino : origem;

        synchronized (firstLock) {
            synchronized (secondLock) {
                Transacao pixEnviado = new Transacao(
                    TipoTransacao.PIX_ENVIADO,
                    valor,
                    origem.getNumero(),
                    destino.getNumero(),
                    "PIX para " + destino.getTitular().getNome() + " (Conta " + destino.getNumero() + ")"
                );

                Transacao pixRecebido = new Transacao(
                    TipoTransacao.PIX_RECEBIDO,
                    valor,
                    origem.getNumero(),
                    destino.getNumero(),
                    "PIX de " + origem.getTitular().getNome() + " (Conta " + origem.getNumero() + ")"
                );

                origem.sacar(valor, pixEnviado);
                destino.depositar(valor, pixRecebido);

                contaRepository.atualizar(origem);
                contaRepository.atualizar(destino);
            }
        }
    }

    public BigDecimal aplicarRendimentosGlobais() {
        List<Conta> todas = contaRepository.listarTodas();
        BigDecimal totalRendimentoAplicado = BigDecimal.ZERO;

        for (Conta conta : todas) {
            if (conta instanceof Rendivel rendivel) {
                BigDecimal rend = rendivel.aplicarRendimento();
                totalRendimentoAplicado = totalRendimentoAplicado.add(rend);
                contaRepository.atualizar(conta);
            }
        }
        return totalRendimentoAplicado;
    }

    public Conta buscarContaOuFalhar(String numero) {
        return contaRepository.buscarPorNumero(numero)
                .orElseThrow(() -> new ContaNaoEncontradaException("Conta de número '" + numero + "' não foi encontrada."));
    }

    public Conta buscarPorNumeroOuChavePix(String identificador) {
        if (identificador == null || identificador.isBlank()) {
            throw new IllegalArgumentException("Identificador da conta/chave PIX não pode ser vazio.");
        }
        var porNumero = contaRepository.buscarPorNumero(identificador);
        if (porNumero.isPresent()) {
            return porNumero.get();
        }
        var porPix = contaRepository.buscarPorChavePix(identificador);
        if (porPix.isPresent()) {
            return porPix.get();
        }
        throw new ContaNaoEncontradaException("Nenhuma conta foi encontrada para o número ou chave PIX: '" + identificador + "'");
    }

    public List<Conta> listarContasPorCliente(String cpf) {
        return contaRepository.buscarPorCpfTitular(cpf);
    }

    public List<Conta> listarTodasContas() {
        return contaRepository.listarTodas();
    }

    private Cliente buscarClienteOuFalhar(String cpf) {
        return clienteRepository.buscarPorCpf(cpf)
                .orElseThrow(() -> new ContaNaoEncontradaException("Cliente com CPF '" + cpf + "' não foi cadastrado."));
    }
}
