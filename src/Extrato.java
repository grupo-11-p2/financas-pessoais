import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Extrato {
    private final List<Transacao> listaTransacao = new ArrayList<>();
    private transient boolean dadosmudados = false;

    public void aplicarExtrato(Transacao transacao) {
        if (transacao == null) {
            throw new IllegalArgumentException("A transação não pode ser nula.");
        }
        listaTransacao.add(transacao);
        dadosmudados = true;
    }

    public void deletarExtrato(int idExistente) {
        for (int i = 0; i < listaTransacao.size(); i++) {
            if (listaTransacao.get(i).puxarId() == idExistente) {
                listaTransacao.remove(i);
                dadosmudados = true;
                return;
            }
        }
    }

    public List<Transacao> puxarListaTransacao() {
        return new ArrayList<>(listaTransacao);
    }

    public List<Transacao> filtrarPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        if (dataInicio == null || dataFim == null) {
            throw new IllegalArgumentException("Informe as datas inicial e final.");
        }
        if (dataInicio.isAfter(dataFim)) {
            throw new IllegalArgumentException("A data inicial não pode ser posterior à data final.");
        }

        List<Transacao> resultado = new ArrayList<>();
        for (Transacao transacao : listaTransacao) {
            LocalDate dataTransacao = transacao.puxarData();
            if (dataTransacao == null) {
                continue;
            }

            boolean dentroDoPeriodo = !dataTransacao.isBefore(dataInicio)
                    && !dataTransacao.isAfter(dataFim);
            if (dentroDoPeriodo) {
                resultado.add(transacao);
            }
        }
        return resultado;
    }

    public void exibir(Conta conta) {
        if (conta == null) {
            throw new IllegalArgumentException("A conta não pode ser nula.");
        }

        System.out.println("\nExtrato da conta " + conta.mostrarNome());
        imprimirTransacoes();
        System.out.printf("Saldo atual: R$ %.2f%n", conta.mostrarSaldo());
    }

    public List<Transacao> exibirTransacoes() {
        return puxarListaTransacao();
    }

    public void imprimirTransacoes() {
        if (listaTransacao.isEmpty()) {
            System.out.println("Nenhuma transação encontrada.\n");
            return;
        }

        System.out.println("\n");
        for (Transacao transacao : listaTransacao) {
            int id = transacao.puxarId();
            LocalDate data = transacao.puxarData();
            String tipo = transacao.puxarTipo();
            double valor = transacao.puxarValor();
            String descricao = transacao.puxarDescricao();
            String nomeCategoria = transacao.puxarCategoria() == null
                    ? "Sem categoria"
                    : transacao.puxarCategoria().puxarNome();
            System.out.printf("ID: %d | %s | %s | R$ %.2f | %s | Categoria: %s%n",
                    id, data, tipo, valor, descricao, nomeCategoria);
        }
    }

    public boolean verificarId(int numero) {
        for (int i = 0; i < listaTransacao.size(); i++) {
            int idselecionado = listaTransacao.get(i).puxarId();

            if (numero == idselecionado) {
                return true;
            }
        }

        return false;
    }

    public Transacao buscarPorId(int id) {
        for (Transacao transacao : listaTransacao) {
            if (transacao.puxarId() == id) {
                return transacao;
            }
        }
        return null;
    }

    public boolean mostrarDados() {
        return dadosmudados;
    }
}
