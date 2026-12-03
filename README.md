<div align="center">

# 💰 Sistema de Finanças Pessoais

**Controle suas contas, receitas, despesas e transferências com regras de negócio sólidas e orientação a objetos.**

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Gson](https://img.shields.io/badge/Persistência-JSON%20(Gson)-4285F4?style=for-the-badge)
![Swing](https://img.shields.io/badge/Interface-Swing-5382A1?style=for-the-badge)
![Status](https://img.shields.io/badge/Status-Em%20Desenvolvimento-yellow?style=for-the-badge)

*Projeto da disciplina de **Programação Orientada a Objetos (P2)** — UFRPE/UABJ*

[Funcionalidades](#-funcionalidades) •
[Regras de negócio](#-regras-de-negócio) •
[Arquitetura](#-arquitetura) •
[Como executar](#️-como-executar) •
[Roadmap](#️-roadmap) •
[Equipe](#-equipe)

</div>

---

## 📋 Sobre o projeto

Sistema de controle financeiro pessoal desenvolvido em **Java**, aplicando os quatro pilares da Orientação a Objetos:

| Pilar | Onde aparece no projeto |
|---|---|
| **Abstração** | `Transacao` é uma classe abstrata com o comportamento comum das movimentações |
| **Herança** | `Receita`, `Despesa` e `Transferencia` estendem `Transacao` |
| **Polimorfismo** | Cada tipo de transação implementa o seu próprio `cancelar()` |
| **Encapsulamento** | Saldo e extrato só são alterados por meio das operações da `Conta` |

O projeto evolui por etapas: a base roda em **modo texto (console)** e a versão final conta com **interface gráfica em Swing**.

---

## ✨ Funcionalidades

- 🏦 Criação, gerenciamento e remoção de **múltiplas contas**
- 📥 Registro de **receitas**, 📤 **despesas** e 🔁 **transferências** entre contas
- ✏️ **Edição e cancelamento** de transações, com validação de saldo
- 🧾 **Extrato** por conta, com busca de transação por **ID**
- 🔎 Filtros por **mês**, **período** e **categoria**
- 📊 **Relatórios** por período e por categoria
- 💾 **Persistência e exportação** em **JSON**
- ✅ Validação das entradas do usuário

---

## 📏 Regras de negócio

> [!IMPORTANT]
> O saldo de uma conta **nunca pode ficar negativo**.

| Operação | Regra |
|---|---|
| Cancelar/editar **receita** | Bloqueado se o saldo ficar negativo |
| Cancelar/editar **transferência recebida** | Bloqueado se o saldo ficar negativo |
| Remover **despesa** | Permitido a qualquer momento |
| Remover **conta** | Cancela as transferências relacionadas |
| `cancelar()` | Cada tipo valida antes de alterar saldo e extrato |

---

## 🏗️ Arquitetura

### Diagrama de classes (visão geral)

```mermaid
classDiagram
    direction LR
    class Inicializador
    class Leitor
    class GerenciarContas
    class GerenciarArquivos
    class Movimentacao
    class Relatorio
    class Conta
    class Extrato
    class Categoria
    class Transacao {
        <<abstract>>
        +cancelar()
    }
    class Receita
    class Despesa
    class Transferencia

    Inicializador --> GerenciarContas
    Inicializador --> Movimentacao
    GerenciarContas "1" o-- "*" Conta
    GerenciarContas ..> GerenciarArquivos
    Conta "1" *-- "1" Extrato
    Extrato "1" o-- "*" Transacao
    Transacao --> Categoria
    Transacao <|-- Receita
    Transacao <|-- Despesa
    Transacao <|-- Transferencia
    Movimentacao ..> Conta
    Relatorio ..> Extrato
    Movimentacao ..> Leitor
```

- 🔗 **[Diagrama completo no Lucidchart](https://lucid.app/lucidchart/b85fd054-d149-44fb-85ce-db948ad39e3b/edit?page=HWEp-vi-RSFO&invitationId=inv_20ebadb3-428f-4281-8c48-c64228fbf2e5)**
- 📄 **[Diagrama de classes (PDF)](./docs/UML.pdf)**

### Principais classes

| Classe | Responsabilidade |
|---|---|
| `Inicializador` | Ponto de entrada; cria as contas e inicia o sistema |
| `Leitor` | Leitura e validação das entradas do console (ex.: `lerId`) |
| `GerenciarContas` | Gerencia a lista de contas (`List<Conta>`) e o cadastro de novas contas |
| `Conta` | Representa uma conta (`nome`, `saldo`, `extrato`) e suas operações |
| `Extrato` | Armazena as transações, filtra por mês, período ou categoria e busca por ID |
| `Transacao` *(abstrata)* | Base das movimentações, com dados e comportamento comuns |
| `Receita`, `Despesa`, `Transferencia` | Especializações de `Transacao`, cada uma com seu `cancelar()` |
| `Categoria` | Classifica as transações |
| `Movimentacao` | Conduz registro, edição e cancelamento de transações de uma conta |
| `Relatorio` | Gera extratos e saldos consolidados por período e por categoria |
| `GerenciarArquivos` | Persistência e exportação em JSON (`carregarContas`, `salvarContaNova`, `salvarContaDados`, `exportarDados`) |

---

## 📁 Estrutura do repositório

```
financas-pessoais/
├── src/               # Código-fonte Java (domínio, regras de negócio e interface)
├── docs/              # Documentação e diagrama UML
├── Arquivo.json       # Dados das contas e transações
├── Categorias.json    # Categorias cadastradas
├── pom.xml            # Configuração Maven
└── README.md
```

---

## ▶️ Como executar

**Pré-requisitos**

- ☕ JDK **21**
- 📦 Maven

**Passos**

```bash
# 1. Clone o repositório
git clone https://github.com/grupo-11-p2/financas-pessoais.git
cd financas-pessoais

# 2. Compile o projeto
mvn clean compile
```

3. Abra a pasta no **VS Code** (ou na sua IDE), aguarde a importação do projeto Maven e execute a classe `Inicializador`.

> [!NOTE]
> Os dados são salvos nos arquivos `Arquivo.json` e `Categorias.json`, na raiz do projeto.

---

## 🛣️ Roadmap

- [x] Contas, receitas, despesas e transferências
- [x] Edição e cancelamento de transações
- [x] Extrato, busca por ID e filtros
- [x] Relatórios por período e categoria
- [x] Persistência em JSON
- [x] Remoção de conta pelo menu, com cancelamento de transferências
- [ ] Interface gráfica em Swing (Contas, Lançamento, Extrato, Relatório Mensal e Categorias)
- [ ] Integração das telas com a lógica do sistema

---

## 👥 Equipe

**Grupo 11 — Programação Orientada a Objetos (P2)**

| Integrante | GitHub |
|---|---|
| Caio Eduardo Rios Moreira | [@caiorios2604-source](https://github.com/caiorios2604-source) |
| _(nome do colega)_ | [@usuario](https://github.com/usuario) |

---

<div align="center">

Feito com ☕ e Java na **UFRPE/UABJ**

</div>
