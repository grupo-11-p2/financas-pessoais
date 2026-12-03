import javax.swing.*;
import java.awt.*;

public class DialogoNovaConta extends JDialog {

    private JTextField txtNomeConta;
    private JButton btnCriar;
    private JButton btnCancelar;

    public DialogoNovaConta(Frame dono, GerenciarContas gerenciarContas) {
        super(dono, "Nova Conta", true);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        form.add(new JLabel("Nome da Conta:"));
        txtNomeConta = new JTextField(18);
        form.add(txtNomeConta);

        btnCancelar = new JButton("Cancelar");
        btnCriar = new JButton("Criar");

        btnCancelar.addActionListener(e -> {
            this.dispose();
        });

        btnCriar.addActionListener(e -> {
            if (txtNomeConta.getText().isEmpty() || txtNomeConta.getText().length() < 4) {
                Toolkit.getDefaultToolkit().beep();
                JOptionPane.showMessageDialog(this, "O nome da conta esta vazio ou possui menos de 4 caracteres",
                        "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean ContaCriada = gerenciarContas.criarConta(txtNomeConta.getText());

            if (ContaCriada) {
                txtNomeConta.setText("");
                this.dispose();
            } else {
                Toolkit.getDefaultToolkit().beep();
                JOptionPane.showMessageDialog(this, "Nome de conta já existente!",
                        "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btnCancelar);
        botoes.add(btnCriar);

        add(form, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(dono);
    }

    public JTextField getTxtNomeConta() {
        return txtNomeConta;
    }

    public JButton getBtnCriar() {
        return btnCriar;
    }

    public JButton getBtnCancelar() {
        return btnCancelar;
    }
}