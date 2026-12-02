import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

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

    public PainelExtrato(JFrame janela) {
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
        cmbCategoria = new JComboBox<>(new String[]{"Todas"});
        btnFiltrar = new JButton("Filtrar");

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        filtros.add(new JLabel("Conta:"));
        filtros.add(cmbConta);
        filtros.add(new JLabel("Período:"));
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

        // Tabela (vazia)
        modelo = new DefaultTableModel(new Object[][]{},
                new String[]{"Data", "Descrição", "Categoria", "Tipo", "Valor (R$)"}) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = new JTable(modelo);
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

        // TODO: btnEditar   -> abrir dialogoEditar
        // TODO: btnCancelar -> abrir dialogoCancelar

        JPanel botoes = new JPanel(new GridLayout(2, 1, 5, 5));
        botoes.add(btnEditar);
        botoes.add(btnCancelar);

        JPanel rodape = new JPanel(new BorderLayout(10, 0));
        rodape.add(info, BorderLayout.CENTER);
        rodape.add(botoes, BorderLayout.EAST);
        add(rodape, BorderLayout.SOUTH);
    }
}