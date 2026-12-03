import javax.swing.*;
import java.awt.*;

public class DialogoEditarTransacao extends JDialog {

    private JTextField txtDescricao;
    private JTextField txtValor;
    private JButton btnSalvar;
    private JButton btnCancelar;

    public DialogoEditarTransacao(Frame dono) {
        super(dono, "Editar Transação", true);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
        form.add(new JLabel("Descrição:"));
        txtDescricao = new JTextField(15);
        form.add(txtDescricao);
        form.add(new JLabel("Valor (R$):"));
        txtValor = new JTextField(15);
        form.add(txtValor);

        btnCancelar = new JButton("Cancelar");
        btnSalvar = new JButton("Salvar");

        // TODO: btnCancelar -> fechar o popup
        // TODO: btnSalvar   -> editar a transação e fechar o popup

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btnCancelar);
        botoes.add(btnSalvar);

        add(form, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(dono);
    }

    public JTextField getTxtDescricao() { return txtDescricao; }
    public JTextField getTxtValor() { return txtValor; }
    public JButton getBtnSalvar() { return btnSalvar; }
    public JButton getBtnCancelar() { return btnCancelar; }
}