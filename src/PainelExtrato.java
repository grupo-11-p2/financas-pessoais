import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class PainelExtrato extends JPanel {

    private static final String TODAS_CONTAS = "Todas";
    private static final String TODAS_CATEGORIAS = "Todas";
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final JFrame janela;
    private final GerenciarContas gerenciarContas;
    private final List<Transacao> transacoesExibidas = new ArrayList<>();

    private JComboBox<String> cmbConta;
    private JTextField txtDataInicio;
    private JTextField txtDataFim;
    private JComboBox<String> cmbCategoria;
    private JTable tabela;
    private DefaultTableModel modelo;
    private JButton btnEditar;
    private JButton btnCancelar;

    private final DialogoEditarTransacao dialogoEditar;
    private final DialogoCancelarTransacao dialogoCancelar;
    private Transacao transacaoEmEdicao;
    private boolean atualizandoFiltros;

    public PainelExtrato(JFrame janela, GerenciarContas gerenciarContas) {
        this.janela = janela;
        this.gerenciarContas = gerenciarContas;
        dialogoEditar = new DialogoEditarTransacao(janela);
        dialogoCancelar = new DialogoCancelarTransacao(janela);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Extrato");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));

        cmbConta = new JComboBox<>();
        txtDataInicio = new JTextField(8);
        txtDataFim = new JTextField(8);
        cmbCategoria = new JComboBox<>(new String[] { TODAS_CATEGORIAS });
        JButton btnFiltrar = new JButton("Filtrar");

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        filtros.add(new JLabel("Conta:"));
        filtros.add(cmbConta);
        filtros.add(new JLabel("Período (AAAA-MM-DD):"));
        filtros.add(txtDataInicio);
        filtros.add(new JLabel("até"));
        filtros.add(txtDataFim);
        filtros.add(new JLabel("Categoria:"));
        filtros.add(cmbCategoria);
        filtros.add(btnFiltrar);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(titulo, BorderLayout.NORTH);
        topo.add(filtros, BorderLayout.CENTER);
        add(topo, BorderLayout.NORTH);

        modelo = new DefaultTableModel(new Object[][] {},
                new String[] { "Data", "Descrição", "Categoria", "Tipo", "Valor (R$)" }) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        tabela = new JTable(modelo);
        tabela.setRowHeight(26);
        JScrollPane scrollTabela = new JScrollPane(tabela);
        scrollTabela.setBorder(BorderFactory.createTitledBorder("Extrato da Conta:"));
        add(scrollTabela, BorderLayout.CENTER);

        JLabel info = new JLabel("Selecione uma transação para editar ou cancelar.");
        info.setOpaque(true);
        info.setBackground(new Color(232, 240, 252));
        info.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        btnEditar = new JButton("Editar Selecionada");
        btnCancelar = new JButton("Cancelar Selecionada");
        btnEditar.setEnabled(false);
        btnCancelar.setEnabled(false);

        JPanel botoes = new JPanel(new GridLayout(2, 1, 5, 5));
        botoes.add(btnEditar);
        botoes.add(btnCancelar);

        JPanel rodape = new JPanel(new BorderLayout(10, 0));
        rodape.add(info, BorderLayout.CENTER);
        rodape.add(botoes, BorderLayout.EAST);
        add(rodape, BorderLayout.SOUTH);

        cmbConta.addActionListener(e -> {
            if (!atualizandoFiltros) {
                atualizarCategorias();
                aplicarFiltros();
            }
        });
        cmbCategoria.addActionListener(e -> {
            if (!atualizandoFiltros) {
                aplicarFiltros();
            }
        });
        btnFiltrar.addActionListener(e -> aplicarFiltros());
        tabela.getSelectionModel().addListSelectionListener(this::atualizarBotoes);
        btnEditar.addActionListener(e -> abrirEdicao());
        btnCancelar.addActionListener(e -> abrirCancelamento());

        dialogoEditar.getBtnCancelar().addActionListener(e -> dialogoEditar.dispose());
        dialogoEditar.getBtnSalvar().addActionListener(e -> salvarEdicao());
        dialogoCancelar.getBtnNao().addActionListener(e -> dialogoCancelar.dispose());
        dialogoCancelar.getBtnSim().addActionListener(e -> cancelarTransacao());

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                atualizarContas();
            }
        });
        atualizarContas();
    }

    private void atualizarContas() {
        Object contaSelecionada = cmbConta.getSelectedItem();
        atualizandoFiltros = true;
        cmbConta.removeAllItems();
        cmbConta.addItem(TODAS_CONTAS);
        for (Conta conta : gerenciarContas.mostrarContas()) {
            cmbConta.addItem(conta.mostrarNome());
        }
        if (contaSelecionada != null && contemConta(contaSelecionada.toString())) {
            cmbConta.setSelectedItem(contaSelecionada);
        } else {
            cmbConta.setSelectedItem(TODAS_CONTAS);
        }
        atualizandoFiltros = false;
        atualizarCategorias();
        aplicarFiltros();
    }

    private boolean contemConta(String nome) {
        for (int i = 0; i < cmbConta.getItemCount(); i++) {
            if (nome.equalsIgnoreCase(cmbConta.getItemAt(i))) {
                return true;
            }
        }
        return false;
    }

    private void atualizarCategorias() {
        String categoriaSelecionada = (String) cmbCategoria.getSelectedItem();
        atualizandoFiltros = true;
        cmbCategoria.removeAllItems();
        cmbCategoria.addItem(TODAS_CATEGORIAS);

        for (Categoria categoria : gerenciarContas.mostrarCategorias()) {
            if (categoria.puxarNome() != null
                    && !contemCategoria(categoria.puxarNome())) {
                cmbCategoria.addItem(categoria.puxarNome());
            }
        }
        for (Conta conta : gerenciarContas.mostrarContas()) {
            for (Transacao transacao : conta.puxarExtrato().puxarListaTransacao()) {
                Categoria categoria = transacao.puxarCategoria();
                if (categoria != null && categoria.puxarNome() != null
                        && !contemCategoria(categoria.puxarNome())) {
                    cmbCategoria.addItem(categoria.puxarNome());
                }
            }
        }
        if (categoriaSelecionada != null && contemCategoria(categoriaSelecionada)) {
            cmbCategoria.setSelectedItem(categoriaSelecionada);
        } else {
            cmbCategoria.setSelectedItem(TODAS_CATEGORIAS);
        }
        atualizandoFiltros = false;
    }

    private boolean contemCategoria(String nome) {
        for (int i = 0; i < cmbCategoria.getItemCount(); i++) {
            if (nome.equalsIgnoreCase(cmbCategoria.getItemAt(i))) {
                return true;
            }
        }
        return false;
    }

    private void aplicarFiltros() {
        LocalDate dataInicio;
        LocalDate dataFim;
        try {
            dataInicio = lerDataOpcional(txtDataInicio.getText());
            dataFim = lerDataOpcional(txtDataFim.getText());
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(janela,
                    "Informe as datas no formato AAAA-MM-DD.",
                    "Data inválida", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (dataInicio != null && dataFim != null && dataInicio.isAfter(dataFim)) {
            JOptionPane.showMessageDialog(janela,
                    "A data inicial não pode ser posterior à data final.",
                    "Período inválido", JOptionPane.ERROR_MESSAGE);
            return;
        }

        modelo.setRowCount(0);
        transacoesExibidas.clear();
        Conta conta = contaSelecionada();
        if (conta == null && !todasAsContasSelecionadas()) {
            atualizarBotoes(null);
            return;
        }

        String categoriaSelecionada = (String) cmbCategoria.getSelectedItem();
        Set<Integer> transacoesAdicionadas = new HashSet<>();
        List<Conta> contasFiltradas = todasAsContasSelecionadas()
                ? gerenciarContas.mostrarContas()
                : java.util.Collections.singletonList(conta);
        for (Conta contaFiltrada : contasFiltradas) {
            for (Transacao transacao : contaFiltrada.puxarExtrato().puxarListaTransacao()) {
                if (!transacoesAdicionadas.add(transacao.puxarId())) {
                    continue;
                }
                LocalDate data = transacao.puxarData();
                if (data == null
                        || (dataInicio != null && data.isBefore(dataInicio))
                        || (dataFim != null && data.isAfter(dataFim))) {
                    continue;
                }

                Categoria categoria = transacao.puxarCategoria();
                String nomeCategoria = categoria == null || categoria.puxarNome() == null
                        ? "Sem categoria"
                        : categoria.puxarNome();
                if (categoriaSelecionada != null
                        && !TODAS_CATEGORIAS.equals(categoriaSelecionada)
                        && !categoriaSelecionada.equalsIgnoreCase(nomeCategoria)) {
                    continue;
                }

                transacoesExibidas.add(transacao);
                modelo.addRow(new Object[] {
                        data.format(FORMATO_DATA),
                        transacao.puxarDescricao(),
                        nomeCategoria,
                        transacao.puxarTipo(),
                        String.format("%.2f", transacao.puxarValor())
                });
            }
        }
        tabela.clearSelection();
        atualizarBotoes(null);
    }

    private LocalDate lerDataOpcional(String texto) {
        String valor = texto.trim();
        return valor.isEmpty() ? null : LocalDate.parse(valor);
    }

    private Conta contaSelecionada() {
        Object nome = cmbConta.getSelectedItem();
        if (nome == null || TODAS_CONTAS.equals(nome.toString())) {
            return null;
        }
        return gerenciarContas.puxarContaPeloNome(nome.toString());
    }

    private boolean todasAsContasSelecionadas() {
        Object nome = cmbConta.getSelectedItem();
        return nome != null && TODAS_CONTAS.equals(nome.toString());
    }

    private Transacao transacaoSelecionada() {
        int linha = tabela.getSelectedRow();
        return linha < 0 || linha >= transacoesExibidas.size()
                ? null
                : transacoesExibidas.get(linha);
    }

    private void atualizarBotoes(ListSelectionEvent evento) {
        if (evento == null || !evento.getValueIsAdjusting()) {
            boolean selecionada = transacaoSelecionada() != null;
            btnEditar.setEnabled(selecionada);
            btnCancelar.setEnabled(selecionada);
        }
    }

    private void abrirEdicao() {
        transacaoEmEdicao = transacaoSelecionada();
        if (transacaoEmEdicao == null) {
            return;
        }
        dialogoEditar.getTxtDescricao().setText(transacaoEmEdicao.puxarDescricao());
        dialogoEditar.getTxtValor().setText(String.valueOf(transacaoEmEdicao.puxarValor()));
        dialogoEditar.setLocationRelativeTo(janela);
        dialogoEditar.setVisible(true);
    }

    private void salvarEdicao() {
        if (transacaoEmEdicao == null) {
            return;
        }
        try {
            String textoValor = dialogoEditar.getTxtValor().getText().trim();
            if (textoValor.contains(",")) {
                textoValor = textoValor.replace(".", "").replace(",", ".");
            }
            double novoValor = Double.parseDouble(textoValor);
            Conta origem = gerenciarContas.puxarContaPeloNome(
                    transacaoEmEdicao.puxarNomeConta());
            if (origem == null) {
                throw new ExcecoesFinanceiras.ContaNaoEncontradaException(
                        "A conta da transação não foi encontrada.");
            }

            if (transacaoEmEdicao instanceof Transferencia) {
                Transferencia transferencia = (Transferencia) transacaoEmEdicao;
                Conta destino = gerenciarContas.puxarContaPeloNome(
                        transferencia.puxarNomeContaDestino());
                if (destino == null) {
                    throw new ExcecoesFinanceiras.ContaNaoEncontradaException(
                            "A conta de destino não foi encontrada.");
                }
                transacaoEmEdicao.editar(origem, destino, novoValor);
                destino.puxarExtrato().marcarDadosModificados();
            } else {
                transacaoEmEdicao.editar(origem, novoValor);
            }

            transacaoEmEdicao.aplicarDescricao(dialogoEditar.getTxtDescricao().getText());
            origem.puxarExtrato().marcarDadosModificados();
            transacaoEmEdicao = null;
            dialogoEditar.dispose();
            atualizarCategorias();
            aplicarFiltros();
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(dialogoEditar,
                    "Não foi possível editar a transação: " + e.getMessage(),
                    "Erro ao editar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirCancelamento() {
        if (transacaoSelecionada() == null) {
            return;
        }
        dialogoCancelar.setLocationRelativeTo(janela);
        dialogoCancelar.setVisible(true);
    }

    private void cancelarTransacao() {
        Transacao transacao = transacaoSelecionada();
        if (transacao == null) {
            dialogoCancelar.dispose();
            return;
        }
        try {
            Conta origem = gerenciarContas.puxarContaPeloNome(transacao.puxarNomeConta());
            if (origem == null) {
                throw new ExcecoesFinanceiras.ContaNaoEncontradaException(
                        "A conta da transação não foi encontrada.");
            }
            if (transacao instanceof Transferencia) {
                Transferencia transferencia = (Transferencia) transacao;
                Conta destino = gerenciarContas.puxarContaPeloNome(
                        transferencia.puxarNomeContaDestino());
                if (destino == null) {
                    throw new ExcecoesFinanceiras.ContaNaoEncontradaException(
                            "A conta de destino não foi encontrada.");
                }
                transacao.cancelar(origem, destino);
            } else {
                transacao.cancelar(origem);
            }
            dialogoCancelar.dispose();
            atualizarCategorias();
            aplicarFiltros();
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(dialogoCancelar,
                    "Não foi possível cancelar a transação: " + e.getMessage(),
                    "Erro ao cancelar", JOptionPane.ERROR_MESSAGE);
        }
    }
}
