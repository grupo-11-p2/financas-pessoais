import javax.swing.*;
import java.awt.*;

public class DialogoRegistrar extends JDialog {

    private JLabel lblMensagem;
    private JButton btnOk;

    public DialogoRegistrar(Frame dono) {
        super(dono, "Registrar", true);
        setLayout(new BorderLayout(10, 10));

        lblMensagem = new JLabel("Lançamento registrado!");
        lblMensagem.setBorder(BorderFactory.createEmptyBorder(20, 30, 5, 30));

        btnOk = new JButton("OK");
        btnOk.addActionListener(e -> dispose());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER));
        botoes.add(btnOk);

        add(lblMensagem, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(dono);
    }

    public void setMensagem(String texto) {
        lblMensagem.setText(texto);
        pack();
        setLocationRelativeTo(getOwner());
    }

    public JButton getBtnOk() { return btnOk; }
}