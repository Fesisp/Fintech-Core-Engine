# Financial Transactions System with OOP 💸

[![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Maven](https://img.shields.io/badge/Maven-Build-C71A36?logo=apache-maven&logoColor=white)](https://maven.apache.org/)
[![Status](https://img.shields.io/badge/Status-Completed-success)]()
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

> A robust financial management system built to demonstrate advanced **Object-Oriented Programming (OOP)** concepts, including Inheritance, Polymorphism, and Encapsulation, structured with the **Repository Pattern**.

## 📋 Project Overview

This project simulates a real-world banking backend. Unlike simple linear scripts, it uses a modular architecture where distinct "Account Types" (Current, Savings, Investment) inherit behaviors from a base class but implement specific rules (Polymorphism). It creates a scalable foundation for handling clients, transactions, and persistence layers in memory.

## ✨ Key Features

* **🏦 Polymorphic Account Types:**
    * `ContaCorrente`: Standard transactional account.
    * `ContaPoupanca`: Savings account with yield logic.
    * `ContaInvestimento`: Specialized account for asset tracking.
* **🔄 Transaction Management:** Complete history tracking (Deposit, Withdrawal, Transfers) using the `Transacao` model.
* **📦 Repository Pattern:** Decoupled data access logic (`ContaRepository`, `ClienteRepository`) simulating a database layer.
* **🛡️ Encapsulation:** Strict access control to protect sensitive data like balances and passwords.

## 🛠️ Tech Stack

* **Language:** Java (JDK 17+)
* **Build Tool:** Apache Maven
* **Architecture:** MVC (Model-View-Controller) inspired layers.

## 📂 Project Structure

The codebase follows the standard Maven directory layout:

```text
src/main/java/com/banco/
├── Main.java              # Entry point
├── model/                 # Domain Entities (Cliente, Conta, Transacao)
├── repository/            # Data Access Layer (Lists/Collections)
└── ui/                    # User Interface (Console Menus)
```
🚀 How to Run (Como Executar)
You can run this project using Maven or direct Java compilation.

Option 1: Using Maven (Recommended)
Bash
# Compile and package
mvn clean package

# Run the jar (check the target folder name)
java -jar target/java-financial-system-oop-1.0-SNAPSHOT.jar
Option 2: Using Java Compiler
Bash
# Navigate to source
cd src/main/java

# Compile
javac com/banco/Main.java

# Run
java com.banco.Main
👨‍💻 Author
Felipe da SIlva Spinola

This project focuses on clean architecture and Java type safety.


---

### Passo 3: O Arquivo `.gitignore` (Essencial para Java)

Como vi que você tem uma pasta `target/` no repositório (que são arquivos compilados e "lixo" temporário que não deveriam estar lá), você precisa criar um arquivo `.gitignore` para limpar isso.

1.  Crie um arquivo chamado `.gitignore` na raiz.
2.  Cole este conteúdo:

```text
# Maven compiled files
target/
*.jar
*.war
*.ear

# IDE settings
.idea/
.vscode/
*.iml
*.classpath
*.project
*.settings/

# OS files
.DS_Store
Thumbs.db
