<div align="center">

# Sistema de Finanças Pessoais

**Controle de contas, receitas, despesas e transferências com regras de negócio e orientação a objetos.**

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Gson](https://img.shields.io/badge/Persistência-JSON%20(Gson)-4285F4?style=for-the-badge)
![Swing](https://img.shields.io/badge/Interface-Swing-5382A1?style=for-the-badge)

*Projeto da disciplina de Programação Orientada a Objetos (P2), UFRPE/UABJ*

[Sobre](#sobre-o-projeto) •
[Funcionalidades](#funcionalidades) •
[Regras de negócio](#regras-de-negócio) •
[Arquitetura](#arquitetura) •
[Como executar](#como-executar) •
[Limitações](#limitações-conhecidas) •
[Equipe](#equipe)

</div>

---

## Sobre o projeto

Sistema desktop para organizar, acompanhar e administrar as finanças pessoais, com contas, lançamentos, extratos, relatórios e categorias.

O código aplica os quatro pilares da orientação a objetos:

| Pilar | Onde aparece |
|---|---|
| **Abstração** | `Transacao` é uma classe abstrata com o comportamento comum das movimentações |
| **Herança** | `Receita`, `Despesa` e `Transferencia` estendem `Transacao` |
| **Polimorfismo** | Cada tipo de transação implementa o próprio `cancelar()` e `editar()` |
| **Encapsulamento** | Saldo e extrato só são alterados pelas operações de `Conta` e de `Transacao` |

## Funcionalidades

- 🏦 Cadastro e remoção de contas. Ao remover uma conta, as transferências relacionadas são canceladas.
- 📥 Registro de **receitas**, 📤 **despesas** e 🔁 **transferências** entre contas, com data, valor, descrição e categoria.
- ✏️ Edição de valor e descrição de transações, com validação de saldo.
- ❌ Cancelamento de transações, com validação antes de qualquer alteração.
- 🧾 Extrato por conta, com filtros por período (AAAA-MM-DD), categoria e conta.
- 📊 Relatório mensal por conta ou geral, com receitas, despesas e saldo do mês.
- 🏷️ Cadastro e remoção de categorias. Categorias em uso não podem ser removidas.
- 💾 Dados salvos em JSON ao sair da aplicação.

## Regras de negócio

> [!IMPORTANT]
> O saldo de uma conta **nunca pode ficar negativo**.

| Operação | Regra |
|---|---|
| Registrar **despesa** ou **transferência** | Exige saldo suficiente na conta de origem |
| Cancelar ou editar **receita** | Bloqueado se o saldo ficar negativo |
| Cancelar ou editar **transferência** | Bloqueado se o saldo da conta de destino ou de origem ficar negativo |
| Cancelar **despesa** | Permitido a qualquer momento, pois devolve o valor à conta |
| Remover **conta** | Cancela as transferências relacionadas, se o saldo permitir |
| Valores | Devem ser maiores que zero |
| Transferência | Conta de origem e de destino devem ser diferentes |
| Nome de conta | Não se repete, sem diferenciar maiúsculas de minúsculas |
| Categoria | Mínimo de 4 letras, sem números ou símbolos. É gravada em maiúsculas e não se repete |

## Arquitetura

O diagrama de classes final está em [docs/UML.pdf](./docs/UML.pdf) e é dividido em três partes: interface Swing, modelo com persistência e hierarquia de exceções.

```mermaid
classDiagram
    direction LR
    class TelaPrincipal
    class GerenciarContas
    class GerenciarArquivos
    class Conta
    class Extrato
    class Transacao {
        <<abstract>>
    }
    class Receita
    class Despesa
    class Transferencia
    class Categoria
    class Relatorio

    TelaPrincipal --> GerenciarContas
    GerenciarContas "1" o-- "*" Conta
    GerenciarContas ..> GerenciarArquivos
    Conta "1" *-- "1" Extrato
    Extrato "1" o-- "*" Transacao
    Transacao --> Categoria
    Transacao <|-- Receita
    Transacao <|-- Despesa
    Transacao <|-- Transferencia
    Relatorio ..> Extrato
```

### Principais classes

| Classe | Responsabilidade |
|---|---|
| `TelaPrincipal` | Janela principal, menu lateral e carregamento e salvamento dos dados |
| `GerenciarContas` | Lista de contas e de categorias, cadastro, remoção e salvamento |
| `Conta` | Nome, saldo, extrato e controle de alterações |
| `Extrato` | Lista de transações da conta, com busca por ID |
| `Transacao` | Base abstrata: id, conta, tipo, data, valor, descrição e categoria |
| `Receita`, `Despesa`, `Transferencia` | Tipos concretos, cada um com sua regra de saldo |
| `Categoria` | Nome da categoria, validado e padronizado |
| `Relatorio` | Totais por tipo e extratos filtrados por mês e ano |
| `GerenciarArquivos` | Leitura e gravação dos arquivos JSON, com Gson |
| `ExcecoesFinanceiras` | Exceções de valor inválido, saldo insuficiente, conta não encontrada e falha de arquivo |

## Persistência

Os dados são gravados na pasta de onde a aplicação é executada:

- `Arquivo.json`: contas e transações.
- `Categorias.json`: categorias cadastradas.

A gravação acontece quando você escolhe salvar ao fechar a janela. Se escolher não salvar, as alterações da sessão são descartadas.

## Como executar

**Pré-requisitos:** JDK 21 e Maven.

```shell
mvn clean compile
```

Depois, execute a classe `TelaPrincipal`, que contém o método `main`. No VS Code, abra a pasta do projeto e aguarde o Maven importar as dependências.

## Limitações conhecidas

- Os IDs das transações são gerados por um contador que reinicia a cada execução, o que pode repetir identificadores entre sessões.
- A edição altera apenas valor e descrição. Data, categoria, tipo e conta não podem ser alterados.
- O cancelamento remove a transação do extrato, sem manter histórico.
- O relatório da interface filtra por mês, ano e conta. O filtro por categoria existe no modelo, mas não na tela.
- Se o arquivo de dados estiver corrompido, a aplicação não abre e não mostra mensagem clara.
- Categorias aceitam apenas letras, com no mínimo 4.
- Os dados ficam em arquivos JSON locais, sem criptografia nem cópia de segurança.

## Possíveis melhorias

- Salvar o contador de IDs junto com os dados, para manter os IDs únicos.
- Permitir editar todos os campos da transação, com histórico de alterações.
- Exportar relatórios em PDF ou CSV.
- Incluir gráficos de receitas e despesas por categoria ao longo do tempo.
- Criar backup automático dos arquivos de dados antes de cada gravação.

## Equipe

| Integrante |
|---|
| Caio Eduardo Rios Moreira |
| David N'canande Sá |
| Ryan Torres Costa Trindade |

---

<div align="center">

Feito com ☕ e Java na **UFRPE/UABJ**

</div>
