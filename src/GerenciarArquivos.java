
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

class LocalDateAdapter implements JsonSerializer<LocalDate>, JsonDeserializer<LocalDate> {

    @Override
    public JsonElement serialize(LocalDate data, Type tipo, JsonSerializationContext contexto) {
        return new JsonPrimitive(data.toString());
    }

    @Override
    public LocalDate deserialize(JsonElement json, Type tipo, JsonDeserializationContext contexto) {
        return LocalDate.parse(json.getAsString());
    }
}


public class GerenciarArquivos {
    private static final Type TIPO_CATEGORIAS = new TypeToken<List<Categoria>>() {}.getType();

    private static final JsonDeserializer<Transacao> ADAPTADOR_TRANSACAO =
            (json, tipo, contexto) -> {

                JsonObject objeto = json.getAsJsonObject();
                JsonElement campoTipo = objeto.get("tipo");

                if (campoTipo == null || campoTipo.isJsonNull()) {
                    throw new JsonParseException("Transação sem o campo 'tipo'.");
                }

                switch (campoTipo.getAsString()) {

                    case "Receita":
                        return contexto.deserialize(json, Receita.class);

                    case "Despesa":
                        return contexto.deserialize(json, Despesa.class);

                    case "Transferencia":
                        return contexto.deserialize(json, Transferencia.class);

                    default:
                        throw new JsonParseException(
                                "Tipo de transação desconhecido: " + campoTipo.getAsString());
                }
            };

    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
            .registerTypeAdapter(Transacao.class, ADAPTADOR_TRANSACAO)
            .create();

    public void salvarDados(List<Conta> listaContas) {

        try (FileWriter escritor = new FileWriter("Arquivo.json")) {

            gson.toJson(listaContas, escritor);

        } catch (IOException e) {
            throw new ExcecoesFinanceiras.ArquivoDadosException(
                    "Não foi possível salvar os dados das contas.", e);
        } catch (JsonIOException e) {
            throw new ExcecoesFinanceiras.ArquivoDadosException(
                    "Não foi possível salvar os dados das contas.", e);
        }
    }

    public List<Conta> puxarDados() {

        try (FileReader leitor = new FileReader("Arquivo.json")) {

            Type tipo = new TypeToken<List<Conta>>() {}.getType();

            List<Conta> contas = gson.fromJson(leitor, tipo);

            if (contas == null) {
                throw new ExcecoesFinanceiras.ArquivoDadosException(
                        "ArquivoDadosException: o arquivo não existe, está estragado ou tem formato errado.");
            }
            return contas;

        } catch (FileNotFoundException e) {
            throw new ExcecoesFinanceiras.ArquivoDadosException(
                    "ArquivoDadosException: o arquivo não existe, está estragado ou tem formato errado.", e);
        } catch (IOException e) {
            throw new ExcecoesFinanceiras.ArquivoDadosException(
                    "ArquivoDadosException: o arquivo não existe, está estragado ou tem formato errado.", e);
        } catch (JsonParseException e) {
            throw new ExcecoesFinanceiras.ArquivoDadosException(
                    "ArquivoDadosException: o arquivo não existe, está estragado ou tem formato errado.", e);
        } catch (DateTimeParseException e) {
            throw new ExcecoesFinanceiras.ArquivoDadosException(
                    "ArquivoDadosException: o arquivo não existe, está estragado ou tem formato errado.", e);
        }
    }

    public void salvarCategorias(List<Categoria> categorias) {
        try (FileWriter escritor = new FileWriter("Categorias.json")) {
            gson.toJson(categorias, escritor);
        } catch (IOException e) {
            throw new ExcecoesFinanceiras.ArquivoDadosException(
                    "Não foi possível salvar as categorias.", e);
        } catch (JsonIOException e) {
            throw new ExcecoesFinanceiras.ArquivoDadosException(
                    "Não foi possível salvar as categorias.", e);
        }
    }

    public List<Categoria> puxarCategorias() {
        try (FileReader leitor = new FileReader("Categorias.json")) {
            List<Categoria> categorias = gson.fromJson(leitor, TIPO_CATEGORIAS);
            if (categorias == null) {
                throw new ExcecoesFinanceiras.ArquivoDadosException(
                        "ArquivoDadosException: o arquivo de categorias está vazio ou tem formato errado.");
            }
            return categorias;
        } catch (FileNotFoundException e) {
            return new ArrayList<>();
        } catch (IOException e) {
            throw new ExcecoesFinanceiras.ArquivoDadosException(
                    "ArquivoDadosException: não foi possível recuperar as categorias.", e);
        } catch (JsonParseException e) {
            throw new ExcecoesFinanceiras.ArquivoDadosException(
                    "ArquivoDadosException: não foi possível recuperar as categorias.", e);
        }
    }
}
