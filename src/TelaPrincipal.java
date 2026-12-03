import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.FileNotFoundException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class TelaPrincipal extends JFrame {
    private static final Logger LOGGER = Logger.getLogger(TelaPrincipal.class.getName());

    private final GerenciarContas gerenciarContas = new GerenciarContas();
    // Área onde as telas aparecem (CardLayout já montado para você usar)
    private final CardLayout cards = new CardLayout();
    private final JPanel conteudo = new JPanel(cards);

    // Botões do menu lateral
    private JButton btnContas;
    private JButton btnLancamento;
    private JButton btnExtrato;
    private JButton btnRelatorio;
    private JButton btnCategorias;

    public TelaPrincipal() {
        super("Finanças Pessoais");
        try {
            gerenciarContas.recuperarDados();
        } catch (ExcecoesFinanceiras.ArquivoDadosException e) {
            System.out.println(e.getMessage());
            if (!(e.getCause() instanceof FileNotFoundException)) {
                return;
            }
        }
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(800, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int opcao = JOptionPane.showConfirmDialog(
                        TelaPrincipal.this,
                        "Deseja salvar os dados antes de sair?",
                        "Salvar e sair",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);

                if (opcao == JOptionPane.YES_OPTION) {
                    try {
                        gerenciarContas.iniciarSalvamento();
                    } catch (ExcecoesFinanceiras.ArquivoDadosException ex) {
                        JOptionPane.showMessageDialog(
                                TelaPrincipal.this,
                                "Não foi possível salvar os dados: " + ex.getMessage(),
                                "Erro ao salvar",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    dispose();
                    System.exit(0);
                } else if (opcao == JOptionPane.NO_OPTION) {
                    dispose();
                    System.exit(0);
                }
                // X do popup: a janela continua aberta
            }
        });

        // Telas registradas no CardLayout
        conteudo.add(new PainelContas(this, gerenciarContas), "Contas");
        conteudo.add(new PainelLancamento(this, gerenciarContas), "Lançamento");
        conteudo.add(new PainelExtrato(this, gerenciarContas), "Extrato");
        conteudo.add(new PainelRelatorio(gerenciarContas), "Relatório");
        conteudo.add(new PainelCategorias(this, gerenciarContas), "Categorias");

        // Menu lateral
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(new Color(240, 244, 250));
        menu.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        menu.setPreferredSize(new Dimension(160, 0));

        btnContas = criarBotaoMenu("Contas");
        btnLancamento = criarBotaoMenu("Lançamento");
        btnExtrato = criarBotaoMenu("Extrato");
        btnRelatorio = criarBotaoMenu("Relatório");
        btnCategorias = criarBotaoMenu("Categorias");

        menu.add(btnContas);
        menu.add(Box.createVerticalStrut(8));
        menu.add(btnLancamento);
        menu.add(Box.createVerticalStrut(8));
        menu.add(btnExtrato);
        menu.add(Box.createVerticalStrut(8));
        menu.add(btnRelatorio);
        menu.add(Box.createVerticalStrut(8));
        menu.add(btnCategorias);

        btnContas.addActionListener(e -> cards.show(conteudo, "Contas"));
        btnLancamento.addActionListener(e -> cards.show(conteudo, "Lançamento"));
        btnExtrato.addActionListener(e -> cards.show(conteudo, "Extrato"));
        btnRelatorio.addActionListener(e -> cards.show(conteudo, "Relatório"));
        btnCategorias.addActionListener(e -> cards.show(conteudo, "Categorias"));

        add(menu, BorderLayout.WEST);
        add(conteudo, BorderLayout.CENTER);
    }

    private JButton criarBotaoMenu(String texto) {
        JButton b = new JButton(texto);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFocusPainted(false);
        return b;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException
                 | IllegalAccessException | UnsupportedLookAndFeelException ex) {
            LOGGER.log(Level.WARNING,
                    "Não foi possível configurar a aparência padrão da interface.", ex);
        }
        SwingUtilities.invokeLater(() -> new TelaPrincipal().setVisible(true));
    }
}