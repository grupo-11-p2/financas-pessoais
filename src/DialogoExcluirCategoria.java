import javax.swing.*;
import java.awt.*;

public class DialogoExcluirCategoria extends JDialog {

    private JComboBox<String> comboCategorias;
    private JButton btnExcluir;
    private JButton btnCancelar;
    private final GerenciarContas gerenciarContas;

    public DialogoExcluirCategoria(Frame dono, GerenciarContas gerenciarContas) {
        super(dono, "Excluir Categoria", true);
        this.gerenciarContas = gerenciarContas;
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        form.add(new JLabel("Selecione a categoria:"));
        comboCategorias = new JComboBox<>();
        comboCategorias.setPreferredSize(new Dimension(180, 25));
        form.add(comboCategorias);

        btnCancelar = new JButton("Cancelar");
        btnExcluir = new JButton("Excluir");

        btnCancelar.addActionListener(e -> this.dispose());

        btnExcluir.addActionListener(e -> {
            String nomeCategoria = (String) comboCategorias.getSelectedItem();
            if (nomeCategoria == null) {
                Toolkit.getDefaultToolkit().beep();
                JOptionPane.showMessageDialog(this,
                        "Selecione uma categoria para excluir.",
                        "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!gerenciarContas.removerCategoria(nomeCategoria)) {
                Toolkit.getDefaultToolkit().beep();
                JOptionPane.showMessageDialog(this,
                        "A categoria não pode ser excluída porque está sendo usada em um extrato.",
                        "Categoria em uso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            this.dispose();
            JOptionPane.showMessageDialog(getOwner(),
                    "Categoria excluída com sucesso.",
                    "Categorias", JOptionPane.INFORMATION_MESSAGE);
        });

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btnCancelar);
        botoes.add(btnExcluir);

        add(form, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(dono);
    }

    public void atualizarCategorias() {
        comboCategorias.removeAllItems();
        for (Categoria categoria : gerenciarContas.mostrarCategorias()) {
            comboCategorias.addItem(categoria.puxarNome());
        }
    }

    public JComboBox<String> getComboCategorias() {
        return comboCategorias;
    }

    public JButton getBtnExcluir() {
        return btnExcluir;
    }

    public JButton getBtnCancelar() {
        return btnCancelar;
    }
}
