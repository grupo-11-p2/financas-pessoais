import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GerenciarContas {

    private final List<Conta> listaContas = new ArrayList<Conta>();
    private final List<Categoria> categorias = new ArrayList<>();
    private final GerenciarArquivos gerenciarArquivos = new GerenciarArquivos();
    private transient boolean dadosmudados = false;

    public boolean criarConta(String NomeConta) {

        if (!listaContas.isEmpty()) {
            for (int i = 0; i < listaContas.size(); i++) {
                if (NomeConta.equalsIgnoreCase(listaContas.get(i).mostrarNome())) {
                    return false;
                }
            }
        }

        Conta conta = new Conta();
        conta.aplicarNome(NomeConta.trim().toUpperCase());

        listaContas.add(conta);
        dadosmudados = true;

        return true;
    }

    public List<Conta> mostrarContas() {
        return new ArrayList<Conta>(listaContas);
    }

    public List<Categoria> mostrarCategorias() {
        return new ArrayList<>(categorias);
    }

    public boolean criarCategoria(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new ExcecoesFinanceiras.ValorInvalidoException("Informe o nome da categoria.");
        }

        String nomeNormalizado = nome.trim();
        for (Categoria categoria : categorias) {
            if (nomeNormalizado.equalsIgnoreCase(categoria.puxarNome())) {
                return false;
            }
        }

        Categoria categoria = new Categoria();
        String nomeDefinido = categoria.definirNome(nomeNormalizado);
        if (nomeDefinido == null) {
            throw new ExcecoesFinanceiras.ValorInvalidoException(
                    "Informe uma categoria válida com pelo menos 4 letras.");
        }
        categorias.add(categoria);
        dadosmudados = true;
        return true;
    }

    public boolean removerCategoria(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            return false;
        }

        Categoria categoriaEncontrada = null;
        for (Categoria categoria : categorias) {
            if (nome.equalsIgnoreCase(categoria.puxarNome())) {
                categoriaEncontrada = categoria;
                break;
            }
        }
        if (categoriaEncontrada == null) {
            return false;
        }

        for (Conta conta : listaContas) {
            for (Transacao transacao : conta.puxarExtrato().puxarListaTransacao()) {
                Categoria categoriaTransacao = transacao.puxarCategoria();
                if (categoriaTransacao != null
                        && nome.equalsIgnoreCase(categoriaTransacao.puxarNome())) {
                    return false;
                }
            }
        }

        boolean removida = categorias.remove(categoriaEncontrada);
        if (removida) {
            dadosmudados = true;
        }
        return removida;
    }

    public Conta puxarContaPeloNome(String nomeConta) {
        if (nomeConta == null) {
            return null;
        }
        for (Conta conta : listaContas) {
            if (nomeConta.equals(conta.mostrarNome())) {
                return conta;
            }
        }
        return null;
    }

    public boolean removerConta(Conta conta) {
        if (!listaContas.contains(conta)) {
            return false;
        }

        List<Transferencia> transferencias = new ArrayList<>();
        Map<Conta, Double> saldosAposCancelamento = new HashMap<>();
        for (Transacao transacao : conta.puxarExtrato().puxarListaTransacao()) {
            if (!(transacao instanceof Transferencia)) {
                continue;
            }

            Transferencia transferencia = (Transferencia) transacao;
            Conta origem = puxarContaPeloNome(transferencia.puxarNomeConta());
            Conta destino = puxarContaPeloNome(transferencia.puxarNomeContaDestino());
            if (origem == null || destino == null) {
                throw new ExcecoesFinanceiras.ContaNaoEncontradaException(
                        "Não foi possível localizar as contas da transferência.");
            }
            if (origem == destino || (origem != conta && destino != conta)) {
                throw new IllegalStateException(
                        "A transferência possui contas inválidas para a exclusão.");
            }

            double saldoDestino = saldosAposCancelamento.containsKey(destino)
                    ? saldosAposCancelamento.get(destino)
                    : destino.mostrarSaldo();
            if (saldoDestino - transferencia.puxarValor() < 0) {
                throw new ExcecoesFinanceiras.SaldoInsuficienteException(
                        "A conta não pode ser excluída: cancelar a transferência deixaria a conta "
                                + destino.mostrarNome() + " com saldo negativo.");
            }

            saldosAposCancelamento.put(destino, saldoDestino - transferencia.puxarValor());
            double saldoOrigem = saldosAposCancelamento.containsKey(origem)
                    ? saldosAposCancelamento.get(origem)
                    : origem.mostrarSaldo();
            saldosAposCancelamento.put(origem, saldoOrigem + transferencia.puxarValor());
            transferencias.add(transferencia);
        }

        for (Transferencia transferencia : transferencias) {
            Conta origem = puxarContaPeloNome(transferencia.puxarNomeConta());
            Conta destino = puxarContaPeloNome(transferencia.puxarNomeContaDestino());
            transferencia.cancelar(origem, destino);
        }

        boolean removida = listaContas.remove(conta);
        if (removida) {
            dadosmudados = true;
        }
        return removida;
    }

    public void iniciarSalvamento() {
        gerenciarArquivos.salvarDados(listaContas);
        gerenciarArquivos.salvarCategorias(categorias);
    }

    public boolean verificarDados() {
        boolean dadosmodificados = dadosmudados;

        for (int i = 0; i < listaContas.size(); i++) {
            Conta contaselecionada = listaContas.get(i);
            Extrato extrato = contaselecionada.puxarExtrato();

            if (contaselecionada.mostrarDados() || extrato.mostrarDados()) {
                dadosmodificados = true;
            }
        }

        return dadosmodificados;
    }

    public void recuperarDados() {
        List<Conta> contas = gerenciarArquivos.puxarDados();
        List<Categoria> categoriasRecuperadas = gerenciarArquivos.puxarCategorias();
        listaContas.clear();
        listaContas.addAll(contas);
        categorias.clear();
        for (Categoria categoria : categoriasRecuperadas) {
            adicionarCategoriaRecuperada(categoria);
        }
        for (Conta conta : listaContas) {
            for (Transacao transacao : conta.puxarExtrato().puxarListaTransacao()) {
                adicionarCategoriaRecuperada(transacao.puxarCategoria());
            }
        }
        dadosmudados = false;
    }

    private void adicionarCategoriaRecuperada(Categoria categoria) {
        if (categoria == null || categoria.puxarNome() == null
                || categoria.puxarNome().trim().isEmpty()) {
            return;
        }
        categoria.definirNome(categoria.puxarNome());
        for (Categoria existente : categorias) {
            if (existente.puxarNome().equalsIgnoreCase(categoria.puxarNome())) {
                return;
            }
        }
        categorias.add(categoria);
    }
}