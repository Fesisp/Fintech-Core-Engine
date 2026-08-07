package com.banco.service;

import com.banco.exception.FinancialSystemException;
import com.banco.exception.SaldoInsuficienteException;
import com.banco.model.ContaCorrente;
import com.banco.model.ContaPoupanca;
import com.banco.repository.InMemoryClienteRepository;
import com.banco.repository.InMemoryContaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

class ContaServiceTest {

    private ClienteService clienteService;
    private ContaService contaService;

    @BeforeEach
    void setUp() {
        var clienteRepo = new InMemoryClienteRepository();
        var contaRepo = new InMemoryContaRepository();
        clienteService = new ClienteService(clienteRepo);
        contaService = new ContaService(contaRepo, clienteRepo);

        // Seed 2 clients with valid CPFs
        clienteService.cadastrarCliente("52998224725", "Felipe Spinola", "felipe@test.com", "11999998888");
        clienteService.cadastrarCliente("12345678909", "Maria Santos", "maria@test.com", "11977776666");
    }

    @Test
    @DisplayName("Deve criar contas para clientes existentes")
    void deveCriarContasComSucesso() {
        ContaCorrente cc = contaService.criarContaCorrente("52998224725", "1001-9", new BigDecimal("500.00"));
        ContaPoupanca cp = contaService.criarContaPoupanca("12345678909", "2001-9");

        assertThat(cc.getNumero()).isEqualTo("1001-9");
        assertThat(cp.getNumero()).isEqualTo("2001-9");
    }

    @Test
    @DisplayName("Deve transferir PIX por número de conta com sucesso")
    void deveTransferirPixPorNumeroConta() {
        ContaCorrente cc = contaService.criarContaCorrente("52998224725", "1001-9", new BigDecimal("0.00"));
        ContaPoupanca cp = contaService.criarContaPoupanca("12345678909", "2001-9");

        contaService.depositar(cc.getNumero(), new BigDecimal("1000.00"));

        contaService.transferirPix("1001-9", "2001-9", new BigDecimal("400.00"));

        assertThat(cc.getSaldo()).isEqualByComparingTo("600.00");
        assertThat(cp.getSaldo()).isEqualByComparingTo("400.00");
        assertThat(cc.getHistorico()).hasSize(2); // Deposito, Pix Enviado
        assertThat(cp.getHistorico()).hasSize(1); // Pix Recebido
    }

    @Test
    @DisplayName("Deve transferir PIX por chave PIX vinculada")
    void deveTransferirPixPorChavePix() {
        ContaCorrente cc = contaService.criarContaCorrente("52998224725", "1001-9", BigDecimal.ZERO);
        ContaPoupanca cp = contaService.criarContaPoupanca("12345678909", "2001-9");

        contaService.cadastrarChavePix(cp.getNumero(), "maria@test.com");
        contaService.depositar(cc.getNumero(), new BigDecimal("1000.00"));

        contaService.transferirPix("1001-9", "maria@test.com", new BigDecimal("350.00"));

        assertThat(cc.getSaldo()).isEqualByComparingTo("650.00");
        assertThat(cp.getSaldo()).isEqualByComparingTo("350.00");
    }

    @Test
    @DisplayName("Deve impedir transferência PIX se a conta de origem não tiver saldo/limite")
    void deveImpedirPixSemSaldo() {
        ContaCorrente cc = contaService.criarContaCorrente("52998224725", "1001-9", BigDecimal.ZERO);
        ContaPoupanca cp = contaService.criarContaPoupanca("12345678909", "2001-9");

        assertThatThrownBy(() -> contaService.transferirPix("1001-9", "2001-9", new BigDecimal("500.00")))
                .isInstanceOf(SaldoInsuficienteException.class);
    }

    @Test
    @DisplayName("Deve impedir cadastrar mesma chave PIX em duas contas diferentes")
    void deveImpedirChavePixDuplicada() {
        ContaCorrente cc = contaService.criarContaCorrente("52998224725", "1001-9", BigDecimal.ZERO);
        ContaPoupanca cp = contaService.criarContaPoupanca("12345678909", "2001-9");

        contaService.cadastrarChavePix(cc.getNumero(), "chave@test.com");

        assertThatThrownBy(() -> contaService.cadastrarChavePix(cp.getNumero(), "chave@test.com"))
                .isInstanceOf(FinancialSystemException.class)
                .hasMessageContaining("já está cadastrada");
    }
}
