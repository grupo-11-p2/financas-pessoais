import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.*;

public class PainelRelatorio extends JPanel {

    private static final String[] MESES = {
            "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
            "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
    };
    private static final Object TODAS_AS_CONTAS = new Object();

    private final GerenciarContas gerenciarContas;
    private final NumberFormat formatoMoeda =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));
    private List<Conta> contas = new ArrayList<>();

    private JComboBox<String> cmbMes;
    private JComboBox<String> cmbAno;
    private JComboBox<Object> cmbConta;
    private JButton btnGerar;

    private JLabel lblReceitas;
    private JLabel lblDespesas;
    private JLabel lblSaldo;

    public PainelRelatorio(GerenciarContas gerenciarContas) {
        this.gerenciarContas = gerenciarContas;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Relatório Mensal");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));

        cmbMes = new JComboBox<>(MESES);
        cmbMes.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        cmbAno = new JComboBox<>();
        cmbConta = new JComboBox<>();
        cmbConta.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> lista, Object valor, int indice,
                    boolean selecionado, boolean foco) {
                super.getListCellRendererComponent(lista, valor, indice, selecionado, foco);
                setText(valor instanceof Conta ? ((Conta) valor).mostrarNome() : "Todas");
                return this;
            }
        });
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

        lblReceitas = criarValor(formatoMoeda.format(0), new Color(0, 130, 0));
        lblDespesas = criarValor(formatoMoeda.format(0), Color.RED);
        lblSaldo = criarValor(formatoMoeda.format(0), new Color(0, 130, 0));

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

        btnGerar.addActionListener(e -> gerarRelatorio());
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                gerarRelatorio();
            }
        });
        gerarRelatorio();
    }

    private void gerarRelatorio() {
        String contaAnterior = cmbConta.getSelectedItem() instanceof Conta
                ? ((Conta) cmbConta.getSelectedItem()).mostrarNome()
                : null;
        String anoAnterior = (String) cmbAno.getSelectedItem();

        contas = gerenciarContas.mostrarContas();
        atualizarFiltros(contaAnterior, anoAnterior);

        int mes = cmbMes.getSelectedIndex() + 1;
        int ano = Integer.parseInt((String) cmbAno.getSelectedItem());
        Relatorio relatorio = new Relatorio(criarExtratoSelecionado());
        Extrato transacoesDoMes = relatorio.mostrarExtratoTotal(mes, ano);
        Object contaSelecionada = cmbConta.getSelectedItem();
        Conta conta = contaSelecionada instanceof Conta ? (Conta) contaSelecionada : null;

        double receitas = relatorio.calcularTotalPorTipo(transacoesDoMes, "Receita", conta);
        double despesas = relatorio.calcularTotalPorTipo(transacoesDoMes, "Despesa", conta);
        double saldo = receitas - despesas;

        lblReceitas.setText(formatoMoeda.format(receitas));
        lblDespesas.setText(formatoMoeda.format(despesas));
        lblSaldo.setText(formatoMoeda.format(saldo));
        lblSaldo.setForeground(saldo < 0 ? Color.RED : new Color(0, 130, 0));
    }

    private void atualizarFiltros(String contaAnterior, String anoAnterior) {
        cmbConta.removeAllItems();
        cmbConta.addItem(TODAS_AS_CONTAS);
        for (Conta conta : contas) {
            cmbConta.addItem(conta);
            if (contaAnterior != null && contaAnterior.equalsIgnoreCase(conta.mostrarNome())) {
                cmbConta.setSelectedItem(conta);
            }
        }
        if (contaAnterior == null) {
            cmbConta.setSelectedItem(TODAS_AS_CONTAS);
        }

        TreeSet<Integer> anos = new TreeSet<>(Comparator.reverseOrder());
        anos.add(LocalDate.now().getYear());
        for (Conta conta : contas) {
            for (Transacao transacao : conta.puxarExtrato().puxarListaTransacao()) {
                if (transacao.puxarData() != null) {
                    anos.add(transacao.puxarAno());
                }
            }
        }

        cmbAno.removeAllItems();
        for (Integer ano : anos) {
            cmbAno.addItem(String.valueOf(ano));
        }
        if (anoAnterior != null) {
            cmbAno.setSelectedItem(anoAnterior);
        }
    }

    private Extrato criarExtratoSelecionado() {
        Extrato extrato = new Extrato();
        Object contaSelecionada = cmbConta.getSelectedItem();

        if (contaSelecionada instanceof Conta) {
            adicionarTransacoes(extrato, (Conta) contaSelecionada);
        } else {
            for (Conta conta : contas) {
                adicionarTransacoes(extrato, conta);
            }
        }
        return extrato;
    }

    private void adicionarTransacoes(Extrato extrato, Conta conta) {
        for (Transacao transacao : conta.puxarExtrato().puxarListaTransacao()) {
            extrato.aplicarExtrato(transacao);
        }
    }

    private JLabel criarRotulo(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        rotulo.setOpaque(true);
        rotulo.setBackground(Color.WHITE);
        rotulo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return rotulo;
    }

    private JLabel criarValor(String texto, Color cor) {
        JLabel valor = new JLabel(texto, SwingConstants.RIGHT);
        valor.setFont(new Font("SansSerif", Font.BOLD, 18));
        valor.setForeground(cor);
        valor.setOpaque(true);
        valor.setBackground(Color.WHITE);
        valor.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return valor;
    }
}