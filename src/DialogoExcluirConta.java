import javax.swing.*;
import java.awt.*;

public class DialogoExcluirConta extends JDialog {

    private JComboBox<String> comboContas;
    private JButton btnExcluir;
    private JButton btnCancelar;

    public DialogoExcluirConta(Frame dono) {
        super(dono, "Excluir Conta", true);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        form.add(new JLabel("Selecione a conta:"));
        comboContas = new JComboBox<>();   // começa vazio
        comboContas.setPreferredSize(new Dimension(180, 25));
        form.add(comboContas);

        btnCancelar = new JButton("Cancelar");
        btnExcluir = new JButton("Excluir");

        // TODO: btnCancelar -> fechar o popup
        // TODO: btnExcluir  -> excluir a conta selecionada e fechar o popup

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btnCancelar);
        botoes.add(btnExcluir);

        add(form, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);
        pack();
    }

    public JComboBox<String> getComboContas() { return comboContas; }
    public JButton getBtnExcluir() { return btnExcluir; }
    public JButton getBtnCancelar() { return btnCancelar; }
}