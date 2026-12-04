import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class PainelLancamento extends JPanel {

    private JComboBox<String> cmbTipo;
    private JTextField txtValor;
    private JTextField txtData;
    private JComboBox<String> cmbCategoria;
    private JTextField txtDescricao;
    private JComboBox<String> cmbOrigem;
    private JComboBox<String> cmbDestino;
    private JButton btnLimpar;
    private JButton btnRegistrar;

    private DialogoRegistrar dialogoRegistrar;
    private final GerenciarContas gerenciarContas;
    private final JFrame janela;

    public PainelLancamento(JFrame janela, GerenciarContas gerenciarContas) {
        this.janela = janela;
        this.gerenciarContas = gerenciarContas;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        dialogoRegistrar = new DialogoRegistrar(janela);

        JLabel titulo = new JLabel("Novo Lançamento");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        add(titulo, BorderLayout.NORTH);

        cmbTipo = new JComboBox<>(new String[]{"Receita", "Despesa", "Transferência"});
        txtValor = new JTextField(20);
        txtData = new JTextField(20);
        txtData.setText(LocalDate.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE));
        cmbCategoria = new JComboBox<>(new String[]{"Selecione..."});
        cmbCategoria.setEditable(true);
        atualizarCategorias();
        txtDescricao = new JTextField(20);
        cmbOrigem = new JComboBox<>(new String[]{"Selecione a conta..."});
        cmbDestino = new JComboBox<>(new String[]{"Selecione a conta..."});
        atualizarContas();

        cmbTipo.addActionListener(e -> atualizarCamposPorTipo());
        atualizarCamposPorTipo();
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                atualizarContas();
                atualizarCategorias();
            }
        });

        String[] rotulos = {"Tipo:", "Valor (R$):", "Data:", "Categoria:", "Descrição:",
                "Conta de Origem:", "Conta de Destino:"};
        JComponent[] campos = {cmbTipo, txtValor, txtData, cmbCategoria, txtDescricao, cmbOrigem, cmbDestino};

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < rotulos.length; i++) {
            g.gridy = i;
            g.gridx = 0;
            g.fill = GridBagConstraints.NONE;
            g.weightx = 0;
            form.add(new JLabel(rotulos[i]), g);
            g.gridx = 1;
            g.fill = GridBagConstraints.HORIZONTAL;
            g.weightx = 1;
            form.add(campos[i], g);
        }

        JLabel info = new JLabel("Para transferências, selecione a conta de origem e destino.");
        info.setOpaque(true);
        info.setBackground(new Color(232, 240, 252));
        info.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        g.gridy = rotulos.length;
        g.gridx = 0;
        g.gridwidth = 2;
        form.add(info, g);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(form, BorderLayout.NORTH);
        add(topo, BorderLayout.CENTER);

        btnLimpar = new JButton("Limpar");
        btnRegistrar = new JButton("Registrar");

        btnLimpar.addActionListener(e -> limparCampos());
        btnRegistrar.addActionListener(e -> registrarLancamento());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        botoes.add(btnLimpar);
        botoes.add(btnRegistrar);
        add(botoes, BorderLayout.SOUTH);
    }

    private void atualizarContas() {
        Object origemSelecionada = cmbOrigem.getSelectedItem();
        Object destinoSelecionado = cmbDestino.getSelectedItem();

        cmbOrigem.removeAllItems();
        cmbDestino.removeAllItems();
        cmbOrigem.addItem("Selecione a conta...");
        cmbDestino.addItem("Selecione a conta...");
        for (Conta conta : gerenciarContas.mostrarContas()) {
            cmbOrigem.addItem(conta.mostrarNome());
            cmbDestino.addItem(conta.mostrarNome());
        }

        if (origemSelecionada != null && itemExiste(cmbOrigem, origemSelecionada.toString())) {
            cmbOrigem.setSelectedItem(origemSelecionada);
        }
        if (destinoSelecionado != null && itemExiste(cmbDestino, destinoSelecionado.toString())) {
            cmbDestino.setSelectedItem(destinoSelecionado);
        }
    }

    private boolean itemExiste(JComboBox<String> combo, String valor) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (valor.equals(combo.getItemAt(i))) {
                return true;
            }
        }
        return false;
    }

    private void atualizarCamposPorTipo() {
        boolean transferencia = "Transferência".equals(cmbTipo.getSelectedItem());
        cmbDestino.setEnabled(transferencia);
    }

    private void limparCampos() {
        cmbTipo.setSelectedIndex(0);
        txtValor.setText("");
        txtData.setText(LocalDate.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE));
        atualizarCategorias();
        cmbCategoria.setSelectedItem("Selecione...");
        txtDescricao.setText("");
        atualizarContas();
        cmbOrigem.setSelectedIndex(0);
        cmbDestino.setSelectedIndex(0);
        txtValor.requestFocusInWindow();
    }

    private void registrarLancamento() {
        try {
            String tipo = (String) cmbTipo.getSelectedItem();
            String nomeOrigem = (String) cmbOrigem.getSelectedItem();
            if (nomeOrigem == null || nomeOrigem.startsWith("Selecione")) {
                throw new ExcecoesFinanceiras.ValorInvalidoException("Selecione a conta.");
            }

            Conta origem = gerenciarContas.puxarContaPeloNome(nomeOrigem);
            if (origem == null) {
                throw new ExcecoesFinanceiras.ContaNaoEncontradaException(
                        "Conta de origem não encontrada.");
            }

            LocalDate data;
            try {
                data = LocalDate.parse(txtData.getText().trim());
            } catch (DateTimeParseException e) {
                throw new ExcecoesFinanceiras.ValorInvalidoException(
                        "Data inválida. Use o formato AAAA-MM-DD.", e);
            }

            double valor;
            try {
                String textoValor = txtValor.getText().trim();
                if (textoValor.contains(",")) {
                    textoValor = textoValor.replace(".", "").replace(",", ".");
                }
                valor = Double.parseDouble(textoValor);
            } catch (NumberFormatException e) {
                throw new ExcecoesFinanceiras.ValorInvalidoException("Valor inválido.", e);
            }

            Categoria categoria = null;
            Object categoriaSelecionada = cmbCategoria.getSelectedItem();
            if (categoriaSelecionada != null) {
                String nomeCategoria = categoriaSelecionada.toString().trim();
                if (!nomeCategoria.isEmpty() && !"Selecione...".equals(nomeCategoria)) {
                    categoria = buscarCategoriaCadastrada(nomeCategoria);
                }
            }

            if ("Transferência".equals(tipo)) {
                String nomeDestino = (String) cmbDestino.getSelectedItem();
                if (nomeDestino == null || nomeDestino.startsWith("Selecione")) {
                    throw new ExcecoesFinanceiras.ValorInvalidoException(
                            "Selecione a conta de destino.");
                }
                Conta destino = gerenciarContas.puxarContaPeloNome(nomeDestino);
                if (destino == null) {
                    throw new ExcecoesFinanceiras.ContaNaoEncontradaException(
                            "Conta de destino não encontrada.");
                }
                new Transferencia(origem, destino).registrar(
                        origem, destino, data, valor, txtDescricao.getText(), categoria);
            } else if ("Receita".equals(tipo)) {
                new Receita(origem).registrar(
                        origem, data, valor, txtDescricao.getText(), categoria);
            } else {
                new Despesa(origem).registrar(
                        origem, data, valor, txtDescricao.getText(), categoria);
            }

            limparCampos();
            dialogoRegistrar.setMensagem("Lançamento registrado!");
            dialogoRegistrar.setLocationRelativeTo(janela);
            dialogoRegistrar.setVisible(true);
        } catch (IllegalArgumentException | IllegalStateException e) {
            dialogoRegistrar.setMensagem("Não foi possível registrar: " + e.getMessage());
            dialogoRegistrar.setLocationRelativeTo(janela);
            dialogoRegistrar.setVisible(true);
        }
    }

    private Categoria buscarCategoriaCadastrada(String nome) {
        for (Categoria categoria : gerenciarContas.mostrarCategorias()) {
            if (nome.equalsIgnoreCase(categoria.puxarNome())) {
                return categoria;
            }
        }
        throw new ExcecoesFinanceiras.ValorInvalidoException(
                "A categoria informada não está cadastrada.");
    }

    private void atualizarCategorias() {
        Object categoriaSelecionada = cmbCategoria.getSelectedItem();
        cmbCategoria.removeAllItems();
        cmbCategoria.addItem("Selecione...");
        for (Categoria categoria : gerenciarContas.mostrarCategorias()) {
            cmbCategoria.addItem(categoria.puxarNome());
        }
        if (categoriaSelecionada != null) {
            cmbCategoria.setSelectedItem(categoriaSelecionada);
        } else {
            cmbCategoria.setSelectedItem("Selecione...");
        }
    }
}