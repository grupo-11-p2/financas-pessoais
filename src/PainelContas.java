import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class PainelContas extends JPanel {
    private final JFrame janela;

    private final GerenciarContas gerenciarContas;

    // Tabela e saldo total
    private JTable tabela;
    private DefaultTableModel modelo;
    private JPanel painelTotal; // começa invisível
    private JLabel lblSaldoTotal;

    // Botões
    private JButton btnNovaConta;
    private JButton btnExcluir;

    // Popups (criados, mas não abrem sozinhos)
    private DialogoNovaConta dialogoNovaConta;
    private DialogoExcluirConta dialogoExcluir;

    private void atualizarTabela() {
        modelo.setRowCount(0);

        for (Conta contas : gerenciarContas.mostrarContas()) {
            modelo.addRow(new Object[] {
                    contas.mostrarNome(),
                    String.format("%.2f", contas.mostrarSaldo())
            });
        }
    }

    public PainelContas(JFrame janela, GerenciarContas gerenciarContas) {
        this.janela = janela;
        this.gerenciarContas = gerenciarContas;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        dialogoNovaConta = new DialogoNovaConta(janela, gerenciarContas);
        dialogoExcluir = new DialogoExcluirConta(janela, gerenciarContas);

        JLabel titulo = new JLabel("Contas");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        add(titulo, BorderLayout.NORTH);

        modelo = new DefaultTableModel(new Object[][] {},
                new String[] { "Nome da Conta", "Saldo (R$)" }) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tabela = new JTable(modelo);
        tabela.setRowHeight(26);

        painelTotal = new JPanel(new BorderLayout());
        painelTotal.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JLabel lblTexto = new JLabel("Saldo Total:");
        lblSaldoTotal = new JLabel("");
        lblTexto.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblSaldoTotal.setFont(new Font("SansSerif", Font.BOLD, 15));
        painelTotal.add(lblTexto, BorderLayout.WEST);
        painelTotal.add(lblSaldoTotal, BorderLayout.EAST);
        painelTotal.setVisible(false); // TODO: chame setVisible(true) quando quiser mostrar

        JPanel centro = new JPanel(new BorderLayout());
        centro.add(new JScrollPane(tabela), BorderLayout.CENTER);
        centro.add(painelTotal, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        btnNovaConta = new JButton("Nova Conta");
        btnExcluir = new JButton("Excluir");

        atualizarTabela();

        btnNovaConta.addActionListener(e -> {
            dialogoNovaConta.setVisible(true);

            atualizarTabela();
        });

        btnExcluir.addActionListener(e -> {
            if (gerenciarContas.mostrarContas().isEmpty()) {
                Toolkit.getDefaultToolkit().beep();
                JOptionPane.showMessageDialog(janela, "Não há contas para excluir!",
                        "Erro", JOptionPane.ERROR_MESSAGE);
            } else {
                dialogoExcluir.atualizarContas();
                dialogoExcluir.setVisible(true);

                atualizarTabela();
            }
        });

        // TODO: btnNovaConta -> abrir dialogoNovaConta
        // TODO: btnExcluir -> abrir dialogoExcluir

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        botoes.add(btnNovaConta);
        botoes.add(btnExcluir);
        add(botoes, BorderLayout.SOUTH);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                atualizarTabela();
            }
        });
    }
}