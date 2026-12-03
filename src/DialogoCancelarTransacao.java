import javax.swing.*;
import java.awt.*;

public class DialogoCancelarTransacao extends JDialog {

    private JButton btnSim;
    private JButton btnNao;

    public DialogoCancelarTransacao(Frame dono) {
        super(dono, "Cancelar Transação", true);
        setLayout(new BorderLayout(10, 10));

        JLabel msg = new JLabel("Deseja cancelar a transação selecionada?");
        msg.setBorder(BorderFactory.createEmptyBorder(20, 20, 5, 20));

        btnNao = new JButton("Não");
        btnSim = new JButton("Sim");

        // TODO: btnNao -> fechar o popup
        // TODO: btnSim -> cancelar a transação e fechar o popup

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btnNao);
        botoes.add(btnSim);

        add(msg, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(dono);
    }

    public JButton getBtnSim() { return btnSim; }
    public JButton getBtnNao() { return btnNao; }
}