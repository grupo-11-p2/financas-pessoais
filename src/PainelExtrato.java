import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class PainelExtrato extends JPanel {

    private JComboBox<String> cmbConta;
    private JTextField txtDataInicio;
    private JTextField txtDataFim;
    private JComboBox<String> cmbCategoria;
    private JButton btnFiltrar;

    private JTable tabela;
    private DefaultTableModel modelo;
    private JScrollPane scrollTabela;

    private JButton btnEditar;
    private JButton btnCancelar;

    private DialogoEditarTransacao dialogoEditar;
    private DialogoCancelarTransacao dialogoCancelar;

    private final GerenciarContas gerenciarContas;
    private Conta contaEscolhida = null;

    private boolean validarData(String texto) {
        if (texto == null) {
            return false;
        }
        try {
            LocalDate.parse(texto.trim());
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    private void exibirErro(String mensagem, String titulo) {
        Toolkit.getDefaultToolkit().beep();
        JOptionPane.showMessageDialog(this, mensagem, titulo, JOptionPane.ERROR_MESSAGE);
    }

    private void atualizarDados() {
        cmbConta.removeAllItems();
        preencherTabela();

        for (Conta conta : gerenciarContas.mostrarContas()) {
            cmbConta.addItem(conta.mostrarNome());
        }
    }

    private void preencherTabela() {
        modelo.setRowCount(0);
    }

    private void preencherTabela(List<Transacao> transacao) {
        modelo.setRowCount(0);

        for (Transacao item : transacao) {
            String categoria = item.puxarCategoria() == null
                    ? "Sem categoria"
                    : item.puxarCategoria().puxarNome();
            modelo.addRow(new Object[] {
                item.puxarId(),
                item.puxarData(),
                item.puxarDescricao(),
                categoria,
                item.puxarTipo(),
                item.puxarValor()
            });
        }
    }

    public PainelExtrato(JFrame janela, GerenciarContas gerenciarContas) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        dialogoEditar = new DialogoEditarTransacao(janela);
        dialogoCancelar = new DialogoCancelarTransacao(janela);

        // Topo: título + filtros
        JLabel titulo = new JLabel("Extrato");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));

        cmbConta = new JComboBox<>();
        txtDataInicio = new JTextField(8);
        txtDataFim = new JTextField(8);
        cmbCategoria = new JComboBox<>(new String[] { "Todas" });
        btnFiltrar = new JButton("Filtrar");

        JPanel camposFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        camposFiltros.add(new JLabel("Conta:"));
        camposFiltros.add(cmbConta);
        camposFiltros.add(new JLabel("Período:"));
        camposFiltros.add(txtDataInicio);
        camposFiltros.add(new JLabel("até"));
        camposFiltros.add(txtDataFim);
        camposFiltros.add(new JLabel("Categoria:"));
        camposFiltros.add(cmbCategoria);
        camposFiltros.add(btnFiltrar);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(titulo, BorderLayout.NORTH);
        topo.add(camposFiltros, BorderLayout.CENTER);
        add(topo, BorderLayout.NORTH);

        this.gerenciarContas = gerenciarContas;

        // Tabela (vazia)
        modelo = new DefaultTableModel(new Object[][] {},
                new String[] { "ID", "Data", "Descrição", "Categoria", "Tipo", "Valor (R$)" }) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tabela = new JTable(modelo);
        tabela.removeColumn(tabela.getColumnModel().getColumn(0));
        tabela.setRowHeight(26);
        scrollTabela = new JScrollPane(tabela);
        scrollTabela.setBorder(BorderFactory.createTitledBorder("Extrato da Conta:"));
        add(scrollTabela, BorderLayout.CENTER);

        // Rodapé
        JLabel info = new JLabel("Selecione uma transação para editar ou cancelar.");
        info.setOpaque(true);
        info.setBackground(new Color(232, 240, 252));
        info.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        btnEditar = new JButton("Editar Selecionada");
        btnCancelar = new JButton("Cancelar Selecionada");

        btnFiltrar.addActionListener(e -> {
            String textoDataInicio = txtDataInicio.getText().trim();
            String textoDataFim = txtDataFim.getText().trim();
            String nomeSelecionado = (String) cmbConta.getSelectedItem();

            String dataInicio = null;
            String dataFim = null;

            if (!textoDataInicio.isEmpty()) {
                dataInicio = textoDataInicio;
            }
            if (!textoDataFim.isEmpty()) {
                dataFim = textoDataFim;
            }
            if (nomeSelecionado == null || nomeSelecionado.trim().isEmpty()) {
                exibirErro("Selecione uma conta.", "Conta não selecionada");
                return;
            }
            contaEscolhida = gerenciarContas.puxarContaPeloNome(nomeSelecionado);
            if (contaEscolhida == null) {
                exibirErro("A conta selecionada não foi encontrada.",
                        "Conta não encontrada");
                return;
            }
            if (contaEscolhida.puxarExtrato().puxarListaTransacao().isEmpty()) {
                exibirErro("Não há extrato para ser filtrado.", "Extrato vazio");
                return;
            }

            if (dataInicio == null && dataFim == null) {
                preencherTabela(contaEscolhida.puxarExtrato().puxarListaTransacao());
                return;
            }

            if (dataInicio == null || dataFim == null) {
                exibirErro("Preencha as duas datas do período.", "Período incompleto");
                return;
            }

            if (!validarData(dataInicio) || !validarData(dataFim)) {
                exibirErro("Informe as datas no formato AAAA-MM-DD.", "Data inválida");
                return;
            }

            LocalDate inicio = LocalDate.parse(dataInicio);
            LocalDate fim = LocalDate.parse(dataFim);
            if (inicio.isAfter(fim)) {
                exibirErro("A data inicial não pode ser posterior à data final.",
                        "Período inválido");
                return;
            }

            List<Transacao> listaFiltrada = contaEscolhida.puxarExtrato()
                    .filtrarPorPeriodo(inicio, fim);
            preencherTabela(listaFiltrada);
        });

        // TODO: btnEditar -> abrir dialogoEditar
        // TODO: btnCancelar -> abrir dialogoCancelar

        btnCancelar.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha == -1) {
                exibirErro("Selecione uma transação para cancelar.", "Nenhuma transação selecionada");
                return;
            }

            int linhaModelo = tabela.convertRowIndexToModel(linha);
            int id = (int) modelo.getValueAt(linhaModelo, 0);

            if (!dialogoCancelar.confirmar()) {
                return;
            }

            String nomeConta = (String) cmbConta.getSelectedItem();
            Conta contaEscolhida = gerenciarContas.puxarContaPeloNome(nomeConta);
            if (contaEscolhida == null) {
                exibirErro("A conta selecionada não foi encontrada.", "Conta não encontrada");
                return;
            }

            Transacao transacao = contaEscolhida.puxarExtrato().buscarPorId(id);
            if (transacao == null) {
                exibirErro("A transação selecionada não foi encontrada.", "Transação não encontrada");
                return;
            }

            try {
                if (transacao instanceof Transferencia) {
                    Transferencia transferencia = (Transferencia) transacao;
                    Conta contaDestino = gerenciarContas.puxarContaPeloNome(
                            transferencia.puxarNomeContaDestino());
                    transacao.cancelar(contaEscolhida, contaDestino);
                } else {
                    transacao.cancelar(contaEscolhida);
                }
                modelo.removeRow(linhaModelo);
            } catch (IllegalArgumentException | IllegalStateException e1) {
                exibirErro(e1.getMessage(), "Não foi possível cancelar");
            }
        });

        btnEditar.addActionListener(e -> {
            int linha = tabela.getSelectedRow();

            if (linha == -1) {
                exibirErro("Selecione uma transação para cancelar.", "Nenhuma transação selecionada");
                return;
            }

            int linhaModelo = tabela.convertRowIndexToModel(linha);
            int id = (int) modelo.getValueAt(linhaModelo, 0);

            Double novoValor = dialogoEditar.confirmar();
            if (novoValor == null) {
                return;
            }

            //Parei aqui.
        });

        JPanel botoes = new JPanel(new GridLayout(2, 1, 5, 5));
        botoes.add(btnEditar);
        botoes.add(btnCancelar);

        JPanel rodape = new JPanel(new BorderLayout(10, 0));
        rodape.add(info, BorderLayout.CENTER);
        rodape.add(botoes, BorderLayout.EAST);
        add(rodape, BorderLayout.SOUTH);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                atualizarDados();
            }
        });
    }
}