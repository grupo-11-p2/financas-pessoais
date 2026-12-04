Sistema de Finanças Pessoais

Sistema de controle financeiro pessoal em Java, com interface gráfica em Swing e persistência em JSON. Desenvolvido na disciplina de Programação Orientada a Objetos (P2), UFRPE/UABJ.

Sobre o projeto

O sistema permite organizar, acompanhar e administrar as finanças pessoais por meio de contas, lançamentos, extratos, relatórios e categorias.

O projeto aplica os pilares da orientação a objetos:

Pilar	Onde aparece
Abstração	Transacao é uma classe abstrata com o comportamento comum das movimentações
Herança	Receita, Despesa e Transferencia estendem Transacao
Polimorfismo	Cada tipo de transação implementa o seu próprio cancelar() e editar()
Encapsulamento	Saldo e extrato só são alterados pelas operações da Conta e de Transacao
Funcionalidades
Cadastro e remoção de contas. Ao remover uma conta, as transferências relacionadas são canceladas.
Registro de receitas, despesas e transferências entre contas, com data, valor, descrição e categoria opcional.
Edição de valor e descrição de uma transação já registrada.
Cancelamento de transações, com validação de saldo antes da alteração.
Extrato por conta, com filtros por período (AAAA-MM-DD), categoria e conta.
Relatório mensal por conta ou geral, com total de receitas, total de despesas e saldo do mês.
Cadastro e remoção de categorias. Uma categoria em uso não pode ser removida.
Salvamento dos dados em JSON ao sair da aplicação.
Regras de negócio
O saldo de uma conta não pode ficar negativo.
Uma despesa só é registrada se houver saldo suficiente na conta.
Uma transferência só é registrada se houver saldo suficiente na conta de origem.
Receitas e transferências só podem ser canceladas ou editadas se o saldo da conta não ficar negativo.
Despesas podem ser canceladas a qualquer momento, pois devolvem o valor à conta.
Todo valor de transação deve ser maior que zero.
A conta de origem e a de destino de uma transferência devem ser diferentes.
Nomes de contas não se repetem, independentemente de maiúsculas e minúsculas.
Categorias têm no mínimo 4 letras, sem números ou símbolos. Os nomes são gravados em maiúsculas e não se repetem.
Ao registrar um lançamento com uma categoria nova, ela é criada automaticamente.
Arquitetura

O UML final está em docs/UML.pdf e é dividido em três partes:

Interface Swing: TelaPrincipal e os painéis de contas, lançamento, extrato, relatório e categorias, com seus diálogos.
Modelo e persistência: GerenciarContas, Conta, Extrato, Transacao e suas especializações, Relatorio, Categoria e GerenciarArquivos.
Exceções: ExcecoesFinanceiras e suas exceções de domínio.
Principais classes
Classe	Responsabilidade
TelaPrincipal	Janela principal, menu lateral, carregamento dos dados ao abrir e pergunta de salvamento ao fechar
GerenciarContas	Lista de contas e de categorias, cadastro, remoção, busca por nome e salvamento
Conta	Nome, saldo, extrato e controle de alterações
Extrato	Lista de transações da conta, com busca por ID
Transacao	Classe abstrata com dados comuns: id, nome da conta, tipo, data, valor, descrição e categoria
Receita, Despesa, Transferencia	Tipos concretos de transação, cada um com sua regra de saldo
Categoria	Nome da categoria, validado e padronizado
Relatorio	Totais por tipo e extratos filtrados por mês e ano
GerenciarArquivos	Leitura e gravação dos arquivos JSON, com Gson
ExcecoesFinanceiras	Exceções de valor inválido, saldo insuficiente, conta não encontrada e falha de arquivo
Persistência

Os dados são gravados em dois arquivos na pasta de onde a aplicação é executada:

Arquivo.json: contas e suas transações.
Categorias.json: categorias cadastradas.

A gravação acontece quando o usuário escolhe salvar ao fechar a janela. Se escolher não salvar, as alterações da sessão são descartadas.

Como executar

Pré-requisitos: JDK 21 e Maven.

Compile o projeto com:

mvn clean compile

Depois execute a classe TelaPrincipal, que contém o método main. No VS Code, abra a pasta do projeto e aguarde o Maven importar as dependências.

Limitações conhecidas
Os IDs das transações são gerados por um contador que reinicia a cada execução, o que pode repetir identificadores entre sessões.
A edição altera apenas valor e descrição. Data, categoria, tipo e conta não podem ser alterados.
O cancelamento remove a transação do extrato, sem manter histórico.
O relatório da interface filtra por mês, ano e conta. O filtro por categoria existe no modelo, mas não na tela.
Se o arquivo de dados estiver corrompido, a aplicação não é aberta e não mostra uma mensagem clara na tela.
Categorias aceitam apenas letras, com no mínimo 4.
Os dados ficam em arquivos JSON locais, sem criptografia nem cópia de segurança.
Possíveis melhorias
Salvar o contador de IDs junto com os dados, para manter os IDs únicos.
Permitir a edição de todos os campos da transação, com histórico de alterações.
Exportar relatórios em PDF ou CSV.
Incluir gráficos de receitas e despesas por categoria ao longo do tempo.
Criar backup automático dos arquivos de dados antes de cada gravação.
Equipe
Caio Eduardo Rios Moreira
David N'canande Sá
Ryan Torres Costa Trindade

Feito com Java na UFRPE/UABJ.
