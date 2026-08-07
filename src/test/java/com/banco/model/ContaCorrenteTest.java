package com.banco.model;

import com.banco.exception.SaldoInsuficienteException;
import com.banco.exception.ValorInvalidoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

class ContaCorrenteTest {

    private Cliente cliente;
    private ContaCorrente contaCorrente;

    @BeforeEach
    void setUp() {
        cliente = new Cliente("52998224725", "Felipe Spinola", "felipe@test.com", "11999998888");
        contaCorrente = new ContaCorrente("1001-9", cliente, new BigDecimal("500.00"));
    }

    @Test
    @DisplayName("Deve depositar valor com sucesso")
    void deveDepositarComSucesso() {
        contaCorrente.depositar(new BigDecimal("1000.00"));
        assertThat(contaCorrente.getSaldo()).isEqualByComparingTo("1000.00");
    }

    @Test
    @DisplayName("Deve sacar utilizando o saldo próprio")
    void deveSacarComSaldoProprio() {
        contaCorrente.depositar(new BigDecimal("1000.00"));
        contaCorrente.sacar(new BigDecimal("400.00"));
        assertThat(contaCorrente.getSaldo()).isEqualByComparingTo("600.00");
    }

    @Test
    @DisplayName("Deve utilizar o cheque especial no saque quando saldo próprio for insuficiente")
    void deveUsarChequeEspecial() {
        contaCorrente.depositar(new BigDecimal("100.00"));
        // Saldo = 100, Limite = 500, Total Disponível = 600
        contaCorrente.sacar(new BigDecimal("400.00"));
        
        assertThat(contaCorrente.getSaldo()).isEqualByComparingTo("-300.00");
        assertThat(contaCorrente.getSaldoTotalDisponivel()).isEqualByComparingTo("200.00");
    }

    @Test
    @DisplayName("Deve lançar SaldoInsuficienteException ao ultrapassar saldo + cheque especial")
    void deveLancarExcecaoAoExcederChequeEspecial() {
        contaCorrente.depositar(new BigDecimal("100.00"));
        
        assertThatThrownBy(() -> contaCorrente.sacar(new BigDecimal("700.00")))
                .isInstanceOf(SaldoInsuficienteException.class);
    }

    @Test
    @DisplayName("Deve cobrar taxa de manutenção mensal")
    void deveCobrarTaxaManutencao() {
        contaCorrente.depositar(new BigDecimal("100.00"));
        contaCorrente.cobrarTaxaManutencao(); // R$ 15,00
        
        assertThat(contaCorrente.getSaldo()).isEqualByComparingTo("85.00");
    }
}
