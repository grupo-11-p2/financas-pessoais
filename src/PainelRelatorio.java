import javax.swing.*;
import java.awt.*;

public class PainelRelatorio extends JPanel {

    private JComboBox<String> cmbMes;
    private JComboBox<String> cmbAno;
    private JComboBox<String> cmbConta;
    private JButton btnGerar;

    private JLabel lblReceitas;
    private JLabel lblDespesas;
    private JLabel lblSaldo;

    public PainelRelatorio() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Relatório Mensal");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));

        cmbMes = new JComboBox<>(new String[]{"Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
                "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"});
        cmbAno = new JComboBox<>(new String[]{"2026"});
        cmbConta = new JComboBox<>(new String[]{"Todas"});
        btnGerar = new JButton("Gerar");

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filtros.add(new JLabel("Mês:"));
        filtros.add(cmbMes);
        filtros.add(new JLabel("Ano:"));
        filtros.add(cmbAno);
        filtros.add(new JLabel("Conta:"));
        filtros.add(cmbConta);
        filtros.add(btnGerar);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(titulo, BorderLayout.NORTH);
        topo.add(filtros, BorderLayout.CENTER);
        add(topo, BorderLayout.NORTH);

        lblReceitas = criarValor("R$ 0,00", new Color(0, 130, 0));
        lblDespesas = criarValor("R$ 0,00", Color.RED);
        lblSaldo = criarValor("R$ 0,00", new Color(0, 130, 0));

        JPanel resultado = new JPanel(new GridLayout(3, 2, 1, 1));
        resultado.setBackground(Color.LIGHT_GRAY);
        resultado.add(criarRotulo("Total de Receitas:"));
        resultado.add(lblReceitas);
        resultado.add(criarRotulo("Total de Despesas:"));
        resultado.add(lblDespesas);
        resultado.add(criarRotulo("Saldo do Mês:"));
        resultado.add(lblSaldo);

        JPanel centro = new JPanel(new BorderLayout());
        centro.add(resultado, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
    }

    private JLabel criarRotulo(String texto) {
        JLabel a = new JLabel(texto);
        a.setFont(new Font("SansSerif", Font.BOLD, 16));
        a.setOpaque(true);
        a.setBackground(Color.WHITE);
        a.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return a;
    }

    private JLabel criarValor(String texto, Color cor) {
        JLabel b = new JLabel(texto, SwingConstants.RIGHT);
        b.setFont(new Font("SansSerif", Font.BOLD, 18));
        b.setForeground(cor);
        b.setOpaque(true);
        b.setBackground(Color.WHITE);
        b.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return b;
    }
}