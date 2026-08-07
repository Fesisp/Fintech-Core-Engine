package com.banco.model;

import com.banco.exception.SaldoInsuficienteException;
import com.banco.exception.ValorInvalidoException;
import com.banco.util.ValidationUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class ContaInvestimento extends Conta implements Rendivel {
    private final List<Investimento> carteira;

    public ContaInvestimento(String numero, Cliente titular) {
        super(numero, titular);
        this.carteira = Collections.synchronizedList(new ArrayList<>());
    }

    public List<Investimento> getCarteira() {
        return Collections.unmodifiableList(new ArrayList<>(carteira));
    }

    @Override
    public BigDecimal getSaldoTotalDisponivel() {
        return getSaldo();
    }

    public synchronized BigDecimal getValorTotalInvestido() {
        return carteira.stream()
                .map(Investimento::getValorAtual)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public synchronized BigDecimal getPatrimonioTotal() {
        return getSaldo().add(getValorTotalInvestido());
    }

    public synchronized Investimento investir(TipoInvestimento tipo, BigDecimal valor) {
        ValidationUtils.validarValorPositivo(valor, "investimento");
        if (valor.compareTo(getSaldo()) > 0) {
            throw new SaldoInsuficienteException(
                String.format("Saldo em conta insuficiente para investir R$ %.2f. Saldo disponível: R$ %.2f",
                    valor, getSaldo()));
        }

        setSaldo(getSaldo().subtract(valor));
        Investimento investimento = new Investimento(tipo, valor);
        carteira.add(investimento);
        
        registrarTransacao(new Transacao(
            TipoTransacao.INVESTIMENTO,
            valor,
            null,
            null,
            "Aplicação em " + tipo.getNomeExibicao()
        ));
        
        return investimento;
    }

    public synchronized BigDecimal resgatarInvestimento(String investimentoId, BigDecimal valorResgate) {
        ValidationUtils.validarValorPositivo(valorResgate, "resgate");
        
        Investimento inv = carteira.stream()
                .filter(i -> i.getId().equalsIgnoreCase(investimentoId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Investimento com ID '" + investimentoId + "' não foi encontrado."));

        if (valorResgate.compareTo(inv.getValorAtual()) > 0) {
            throw new ValorInvalidoException(
                String.format("Valor de resgate (R$ %.2f) maior que o saldo atual do ativo (R$ %.2f).",
                    valorResgate, inv.getValorAtual()));
        }

        // Add funds back to account cash balance
        setSaldo(getSaldo().add(valorResgate));

        if (valorResgate.compareTo(inv.getValorAtual()) == 0) {
            carteira.remove(inv);
        } else {
            // Partial redemption: reconstruct investment or adjust internal balance
            BigDecimal novoValor = inv.getValorAtual().subtract(valorResgate);
            carteira.remove(inv);
            Investimento ajustado = new Investimento(inv.getTipo(), novoValor);
            carteira.add(ajustado);
        }

        registrarTransacao(new Transacao(
            TipoTransacao.RESGATE,
            valorResgate,
            null,
            null,
            "Resgate de investimento (" + inv.getTipo().getNomeExibicao() + ")"
        ));

        return valorResgate;
    }

    @Override
    public synchronized BigDecimal aplicarRendimento() {
        BigDecimal totalRendimentoMes = BigDecimal.ZERO;
        for (Investimento inv : carteira) {
            BigDecimal rend = inv.simularRendimentoMensal();
            totalRendimentoMes = totalRendimentoMes.add(rend);
        }
        if (totalRendimentoMes.compareTo(BigDecimal.ZERO) > 0) {
            registrarTransacao(new Transacao(
                TipoTransacao.RENDIMENTO,
                totalRendimentoMes,
                null,
                null,
                "Rendimento mensal da carteira de investimentos"
            ));
        }
        return totalRendimentoMes;
    }
}