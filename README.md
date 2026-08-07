# Enterprise Financial Transactions System (OOP Architecture) 💸

[![Java](https://img.shields.io/badge/Java-24%2B-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Maven](https://img.shields.io/badge/Maven-3.9%2B-C71A36?logo=apache-maven&logoColor=white)](https://maven.apache.org/)
[![JUnit](https://img.shields.io/badge/JUnit-5-25A162?logo=junit5&logoColor=white)](https://junit.org/junit5/)
[![Build](https://img.shields.io/badge/Build-Passing-brightgreen)]()
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

> A production-grade financial management system architected in Java, showcasing advanced **Object-Oriented Programming (OOP)**, **Thread Safety**, **Domain-Driven Design (DDD)**, and decoupled **Repository & Service Patterns**.

---

## 📐 System Architecture & Design Patterns

The system enforces a clean 4-tier layer architecture to maintain zero coupling between the user interface and domain logic:

```mermaid
graph TD
    UI[Console UX Layer - Menu.java] --> Services[Service Layer]
    subgraph Services [Service Layer]
        CS[ClienteService]
        CoS[ContaService]
        IS[InvestimentoService]
        ES[ExtratoService]
    end
    Services --> Repositories[Repository Layer]
    subgraph Repositories [Repository Interfaces & In-Memory Impl]
        CR[ClienteRepository / InMemoryClienteRepository]
        CoR[ContaRepository / InMemoryContaRepository]
    end
    Services --> Domain[Domain Layer & Models]
    subgraph Domain [Domain Core]
        Client[Cliente VO & CPF Checksum]
        Accounts[Conta Abstract -> CC, CP, CI]
        Assets[Investimento & Asset Growth Engine]
        Tx[Transacao Audit Log]
    end
```

### Key Software Engineering Highlights

* **🛡️ Domain Integrity & Brazilian Standard Validation:**
  * Official Modulo-11 checksum validation algorithm for CPFs (`CpfValidator`).
  * Immutable transaction receipts stamped with standard UUID identifiers and timestamps.
* **⚡ Concurrency & Deadlock Prevention:**
  * Thread-safe memory storage powered by `ConcurrentHashMap`.
  * PIX transfers employ **Canonical Lock Acquisition** (sorting account numbers prior to locking) to eliminate deadlocks under high multi-threaded volume.
* **🏦 Advanced OOP Concepts & Interfaces:**
  * **Polymorphism & Strategy Pattern:** `Rendivel` and `Tributavel` interfaces drive account behavior (yield processing and maintenance tax calculation).
  * **Portfolio Management (`ContaInvestimento`):** Real position tracking for financial assets (CDB, Tesouro Selic, FIIs, Equities) with yield simulation and partial/total redemption support.
* **🧪 100% Test Coverage:**
  * Unit & Integration test suite using **JUnit 5** and **AssertJ**.

---

## ✨ Core Features

1. **Client Management:** Registration with real CPF validation, email format checking, and lookup APIs.
2. **Account Types:**
   * `ContaCorrente`: Overdraft protection (`Cheque Especial`) and maintenance fee handling (`Tributavel`).
   * `ContaPoupanca`: Yield application (`Rendivel`) with 0.5% monthly compound calculations.
   * `ContaInvestimento`: Asset application, growth tracking, and position redemptions.
3. **PIX Transfer Engine:** Send funds via Account Number or registered PIX Keys (CPF, Email, Phone).
4. **Statement & Audit:** Detailed financial breakdown highlighting total credits, debits, yields, and transaction history.
5. **Yield Simulator:** Global monthly yield processing for savings and investment portfolios across the institution.

---

## 🛠️ Project Structure

```text
src/
├── main/java/com/banco/
│   ├── Main.java                    # Entry Point
│   ├── exception/                   # Domain Specific Exceptions
│   │   ├── FinancialSystemException.java
│   │   ├── SaldoInsuficienteException.java
│   │   ├── CpfInvalidoException.java
│   │   └── ...
│   ├── model/                       # Domain Entities & Value Objects
│   │   ├── Cliente.java
│   │   ├── Conta.java               # Abstract Base Class
│   │   ├── ContaCorrente.java
│   │   ├── ContaPoupanca.java
│   │   ├── ContaInvestimento.java
│   │   ├── Investimento.java
│   │   ├── Transacao.java
│   │   ├── Rendivel.java            # Interface
│   │   └── Tributavel.java          # Interface
│   ├── repository/                  # Data Access Abstraction Layer
│   │   ├── ClienteRepository.java   # Interface
│   │   ├── ContaRepository.java     # Interface
│   │   ├── InMemoryClienteRepository.java
│   │   └── InMemoryContaRepository.java
│   ├── service/                     # Business Logic Layer
│   │   ├── ClienteService.java
│   │   ├── ContaService.java
│   │   ├── InvestimentoService.java
│   │   └── ExtratoService.java
│   ├── ui/                          # Presentation Layer
│   │   └── Menu.java                # Interactive CLI UI with ANSI Colors
│   └── util/                        # Validation Utilities
│       ├── CpfValidator.java        # Checksum Algorithm
│       └── ValidationUtils.java
└── test/java/com/banco/             # Comprehensive JUnit 5 Test Suite
    ├── model/
    ├── service/
    └── util/
```

---

## 🚀 How to Run (Como Executar)

### 1. Requirements
* Java JDK 17+ (Tested on OpenJDK / Oracle JDK 24)
* Apache Maven 3.8+

### 2. Running Automated Tests
```bash
mvn clean test
```

### 3. Running the Interactive System
```bash
mvn clean compile exec:java
```
*Or build the executable JAR:*
```bash
mvn clean package
java -jar target/sistema-bancario-1.0-SNAPSHOT.jar
```

---

## 👨‍💻 Author

**Felipe da Silva Spinola**  
Software Engineer | Java & Backend Developer

*Developed with professional software engineering principles, clean code practices, and robust OOP architecture.*
