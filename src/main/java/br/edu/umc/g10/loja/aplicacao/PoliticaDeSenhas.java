package br.edu.umc.g10.loja.aplicacao;

import br.edu.umc.g10.loja.dominio.compartilhado.Regras;

/** Regras para uma senha nova: confirmação igual e tamanho aceito pelo BCrypt (até 72 caracteres). */
final class PoliticaDeSenhas {

    static final int TAMANHO_MINIMO = 8;
    static final int TAMANHO_MAXIMO = 72;

    private PoliticaDeSenhas() {
    }

    static void validar(String senha, String confirmacao) {
        Regras.obrigatorio(senha, "a senha");
        Regras.exigir(senha.equals(confirmacao), "A confirmação não confere com a senha.");
        Regras.exigir(senha.length() >= TAMANHO_MINIMO, "A senha deve ter pelo menos 8 caracteres.");
        Regras.exigir(senha.length() <= TAMANHO_MAXIMO, "A senha deve ter no máximo 72 caracteres.");
    }
}
