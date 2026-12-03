import javax.swing.*;
import java.awt.*;

public class DialogoExcluirConta extends JDialog {

    private JComboBox<String> comboContas;
    private JButton btnExcluir;
    private JButton btnCancelar;
    private final GerenciarContas gerenciarContas;

    public void atualizarContas() {
        comboContas.removeAllItems();

        for (Conta conta : gerenciarContas.mostrarContas()) {
            comboContas.addItem(conta.mostrarNome());
        }
    }

    public DialogoExcluirConta(Frame dono, GerenciarContas gerenciarContas) {
        super(dono, "Excluir Conta", true);
        this.gerenciarContas = gerenciarContas;
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        form.add(new JLabel("Selecione a conta:"));
        comboContas = new JComboBox<>(); // começa vazio
        comboContas.setPreferredSize(new Dimension(180, 25));
        form.add(comboContas);

        btnCancelar = new JButton("Cancelar");
        btnExcluir = new JButton("Excluir");

        // TODO: btnCancelar -> fechar o popup
        // TODO: btnExcluir -> excluir a conta selecionada e fechar o popup

        atualizarContas();

        btnCancelar.addActionListener(e -> {
            this.dispose();
        });

        btnExcluir.addActionListener(e -> {
            String nome = (String) comboContas.getSelectedItem();

            if (nome != null) {
                gerenciarContas.removerConta(gerenciarContas.puxarContaPeloNome(nome));
                this.dispose();
            }
        });

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btnCancelar);
        botoes.add(btnExcluir);

        add(form, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(dono);
    }

    public JComboBox<String> getComboContas() {
        return comboContas;
    }

    public JButton getBtnExcluir() {
        return btnExcluir;
    }

    public JButton getBtnCancelar() {
        return btnCancelar;
    }
}