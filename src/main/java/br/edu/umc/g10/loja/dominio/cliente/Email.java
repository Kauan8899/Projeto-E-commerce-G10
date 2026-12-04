package br.edu.umc.g10.loja.dominio.cliente;

import br.edu.umc.g10.loja.dominio.compartilhado.Regras;
import java.util.Locale;
import java.util.regex.Pattern;

/** Endereço de e-mail validado e normalizado em letras minúsculas. Também é o login do cliente. */
public record Email(String endereco) {

    private static final Pattern FORMATO = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final int LIMITE_DE_CARACTERES = 254;

    public Email {
        endereco = Regras.textoObrigatorio(endereco, "o e-mail", LIMITE_DE_CARACTERES).toLowerCase(Locale.ROOT);
        Regras.exigir(FORMATO.matcher(endereco).matches(), "Informe um e-mail válido.");
    }

    @Override
    public String toString() {
        return endereco;
    }
}
