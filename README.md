# Sistema Bancário - Demonstração de POO

Este projeto implementa um sistema bancário básico para demonstrar conceitos fundamentais de Programação Orientada a Objetos (POO) em Java.

## Funcionalidades

- Cadastro de clientes
- Criação de diferentes tipos de contas (Corrente, Poupança e Investimento)
- Operações bancárias:
  - Depósito
  - Saque
  - Transferência via PIX
  - Consulta de saldo
  - Extrato de transações
  - Investimentos

## Conceitos de POO Demonstrados

1. **Herança**
   - Classe abstrata `Conta` como base
   - Classes concretas `ContaCorrente`, `ContaPoupanca` e `ContaInvestimento`

2. **Encapsulamento**
   - Uso de modificadores de acesso
   - Getters e Setters via Lombok
   - Proteção de dados internos das classes

3. **Polimorfismo**
   - Sobrescrita de métodos (ex: `sacar()` em `ContaCorrente`)
   - Tratamento polimórfico de diferentes tipos de conta

4. **Abstração**
   - Modelagem de entidades do mundo real
   - Interface simplificada para operações complexas

5. **Composição**
   - Relacionamento entre `Conta` e `Cliente`
   - Lista de `Transacao` em `Conta`

## Estrutura do Projeto

```
src/main/java/com/banco/
├── model/
│   ├── Cliente.java
│   ├── Conta.java
│   ├── ContaCorrente.java
│   ├── ContaPoupanca.java
│   ├── ContaInvestimento.java
│   ├── Transacao.java
│   ├── TipoTransacao.java
│   └── TipoInvestimento.java
├── repository/
│   ├── ClienteRepository.java
│   └── ContaRepository.java
├── ui/
│   └── Menu.java
└── Main.java
```

## Tecnologias Utilizadas

- Java 17* (Modificado)
- Java 24
- Maven
- Lombok* (Removido)
- JUnit 5 (para testes)

## Pré-requisitos

- Java 24 ou superior
- Maven 3.6 ou superior

## Como Executar

1. Clone o repositório
2. Na pasta do projeto, execute:
   ```bash
   mvn clean install
   mvn exec:java -Dexec.mainClass="com.banco.Main"
   ```

## Boas Práticas Implementadas

- Uso de Lombok para redução de boilerplate* (Removido)
- Enums para tipos constantes
- Records para objetos imutáveis (quando aplicável)
- Tratamento de exceções
- Código organizado em pacotes
- Comentários e documentação