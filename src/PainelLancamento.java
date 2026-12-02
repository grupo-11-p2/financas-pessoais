import javax.swing.*;
import java.awt.*;

public class PainelLancamento extends JPanel {

    private JComboBox<String> cmbTipo;
    private JTextField txtValor;
    private JTextField txtData;
    private JComboBox<String> cmbCategoria;
    private JTextField txtDescricao;
    private JComboBox<String> cmbOrigem;
    private JComboBox<String> cmbDestino;
    private JButton btnLimpar;
    private JButton btnRegistrar;

    private DialogoRegistrar dialogoRegistrar;

    public PainelLancamento(JFrame janela) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        dialogoRegistrar = new DialogoRegistrar(janela);

        JLabel titulo = new JLabel("Novo Lançamento");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        add(titulo, BorderLayout.NORTH);

        cmbTipo = new JComboBox<>(new String[]{"Receita", "Despesa", "Transferência"});
        txtValor = new JTextField(20);
        txtData = new JTextField(20);
        cmbCategoria = new JComboBox<>(new String[]{"Selecione..."});
        txtDescricao = new JTextField(20);
        cmbOrigem = new JComboBox<>(new String[]{"Selecione a conta..."});
        cmbDestino = new JComboBox<>(new String[]{"Selecione a conta..."});

        String[] rotulos = {"Tipo:", "Valor (R$):", "Data:", "Categoria:", "Descrição:",
                "Conta de Origem:", "Conta de Destino:"};
        JComponent[] campos = {cmbTipo, txtValor, txtData, cmbCategoria, txtDescricao, cmbOrigem, cmbDestino};

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < rotulos.length; i++) {
            g.gridy = i;
            g.gridx = 0;
            g.fill = GridBagConstraints.NONE;
            g.weightx = 0;
            form.add(new JLabel(rotulos[i]), g);
            g.gridx = 1;
            g.fill = GridBagConstraints.HORIZONTAL;
            g.weightx = 1;
            form.add(campos[i], g);
        }

        JLabel info = new JLabel("Para transferências, selecione a conta de origem e destino.");
        info.setOpaque(true);
        info.setBackground(new Color(232, 240, 252));
        info.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        g.gridy = rotulos.length;
        g.gridx = 0;
        g.gridwidth = 2;
        form.add(info, g);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(form, BorderLayout.NORTH);
        add(topo, BorderLayout.CENTER);

        btnLimpar = new JButton("Limpar");
        btnRegistrar = new JButton("Registrar");

        // TODO: btnLimpar    -> limpar os campos
        // TODO: btnRegistrar -> abrir dialogoRegistrar

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        botoes.add(btnLimpar);
        botoes.add(btnRegistrar);
        add(botoes, BorderLayout.SOUTH);
    }
}