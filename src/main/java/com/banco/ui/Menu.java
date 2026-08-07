package com.banco.ui;

import com.banco.model.*;
import com.banco.repository.InMemoryClienteRepository;
import com.banco.repository.InMemoryContaRepository;
import com.banco.service.ClienteService;
import com.banco.service.ContaService;
import com.banco.service.ExtratoService;
import com.banco.service.InvestimentoService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class Menu {
    private final Scanner scanner;
    private final ClienteService clienteService;
    private final ContaService contaService;
    private final InvestimentoService investimentoService;
    private final ExtratoService extratoService;

    // ANSI Colors
    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String CYAN = "\u001B[36m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED = "\u001B[31m";
    private static final String BLUE = "\u001B[34m";

    public Menu() {
        var clienteRepo = new InMemoryClienteRepository();
        var contaRepo = new InMemoryContaRepository();

        this.scanner = new Scanner(System.in);
        this.clienteService = new ClienteService(clienteRepo);
        this.contaService = new ContaService(contaRepo, clienteRepo);
        this.investimentoService = new InvestimentoService(contaRepo);
        this.extratoService = new ExtratoService();
    }

    public void iniciar() {
        carregarDadosDemonstracao();

        while (true) {
            exibirHeader();
            exibirMenuPrincipal();
            int opcao = lerOpcaoInt();

            try {
                switch (opcao) {
                    case 1 -> gerenciarClientes();
                    case 2 -> gerenciarContas();
                    case 3 -> realizarDeposito();
                    case 4 -> realizarSaque();
                    case 5 -> realizarPix();
                    case 6 -> gerenciarInvestimentos();
                    case 7 -> consultarExtrato();
                    case 8 -> simularRendimentoMensal();
                    case 0 -> {
                        System.out.println(GREEN + "\n✔ Obrigado por utilizar o Sistema Financeiro Java OOP! Até logo." + RESET);
                        return;
                    }
                    default -> {
                        exibirErro("Opção inválida! Selecione um número do menu.");
                        pausar();
                    }
                }
            } catch (Exception e) {
                exibirErro("Erro na operação: " + e.getMessage());
                pausar();
            }
        }
    }

    private void exibirHeader() {
        System.out.println(CYAN + BOLD + """
        ╔══════════════════════════════════════════════════════════════════╗
        ║           SISTEMA BANCÁRIO & FINANCEIRO ENTERPRISE OOP           ║
        ║                  Desenvolvido em Java 24 / Maven                 ║
        ╚══════════════════════════════════════════════════════════════════╝
        """ + RESET);
    }

    private void exibirMenuPrincipal() {
        System.out.println(BOLD + "MENU PRINCIPAL:" + RESET);
        System.out.println(CYAN + " 1." + RESET + " Gestão de Clientes (Cadastrar / Listar)");
        System.out.println(CYAN + " 2." + RESET + " Gestão de Contas (Criar CC/CP/CI / Cadastrar Chave PIX)");
        System.out.println(CYAN + " 3." + RESET + " Realizar Depósito");
        System.out.println(CYAN + " 4." + RESET + " Realizar Saque");
        System.out.println(CYAN + " 5." + RESET + " Transferência PIX (por N° Conta ou Chave PIX)");
        System.out.println(CYAN + " 6." + RESET + " Módulo de Investimentos (Aplicar / Resgatar / Carteira)");
        System.out.println(CYAN + " 7." + RESET + " Consultar Extrato Detalhado & Resumo");
        System.out.println(CYAN + " 8." + RESET + " Simular Rendimentos Mensais Globais");
        System.out.println(RED  + " 0." + RESET + " Sair do Sistema");
        System.out.print(YELLOW + "\nDigite a opção desejada: " + RESET);
    }

    private void gerenciarClientes() {
        System.out.println(BOLD + "\n--- GESTÃO DE CLIENTES ---" + RESET);
        System.out.println("1. Cadastrar Novo Cliente");
        System.out.println("2. Listar Todos os Clientes");
        System.out.println("3. Buscar Cliente por CPF");
        System.out.print("Escolha uma opção: ");
        int op = lerOpcaoInt();

        switch (op) {
            case 1 -> {
                System.out.print("CPF (ex: 111.444.777-05): ");
                String cpf = scanner.nextLine();
                System.out.print("Nome Completo: ");
                String nome = scanner.nextLine();
                System.out.print("E-mail: ");
                String email = scanner.nextLine();
                System.out.print("Telefone: ");
                String tel = scanner.nextLine();

                Cliente c = clienteService.cadastrarCliente(cpf, nome, email, tel);
                exibirSucesso("Cliente " + c.getNome() + " registrado com sucesso com CPF " + c.getCpf());
            }
            case 2 -> {
                List<Cliente> clientes = clienteService.listarTodos();
                if (clientes.isEmpty()) {
                    System.out.println("Nenhum cliente cadastrado.");
                } else {
                    System.out.println("\nLISTA DE CLIENTES:");
                    clientes.forEach(c -> System.out.println(" • " + c));
                }
            }
            case 3 -> {
                System.out.print("Digite o CPF do cliente: ");
                String cpf = scanner.nextLine();
                Cliente c = clienteService.buscarPorCpf(cpf);
                System.out.println("\nCliente Encontrado:\n " + c);
            }
            default -> System.out.println("Opção inválida.");
        }
        pausar();
    }

    private void gerenciarContas() {
        System.out.println(BOLD + "\n--- GESTÃO DE CONTAS & PIX ---" + RESET);
        System.out.println("1. Criar Conta Corrente");
        System.out.println("2. Criar Conta Poupança");
        System.out.println("3. Criar Conta Investimento");
        System.out.println("4. Cadastrar Chave PIX em Conta");
        System.out.println("5. Listar Contas por Cliente (CPF)");
        System.out.println("6. Listar Todas as Contas do Banco");
        System.out.print("Escolha uma opção: ");
        int op = lerOpcaoInt();

        switch (op) {
            case 1 -> {
                System.out.print("CPF do Titular: ");
                String cpf = scanner.nextLine();
                System.out.print("Número da Conta (ex: 1001-9): ");
                String num = scanner.nextLine();
                System.out.print("Limite do Cheque Especial (R$): ");
                BigDecimal limite = lerBigDecimal();
                ContaCorrente cc = contaService.criarContaCorrente(cpf, num, limite);
                exibirSucesso("Conta Corrente N° " + cc.getNumero() + " criada com sucesso!");
            }
            case 2 -> {
                System.out.print("CPF do Titular: ");
                String cpf = scanner.nextLine();
                System.out.print("Número da Conta (ex: 2001-9): ");
                String num = scanner.nextLine();
                ContaPoupanca cp = contaService.criarContaPoupanca(cpf, num);
                exibirSucesso("Conta Poupança N° " + cp.getNumero() + " criada com sucesso!");
            }
            case 3 -> {
                System.out.print("CPF do Titular: ");
                String cpf = scanner.nextLine();
                System.out.print("Número da Conta (ex: 3001-9): ");
                String num = scanner.nextLine();
                ContaInvestimento ci = contaService.criarContaInvestimento(cpf, num);
                exibirSucesso("Conta Investimento N° " + ci.getNumero() + " criada com sucesso!");
            }
            case 4 -> {
                System.out.print("Número da Conta: ");
                String num = scanner.nextLine();
                System.out.print("Chave PIX (CPF, E-mail, Telefone ou Aleatória): ");
                String chave = scanner.nextLine();
                contaService.cadastrarChavePix(num, chave);
                exibirSucesso("Chave PIX '" + chave + "' vinculada à conta " + num + " com sucesso!");
            }
            case 5 -> {
                System.out.print("CPF do Titular: ");
                String cpf = scanner.nextLine();
                List<Conta> contas = contaService.listarContasPorCliente(cpf);
                if (contas.isEmpty()) {
                    System.out.println("Nenhuma conta encontrada para o CPF informado.");
                } else {
                    System.out.println("\nCONTAS DO CLIENTE:");
                    contas.forEach(c -> System.out.println(" • " + c));
                }
            }
            case 6 -> {
                List<Conta> todas = contaService.listarTodasContas();
                System.out.println("\nTODAS AS CONTAS CADASTRADAS:");
                todas.forEach(c -> System.out.println(" • " + c));
            }
            default -> System.out.println("Opção inválida.");
        }
        pausar();
    }

    private void realizarDeposito() {
        System.out.println(BOLD + "\n--- DEPÓSITO BANCÁRIO ---" + RESET);
        System.out.print("Número da Conta: ");
        String num = scanner.nextLine();
        System.out.print("Valor a depositar (R$): ");
        BigDecimal valor = lerBigDecimal();

        contaService.depositar(num, valor);
        exibirSucesso("Depósito de R$ " + valor + " realizado com sucesso na conta " + num);
        pausar();
    }

    private void realizarSaque() {
        System.out.println(BOLD + "\n--- SAQUE BANCÁRIO ---" + RESET);
        System.out.print("Número da Conta: ");
        String num = scanner.nextLine();
        System.out.print("Valor a sacar (R$): ");
        BigDecimal valor = lerBigDecimal();

        contaService.sacar(num, valor);
        exibirSucesso("Saque de R$ " + valor + " realizado com sucesso da conta " + num);
        pausar();
    }

    private void realizarPix() {
        System.out.println(BOLD + "\n--- TRANSFERÊNCIA PIX ---" + RESET);
        System.out.print("Origem (N° Conta ou Chave PIX): ");
        String origem = scanner.nextLine();
        System.out.print("Destino (N° Conta ou Chave PIX): ");
        String destino = scanner.nextLine();
        System.out.print("Valor da Transferência (R$): ");
        BigDecimal valor = lerBigDecimal();

        contaService.transferirPix(origem, destino, valor);
        exibirSucesso("Transferência PIX de R$ " + valor + " concluída com sucesso!");
        pausar();
    }

    private void gerenciarInvestimentos() {
        System.out.println(BOLD + "\n--- MÓDULO DE INVESTIMENTOS ---" + RESET);
        System.out.println("1. Aplicar em um Ativo Financeiro");
        System.out.println("2. Resgatar Investimento");
        System.out.println("3. Ver Carteira de Investimentos");
        System.out.print("Escolha uma opção: ");
        int op = lerOpcaoInt();

        switch (op) {
            case 1 -> {
                System.out.print("Número da Conta de Investimento: ");
                String num = scanner.nextLine();

                System.out.println("\nOPÇÕES DE INVESTIMENTO:");
                TipoInvestimento[] tipos = TipoInvestimento.values();
                for (int i = 0; i < tipos.length; i++) {
                    TipoInvestimento t = tipos[i];
                    System.out.printf(" %d. %-30s | Taxa Anual: %5.2f%% | Risco: %s%n",
                            (i + 1), t.getNomeExibicao(), t.getTaxaRendimentoAnual().doubleValue() * 100, t.getNivelRisco());
                }
                System.out.print("Escolha o número do ativo: ");
                int idx = lerOpcaoInt() - 1;
                if (idx < 0 || idx >= tipos.length) {
                    exibirErro("Opção de investimento inválida.");
                    pausar();
                    return;
                }

                System.out.print("Valor a aplicar (R$): ");
                BigDecimal valor = lerBigDecimal();

                Investimento inv = investimentoService.aplicar(num, tipos[idx], valor);
                exibirSucesso("Aplicação realizada! ID do ativo: " + inv.getId());
            }
            case 2 -> {
                System.out.print("Número da Conta de Investimento: ");
                String num = scanner.nextLine();
                System.out.print("ID do Ativo/Investimento: ");
                String idInv = scanner.nextLine();
                System.out.print("Valor a resgatar (R$): ");
                BigDecimal valor = lerBigDecimal();

                BigDecimal resgatado = investimentoService.resgatar(num, idInv, valor);
                exibirSucesso("Resgate de R$ " + resgatado + " efetuado e creditado no saldo da conta.");
            }
            case 3 -> {
                System.out.print("Número da Conta de Investimento: ");
                String num = scanner.nextLine();
                List<Investimento> carteira = investimentoService.listarCarteira(num);
                if (carteira.isEmpty()) {
                    System.out.println("Nenhum investimento ativo nesta conta.");
                } else {
                    System.out.println("\nCARTEIRA DE ATIVOS DA CONTA " + num + ":");
                    carteira.forEach(inv -> System.out.println(" • " + inv));
                }
            }
            default -> System.out.println("Opção inválida.");
        }
        pausar();
    }

    private void consultarExtrato() {
        System.out.println(BOLD + "\n--- CONSULTA DE EXTRATO ---" + RESET);
        System.out.print("Digite o Número da Conta: ");
        String num = scanner.nextLine();

        Conta conta = contaService.buscarContaOuFalhar(num);
        String extrato = extratoService.gerarExtratoFormatado(conta);
        System.out.println("\n" + extrato);
        pausar();
    }

    private void simularRendimentoMensal() {
        System.out.println(BOLD + "\n--- SIMULAÇÃO DE RENDIMENTOS MENSAIS GLOBAIS ---" + RESET);
        System.out.println("Esta operação processará o rendimento mensal de todas as Contas Poupança e de Investimento do banco.");
        System.out.print("Deseja executar a simulação? (S/N): ");
        String resp = scanner.nextLine();

        if (resp.equalsIgnoreCase("S")) {
            BigDecimal totalRendimentos = contaService.aplicarRendimentosGlobais();
            exibirSucesso(String.format("Simulação concluída! Total de rendimentos creditados aos clientes: R$ %,.2f", totalRendimentos));
        } else {
            System.out.println("Operação cancelada.");
        }
        pausar();
    }

    private void carregarDadosDemonstracao() {
        try {
            // Seed 2 demo clients with valid Brazilian CPFs
            String cpf1 = "52998224725";
            String cpf2 = "12345678909";

            clienteService.cadastrarCliente(cpf1, "Felipe da Silva Spinola", "felipe@banco.com", "(11) 98888-7777");
            clienteService.cadastrarCliente(cpf2, "Maria Eduarda Santos", "maria@banco.com", "(11) 97777-6666");

            // Seed accounts for Client 1
            ContaCorrente cc1 = contaService.criarContaCorrente(cpf1, "1001-9", new BigDecimal("1000.00"));
            contaService.depositar(cc1.getNumero(), new BigDecimal("5000.00"));
            contaService.cadastrarChavePix(cc1.getNumero(), "felipe@banco.com");

            ContaInvestimento ci1 = contaService.criarContaInvestimento(cpf1, "3001-9");
            contaService.depositar(ci1.getNumero(), new BigDecimal("10000.00"));
            investimentoService.aplicar(ci1.getNumero(), TipoInvestimento.CDB_FACIL, new BigDecimal("3000.00"));
            investimentoService.aplicar(ci1.getNumero(), TipoInvestimento.TESOURO_SELIC, new BigDecimal("4000.00"));

            // Seed account for Client 2
            ContaPoupanca cp2 = contaService.criarContaPoupanca(cpf2, "2001-9");
            contaService.depositar(cp2.getNumero(), new BigDecimal("2500.00"));
            contaService.cadastrarChavePix(cp2.getNumero(), "12345678909");

        } catch (Exception e) {
            // Demo data already loaded or ignore
        }
    }

    private int lerOpcaoInt() {
        try {
            String input = scanner.nextLine().trim();
            return Integer.parseInt(input);
        } catch (Exception e) {
            return -1;
        }
    }

    private BigDecimal lerBigDecimal() {
        while (true) {
            try {
                String input = scanner.nextLine().trim().replace(",", ".");
                BigDecimal val = new BigDecimal(input);
                if (val.compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.print(RED + "O valor deve ser positivo. Digite novamente: " + RESET);
                    continue;
                }
                return val;
            } catch (Exception e) {
                System.out.print(RED + "Valor numérico inválido. Digite novamente (ex: 150.50): " + RESET);
            }
        }
    }

    private void pausar() {
        System.out.println(YELLOW + "\nPressione ENTER para continuar..." + RESET);
        scanner.nextLine();
    }

    private void exibirSucesso(String msg) {
        System.out.println(GREEN + "\n[SUCESSO] " + msg + RESET);
    }

    private void exibirErro(String msg) {
        System.out.println(RED + "\n[ERRO] " + msg + RESET);
    }
}