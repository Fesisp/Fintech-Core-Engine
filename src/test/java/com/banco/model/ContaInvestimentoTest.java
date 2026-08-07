package com.banco.model;

import com.banco.exception.SaldoInsuficienteException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

class ContaInvestimentoTest {

    private Cliente cliente;
    private ContaInvestimento contaInvestimento;

    @BeforeEach
    void setUp() {
        cliente = new Cliente("52998224725", "Felipe Spinola", "felipe@test.com", "11999998888");
        contaInvestimento = new ContaInvestimento("3001-9", cliente);
    }

    @Test
    @DisplayName("Deve investir em CDB deduzindo do saldo de caixa e adicionando à carteira")
    void deveInvestirComSucesso() {
        contaInvestimento.depositar(new BigDecimal("5000.00"));
        
        Investimento inv = contaInvestimento.investir(TipoInvestimento.CDB_FACIL, new BigDecimal("2000.00"));
        
        assertThat(contaInvestimento.getSaldo()).isEqualByComparingTo("3000.00");
        assertThat(contaInvestimento.getValorTotalInvestido()).isEqualByComparingTo("2000.00");
        assertThat(contaInvestimento.getPatrimonioTotal()).isEqualByComparingTo("5000.00");
        assertThat(contaInvestimento.getCarteira()).hasSize(1);
        assertThat(inv.getTipo()).isEqualTo(TipoInvestimento.CDB_FACIL);
    }

    @Test
    @DisplayName("Deve rejeitar investimento maior que o saldo livre em conta")
    void deveRejeitarInvestimentoSemSaldo() {
        contaInvestimento.depositar(new BigDecimal("500.00"));
        
        assertThatThrownBy(() -> contaInvestimento.investir(TipoInvestimento.TESOURO_SELIC, new BigDecimal("1000.00")))
                .isInstanceOf(SaldoInsuficienteException.class);
    }

    @Test
    @DisplayName("Deve resgatar investimento e creditar no saldo de caixa")
    void deveResgatarInvestimento() {
        contaInvestimento.depositar(new BigDecimal("5000.00"));
        Investimento inv = contaInvestimento.investir(TipoInvestimento.CDB_FACIL, new BigDecimal("2000.00"));
        
        BigDecimal resgatado = contaInvestimento.resgatarInvestimento(inv.getId(), new BigDecimal("2000.00"));
        
        assertThat(resgatado).isEqualByComparingTo("2000.00");
        assertThat(contaInvestimento.getSaldo()).isEqualByComparingTo("5000.00");
        assertThat(contaInvestimento.getCarteira()).isEmpty();
    }
}
