import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class PainelCategorias extends JPanel {

    private final JFrame janela;
    private final GerenciarContas gerenciarContas;
    private final JTextField txtNomeCategoria;
    private final DefaultListModel<String> modeloCategorias;
    private final DialogoExcluirCategoria dialogoExcluirCategoria;

    public PainelCategorias(JFrame janela, GerenciarContas gerenciarContas) {
        this.janela = janela;
        this.gerenciarContas = gerenciarContas;
        dialogoExcluirCategoria = new DialogoExcluirCategoria(janela, gerenciarContas);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Categorias");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        add(titulo, BorderLayout.NORTH);

        txtNomeCategoria = new JTextField(20);
        JButton btnSalvar = new JButton("Salvar");
        JButton btnExcluir = new JButton("Excluir");
        JPanel formulario = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        formulario.add(new JLabel("Nome da Categoria:"));
        formulario.add(txtNomeCategoria);
        formulario.add(btnSalvar);
        formulario.add(btnExcluir);

        modeloCategorias = new DefaultListModel<>();
        JList<String> listaCategorias = new JList<>(modeloCategorias);
        JScrollPane scrollCategorias = new JScrollPane(listaCategorias);
        scrollCategorias.setBorder(BorderFactory.createTitledBorder("Categorias cadastradas"));

        JPanel conteudo = new JPanel(new BorderLayout(10, 10));
        conteudo.add(formulario, BorderLayout.NORTH);
        conteudo.add(scrollCategorias, BorderLayout.CENTER);
        add(conteudo, BorderLayout.CENTER);

        btnSalvar.addActionListener(e -> salvarCategoria());
        btnExcluir.addActionListener(e -> abrirDialogoExcluir());

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                atualizarLista();
            }
        });
        atualizarLista();
    }

    private void salvarCategoria() {
        try {
            if (!gerenciarContas.criarCategoria(txtNomeCategoria.getText())) {
                JOptionPane.showMessageDialog(janela,
                        "Já existe uma categoria com esse nome.",
                        "Categoria duplicada", JOptionPane.WARNING_MESSAGE);
                txtNomeCategoria.requestFocusInWindow();
                return;
            }

            txtNomeCategoria.setText("");
            atualizarLista();
            JOptionPane.showMessageDialog(janela,
                    "Categoria criada com sucesso.",
                    "Categorias", JOptionPane.INFORMATION_MESSAGE);
            txtNomeCategoria.requestFocusInWindow();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(janela, e.getMessage(),
                    "Nome inválido", JOptionPane.ERROR_MESSAGE);
            txtNomeCategoria.requestFocusInWindow();
        }
    }

    private void atualizarLista() {
        modeloCategorias.clear();
        for (Categoria categoria : gerenciarContas.mostrarCategorias()) {
            modeloCategorias.addElement(categoria.puxarNome());
        }
    }

    private void abrirDialogoExcluir() {
        if (gerenciarContas.mostrarCategorias().isEmpty()) {
            Toolkit.getDefaultToolkit().beep();
            JOptionPane.showMessageDialog(janela, "Não há categorias para excluir!",
                    "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        dialogoExcluirCategoria.atualizarCategorias();
        dialogoExcluirCategoria.setVisible(true);
        atualizarLista();
    }
}
