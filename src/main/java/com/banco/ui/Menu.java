package com.banco.ui;

import com.banco.model.*;
import com.banco.repository.ClienteRepository;
import com.banco.repository.ContaRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class Menu {
    private final Scanner scanner = new Scanner(System.in);
    private final ClienteRepository clienteRepository = new ClienteRepository();
    private final ContaRepository contaRepository = new ContaRepository();

    private void limparTela() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    private void pausar() {
        System.out.println("\nPressione ENTER para continuar...");
        scanner.nextLine();
    }

    public void iniciar() {
        while (true) {
            limparTela();
            exibirMenuPrincipal();
            String input = scanner.nextLine().trim();
            int opcao;
            try {
                opcao = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("\nOpção inválida! Por favor, digite um número.");
                pausar();
                continue;
            }

            try {
                switch (opcao) {
                    case 1 -> cadastrarCliente();
                    case 2 -> criarConta();
                    case 3 -> realizarDeposito();
                    case 4 -> realizarSaque();
                    case 5 -> realizarPix();
                    case 6 -> consultarSaldo();
                    case 7 -> consultarExtrato();
                    case 8 -> realizarInvestimento();
                    case 0 -> {
                        System.out.println("\nEncerrando o sistema...");
                        return;
                    }
                    default -> {
                        System.out.println("\nOpção inválida!");
                        pausar();
                    }
                }
            } catch (Exception e) {
                System.out.println("\nErro: " + e.getMessage());
                pausar();
            }
        }
    }

    private void exibirMenuPrincipal() {
        System.out.println("╔════════════════════════════╗");
        System.out.println("║      SISTEMA BANCÁRIO      ║");
        System.out.println("╠════════════════════════════╣");
        System.out.println("║  1. Cadastrar Cliente      ║");
        System.out.println("║  2. Criar Conta           ║");
        System.out.println("║  3. Realizar Depósito     ║");
        System.out.println("║  4. Realizar Saque        ║");
        System.out.println("║  5. Realizar PIX          ║");
        System.out.println("║  6. Consultar Saldo       ║");
        System.out.println("║  7. Consultar Extrato     ║");
        System.out.println("║  8. Realizar Investimento ║");
        System.out.println("║  0. Sair                  ║");
        System.out.println("╚════════════════════════════╝");
        System.out.print("\nEscolha uma opção: ");
    }

    private void cadastrarCliente() {
        System.out.println("\n=== CADASTRO DE CLIENTE ===");
        System.out.print("CPF: ");
        String cpf = scanner.nextLine();
        System.out.print("Nome: ");
        String nome = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Telefone: ");
        String telefone = scanner.nextLine();

        try {
            Cliente cliente = new Cliente(cpf, nome, email, telefone);
            clienteRepository.salvar(cliente);
            System.out.println("Cliente cadastrado com sucesso!");
        } catch (IllegalArgumentException e) {
            System.out.println("Erro ao cadastrar cliente: " + e.getMessage());
        }
    }

    private void criarConta() {
        System.out.println("\n=== CRIAÇÃO DE CONTA ===");
        System.out.print("CPF do titular: ");
        String cpf = scanner.nextLine();

        Cliente cliente = clienteRepository.buscarPorCpf(cpf)
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado"));

        System.out.println("\nTipo de conta:");
        System.out.println("1. Conta Corrente");
        System.out.println("2. Conta Poupança");
        System.out.println("3. Conta Investimento");
        System.out.print("Escolha o tipo de conta: ");
        int tipoConta = scanner.nextInt();
        scanner.nextLine(); // Limpar o buffer

        System.out.print("Número da conta: ");
        String numero = scanner.nextLine();

        try {
            Conta conta = switch (tipoConta) {
                case 1 -> {
                    System.out.print("Limite do cheque especial: ");
                    BigDecimal limite = scanner.nextBigDecimal();
                    yield new ContaCorrente(numero, cliente, limite);
                }
                case 2 -> new ContaPoupanca(numero, cliente);
                case 3 -> {
                    System.out.println("\nTipo de investimento:");
                    System.out.println("1. Renda Fixa");
                    System.out.println("2. Renda Variável");
                    System.out.println("3. Tesouro Direto");
                    System.out.print("Escolha o tipo de investimento: ");
                    int tipoInv = scanner.nextInt();
                    TipoInvestimento tipoInvestimento = switch (tipoInv) {
                        case 1 -> TipoInvestimento.RENDA_FIXA;
                        case 2 -> TipoInvestimento.RENDA_VARIAVEL;
                        case 3 -> TipoInvestimento.TESOURO_DIRETO;
                        default -> throw new IllegalArgumentException("Tipo de investimento inválido");
                    };
                    yield new ContaInvestimento(numero, cliente, tipoInvestimento);
                }
                default -> throw new IllegalArgumentException("Tipo de conta inválido");
            };

            contaRepository.salvar(conta);
            System.out.println("Conta criada com sucesso!");
            scanner.nextLine(); // Limpar o buffer após operações com nextInt/nextBigDecimal
        } catch (IllegalArgumentException e) {
            System.out.println("Erro ao criar conta: " + e.getMessage());
            scanner.nextLine(); // Limpar o buffer em caso de erro
        }
    }

    private void realizarDeposito() {
        System.out.println("\n=== DEPÓSITO ===");
        System.out.print("Número da conta: ");
        String numero = scanner.nextLine();

        try {
            Conta conta = contaRepository.buscarPorNumero(numero)
                    .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada"));

            System.out.print("Valor do depósito: ");
            BigDecimal valor = scanner.nextBigDecimal();
            scanner.nextLine(); // Limpar o buffer

            conta.depositar(valor);
            contaRepository.atualizar(conta);
            System.out.println("Depósito realizado com sucesso!");
        } catch (IllegalArgumentException e) {
            System.out.println("Erro ao realizar depósito: " + e.getMessage());
            scanner.nextLine(); // Limpar o buffer
        }
    }

    private void realizarSaque() {
        System.out.println("\n=== SAQUE ===");
        System.out.print("Número da conta: ");
        String numero = scanner.nextLine();

        try {
            Conta conta = contaRepository.buscarPorNumero(numero)
                    .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada"));

            System.out.print("Valor do saque: ");
            BigDecimal valor = scanner.nextBigDecimal();
            scanner.nextLine(); // Limpar o buffer

            conta.sacar(valor);
            contaRepository.atualizar(conta);
            System.out.println("Saque realizado com sucesso!");
        } catch (IllegalArgumentException e) {
            System.out.println("Erro ao realizar saque: " + e.getMessage());
            scanner.nextLine(); // Limpar o buffer
        }
    }

    private void realizarPix() {
        System.out.println("\n=== TRANSFERÊNCIA PIX ===");
        System.out.print("Número da conta de origem: ");
        String numeroOrigem = scanner.nextLine();
        System.out.print("Número da conta de destino: ");
        String numeroDestino = scanner.nextLine();

        try {
            Conta origem = contaRepository.buscarPorNumero(numeroOrigem)
                    .orElseThrow(() -> new IllegalArgumentException("Conta de origem não encontrada"));
            Conta destino = contaRepository.buscarPorNumero(numeroDestino)
                    .orElseThrow(() -> new IllegalArgumentException("Conta de destino não encontrada"));

            System.out.print("Valor da transferência: ");
            BigDecimal valor = scanner.nextBigDecimal();
            scanner.nextLine(); // Limpar o buffer

            origem.transferirPix(destino, valor);
            contaRepository.atualizar(origem);
            contaRepository.atualizar(destino);
            System.out.println("Transferência PIX realizada com sucesso!");
        } catch (IllegalArgumentException e) {
            System.out.println("Erro ao realizar transferência: " + e.getMessage());
            scanner.nextLine(); // Limpar o buffer
        }
    }

    private void consultarSaldo() {
        System.out.println("\n=== CONSULTA DE SALDO ===");
        System.out.print("Número da conta: ");
        String numero = scanner.nextLine();

        try {
            Conta conta = contaRepository.buscarPorNumero(numero)
                    .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada"));

            System.out.printf("Saldo atual: R$ %.2f%n", conta.getSaldo());
        } catch (IllegalArgumentException e) {
            System.out.println("Erro ao consultar saldo: " + e.getMessage());
        }
    }

    private void consultarExtrato() {
        limparTela();
        System.out.println("╔════════════════════════════╗");
        System.out.println("║         EXTRATO           ║");
        System.out.println("╚════════════════════════════╝");
        System.out.print("\nNúmero da conta: ");
        String numero = scanner.nextLine();

        try {
            Conta conta = contaRepository.buscarPorNumero(numero)
                    .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada"));

            List<Transacao> transacoes = conta.getHistorico();
            if (transacoes.isEmpty()) {
                System.out.println("\nNão há transações registradas");
                pausar();
                return;
            }

            System.out.println("\nTitular: " + conta.getTitular().getNome());
            System.out.println("CPF: " + conta.getTitular().getCpf());
            System.out.println("Tipo de Conta: " + conta.getClass().getSimpleName());
            System.out.println("\nSaldo Atual: R$ " + conta.getSaldo());
            
            System.out.println("\n══════════════ HISTÓRICO DE TRANSAÇÕES ══════════════");
            System.out.printf("%-19s | %-15s | %-12s | %s%n", 
                            "Data/Hora", "Tipo", "Valor (R$)", "Detalhes");
            System.out.println("═══════════════════════════════════════════════════════");

            for (Transacao t : transacoes) {
                String detalhes = "";
                if (t.getContaDestino() != null) {
                    detalhes = "Conta: " + t.getContaDestino();
                }

                System.out.printf("%tF %<tR | %-15s | %12.2f | %s%n",
                        t.getData(),
                        t.getTipo(),
                        t.getValor(),
                        detalhes);
            }
            System.out.println("═══════════════════════════════════════════════════════");

            // Adiciona resumo das transações
            BigDecimal totalCreditos = transacoes.stream()
                .filter(t -> t.getTipo() == TipoTransacao.DEPOSITO || 
                           t.getTipo() == TipoTransacao.PIX_RECEBIDO ||
                           t.getTipo() == TipoTransacao.RENDIMENTO)
                .map(Transacao::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal totalDebitos = transacoes.stream()
                .filter(t -> t.getTipo() == TipoTransacao.SAQUE || 
                           t.getTipo() == TipoTransacao.PIX_ENVIADO)
                .map(Transacao::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            System.out.println("\nRESUMO:");
            System.out.printf("Total de Créditos:  R$ %,10.2f%n", totalCreditos);
            System.out.printf("Total de Débitos:   R$ %,10.2f%n", totalDebitos);
            
            pausar();
        } catch (IllegalArgumentException e) {
            System.out.println("\nErro ao consultar extrato: " + e.getMessage());
            pausar();
        }
    }

    private void realizarInvestimento() {
        System.out.println("\n=== INVESTIMENTO ===");
        System.out.print("Número da conta: ");
        String numero = scanner.nextLine();

        try {
            Conta conta = contaRepository.buscarPorNumero(numero)
                    .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada"));

            if (!(conta instanceof ContaInvestimento)) {
                throw new IllegalArgumentException("Esta conta não é uma conta de investimento");
            }

            ContaInvestimento contaInv = (ContaInvestimento) conta;

            System.out.println("\n1. Realizar Investimento");
            System.out.println("2. Resgatar Investimento");
            System.out.print("Escolha uma opção: ");
            int opcao = scanner.nextInt();

            System.out.print("Valor: ");
            BigDecimal valor = scanner.nextBigDecimal();
            scanner.nextLine(); // Limpar o buffer

            switch (opcao) {
                case 1 -> {
                    contaInv.investir(valor);
                    System.out.println("Investimento realizado com sucesso!");
                }
                case 2 -> {
                    contaInv.resgatarInvestimento(valor);
                    System.out.println("Resgate realizado com sucesso!");
                }
                default -> throw new IllegalArgumentException("Opção inválida");
            }

            contaRepository.atualizar(contaInv);
        } catch (IllegalArgumentException e) {
            System.out.println("Erro na operação de investimento: " + e.getMessage());
            scanner.nextLine(); // Limpar o buffer
        }
    }
}