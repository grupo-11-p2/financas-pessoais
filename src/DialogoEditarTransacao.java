import javax.swing.*;
import java.awt.*;

public class DialogoEditarTransacao extends JDialog {

    private JTextField txtValor;
    private JButton btnSalvar;
    private JButton btnCancelar;
    private boolean confirmado;
    private double valorConfirmado;

    public DialogoEditarTransacao(Frame dono) {
        super(dono, "Editar Transação", true);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(1, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
        form.add(new JLabel("Valor (R$):"));
        txtValor = new JTextField(15);
        form.add(txtValor);

        btnCancelar = new JButton("Cancelar");
        btnSalvar = new JButton("Salvar");

        btnSalvar.addActionListener(e -> {
            String textoValor = txtValor.getText().trim();
            if (textoValor.isEmpty()) {
                exibirErroValor();
                return;
            }

            String valorNormalizado = textoValor.contains(",")
                    ? textoValor.replace(".", "").replace(",", ".")
                    : textoValor;
            try {
                double valor = Double.parseDouble(valorNormalizado);
                if (!Double.isFinite(valor) || valor <= 0) {
                    exibirErroValor();
                    return;
                }
                valorConfirmado = valor;
            } catch (NumberFormatException erro) {
                exibirErroValor();
                return;
            }

            confirmado = true;
            dispose();
        });

        btnCancelar.addActionListener(e -> {
            confirmado = false;
            this.dispose();
        });

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btnCancelar);
        botoes.add(btnSalvar);

        add(form, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(dono);
    }

    public Double confirmar() {
        confirmado = false;
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return confirmado ? valorConfirmado : null;
    }

    private void exibirErroValor() {
        Toolkit.getDefaultToolkit().beep();
        JOptionPane.showMessageDialog(this,
                "Informe um valor numérico maior que zero.",
                "Valor inválido", JOptionPane.ERROR_MESSAGE);
    }

    public JTextField getTxtValor() {
        return txtValor;
    }

    public JButton getBtnSalvar() {
        return btnSalvar;
    }

    public JButton getBtnCancelar() {
        return btnCancelar;
    }
}