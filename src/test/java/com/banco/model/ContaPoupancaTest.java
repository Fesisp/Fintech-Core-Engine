package com.banco.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ContaPoupancaTest {

    private Cliente cliente;
    private ContaPoupanca contaPoupanca;

    @BeforeEach
    void setUp() {
        cliente = new Cliente("52998224725", "Felipe Spinola", "felipe@test.com", "11999998888");
        contaPoupanca = new ContaPoupanca("2001-9", cliente);
    }

    @Test
    @DisplayName("Deve aplicar rendimento mensal de 0.5% sobre o saldo")
    void deveAplicarRendimentoMensal() {
        contaPoupanca.depositar(new BigDecimal("1000.00"));
        BigDecimal rendimento = contaPoupanca.aplicarRendimento(); // 0.5% = 5.00
        
        assertThat(rendimento).isEqualByComparingTo("5.00");
        assertThat(contaPoupanca.getSaldo()).isEqualByComparingTo("1005.00");
    }

    @Test
    @DisplayName("Não deve gerar rendimento se o saldo for zero")
    void naoDeveRenderComSaldoZero() {
        BigDecimal rendimento = contaPoupanca.aplicarRendimento();
        assertThat(rendimento).isEqualByComparingTo("0.00");
        assertThat(contaPoupanca.getSaldo()).isEqualByComparingTo("0.00");
    }
}
