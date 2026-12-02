import javax.swing.*;
import java.awt.*;

public class DialogoNovaConta extends JDialog {

    private JTextField txtNomeConta;
    private JButton btnCriar;
    private JButton btnCancelar;

    public DialogoNovaConta(Frame dono) {
        super(dono, "Nova Conta", true);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        form.add(new JLabel("Nome da Conta:"));
        txtNomeConta = new JTextField(18);
        form.add(txtNomeConta);

        btnCancelar = new JButton("Cancelar");
        btnCriar = new JButton("Criar");

        // TODO: btnCancelar -> fechar o popup
        // TODO: btnCriar    -> criar a conta e fechar o popup

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btnCancelar);
        botoes.add(btnCriar);

        add(form, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);
        pack();
    }

    public JTextField getTxtNomeConta() { return txtNomeConta; }
    public JButton getBtnCriar() { return btnCriar; }
    public JButton getBtnCancelar() { return btnCancelar; }
}