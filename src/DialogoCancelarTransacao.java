import javax.swing.*;
import java.awt.*;

public class DialogoCancelarTransacao extends JDialog {

    private JButton btnSim;
    private JButton btnNao;
    private boolean confirmado;

    public DialogoCancelarTransacao(Frame dono) {
        super(dono, "Cancelar Transação", true);
        setLayout(new BorderLayout(10, 10));

        JLabel msg = new JLabel("Deseja cancelar essa transação?");
        msg.setBorder(BorderFactory.createEmptyBorder(20, 20, 5, 20));

        btnNao = new JButton("Não");
        btnSim = new JButton("Sim");

        btnNao.addActionListener(e -> {
            confirmado = false;
            this.dispose();
        });

        btnSim.addActionListener(e -> {
            confirmado = true;
            this.dispose();
        });

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btnNao);
        botoes.add(btnSim);

        add(msg, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(dono);
    }

    public boolean confirmar() {
        confirmado = false;
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return confirmado;
    }

    public JButton getBtnSim() { return btnSim; }
    public JButton getBtnNao() { return btnNao; }
}