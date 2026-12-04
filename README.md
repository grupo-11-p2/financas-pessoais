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

O projeto utiliza **interface gráfica em Swing** para todas as operações do sistema.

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
    class TelaPrincipal
    class GerenciarContas
    class GerenciarArquivos
    class PainelLancamento
    class PainelContas
    class PainelExtrato
    class PainelRelatorio
    class PainelCategorias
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

    TelaPrincipal --> GerenciarContas
    TelaPrincipal --> PainelLancamento
    TelaPrincipal --> PainelContas
    TelaPrincipal --> PainelExtrato
    TelaPrincipal --> PainelRelatorio
    TelaPrincipal --> PainelCategorias
    GerenciarContas "1" o-- "*" Conta
    GerenciarContas ..> GerenciarArquivos
    Conta "1" *-- "1" Extrato
    Extrato "1" o-- "*" Transacao
    Transacao --> Categoria
    Transacao <|-- Receita
    Transacao <|-- Despesa
    Transacao <|-- Transferencia
    Relatorio ..> Extrato
    PainelLancamento ..> Conta
    PainelLancamento ..> Transacao
```

- 🔗 **[Diagrama completo no Lucidchart](https://lucid.app/lucidchart/b85fd054-d149-44fb-85ce-db948ad39e3b/edit?page=HWEp-vi-RSFO&invitationId=inv_20ebadb3-428f-4281-8c48-c64228fbf2e5)**
- 📄 **[Diagrama de classes (PDF)](./docs/UML.pdf)**

### Principais classes

| Classe | Responsabilidade |
|---|---|
| `TelaPrincipal` | Ponto de entrada Swing e navegação entre os painéis |
| `GerenciarContas` | Gerencia a lista de contas (`List<Conta>`) e o cadastro de novas contas |
| `Conta` | Representa uma conta (`nome`, `saldo`, `extrato`) e suas operações |
| `Extrato` | Armazena as transações, filtra por mês, período ou categoria e busca por ID |
| `Transacao` *(abstrata)* | Base das movimentações, com dados e comportamento comuns |
| `Receita`, `Despesa`, `Transferencia` | Especializações de `Transacao`, cada uma com seu `cancelar()` |
| `Categoria` | Classifica as transações |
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

**Pré-requisitos:** JDK 21 e Maven instalados. As dependências, incluindo JavaFX, são baixadas pelo Maven a partir do `pom.xml`.

Para compilar o projeto:

```shell
mvn clean compile
```

No VS Code, abra a pasta do projeto e aguarde a importação do projeto Maven para resolver os imports do JavaFX.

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

<div align="center">

Feito com ☕ e Java na **UFRPE/UABJ**

</div>
