package com.banco.service;

import com.banco.model.Conta;
import com.banco.model.ContaCorrente;
import com.banco.model.ContaInvestimento;
import com.banco.model.TipoTransacao;
import com.banco.model.Transacao;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExtratoService {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public String gerarExtratoFormatado(Conta conta) {
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════════════════════════════════════\n");
        sb.append("                        EXTRATO BANCÁRIO DETALHADO                             \n");
        sb.append("═══════════════════════════════════════════════════════════════════════════════\n");
        sb.append(String.format(" Titular: %-30s CPF: %s%n", conta.getTitular().getNome(), conta.getTitular().getCpf()));
        sb.append(String.format(" Conta:   %-15s Agência: %-10s Tipo: %s%n",
                conta.getNumero(), conta.getAgencia(), conta.getClass().getSimpleName()));
        
        if (!conta.getChavesPix().isEmpty()) {
            sb.append(String.format(" Chaves PIX: %s%n", String.join(", ", conta.getChavesPix())));
        }
        
        sb.append("───────────────────────────────────────────────────────────────────────────────\n");
        sb.append(String.format(" Saldo em Conta:                R$ %,12.2f%n", conta.getSaldo()));

        if (conta instanceof ContaCorrente cc) {
            sb.append(String.format(" Limite Cheque Especial:       R$ %,12.2f%n", cc.getLimiteChequeEspecial()));
            sb.append(String.format(" Saldo Total Disponível:        R$ %,12.2f%n", cc.getSaldoTotalDisponivel()));
        } else if (conta instanceof ContaInvestimento ci) {
            sb.append(String.format(" Total Investido em Ativos:     R$ %,12.2f%n", ci.getValorTotalInvestido()));
            sb.append(String.format(" Patrimônio Total:              R$ %,12.2f%n", ci.getPatrimonioTotal()));
        }

        sb.append("═══════════════════════════════════════════════════════════════════════════════\n");
        sb.append(String.format(" %-8s | %-19s | %-18s | %-12s | %s%n",
                "ID", "Data/Hora", "Tipo", "Valor (R$)", "Descrição"));
        sb.append("───────────────────────────────────────────────────────────────────────────────\n");

        List<Transacao> transacoes = conta.getHistorico();
        if (transacoes.isEmpty()) {
            sb.append("                   NENHUMA TRANSAÇÃO REGISTRADA AINDA                        \n");
        } else {
            for (Transacao t : transacoes) {
                sb.append(String.format(" %-8s | %-19s | %-18s | %12.2f | %s%n",
                        t.getId(),
                        t.getData().format(DATE_FORMATTER),
                        t.getTipo().name(),
                        t.getValor(),
                        t.getDescricao()));
            }
        }

        sb.append("═══════════════════════════════════════════════════════════════════════════════\n");
        sb.append("                                RESUMO DE FLUXO                                \n");
        sb.append("───────────────────────────────────────────────────────────────────────────────\n");

        BigDecimal totalEntradas = transacoes.stream()
                .filter(t -> t.getTipo() == TipoTransacao.DEPOSITO ||
                             t.getTipo() == TipoTransacao.PIX_RECEBIDO ||
                             t.getTipo() == TipoTransacao.RESGATE ||
                             t.getTipo() == TipoTransacao.RENDIMENTO)
                .map(Transacao::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalSaidas = transacoes.stream()
                .filter(t -> t.getTipo() == TipoTransacao.SAQUE ||
                             t.getTipo() == TipoTransacao.PIX_ENVIADO ||
                             t.getTipo() == TipoTransacao.INVESTIMENTO ||
                             t.getTipo() == TipoTransacao.TAXA_MANUTENCAO)
                .map(Transacao::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        sb.append(String.format(" Total Entradas (Créditos/Rendimentos): R$ %,12.2f%n", totalEntradas));
        sb.append(String.format(" Total Saídas (Débitos/Aplicações):    R$ %,12.2f%n", totalSaidas));
        sb.append("═══════════════════════════════════════════════════════════════════════════════\n");

        return sb.toString();
    }
}
