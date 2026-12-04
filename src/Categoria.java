import java.util.Locale;

public class Categoria {
    private String nome = null;

    public String definirNome(String texto) {
        if (texto == null || texto.trim().isEmpty() || texto.trim().length() < 4) {
            return null;
        }

        String nomeNormalizado = texto.trim().toUpperCase(Locale.ROOT);
        for (char c : nomeNormalizado.toCharArray()) {
            if (!Character.isLetter(c)) {
                return null;
            }
        }
        nome = nomeNormalizado;
        return nome;
    }

    public String puxarNome() {
        return nome;
    }
}
