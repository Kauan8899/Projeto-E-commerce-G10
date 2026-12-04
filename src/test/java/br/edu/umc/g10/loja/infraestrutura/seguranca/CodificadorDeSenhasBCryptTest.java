package br.edu.umc.g10.loja.infraestrutura.seguranca;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CodificadorDeSenhasBCryptTest {

    private final CodificadorDeSenhasBCrypt codificador =
            new CodificadorDeSenhasBCrypt(new ConfiguracaoDeSenhas().codificadorDeSenhas());

    @Test
    void codificaComBCryptEConfereApenasASenhaCorreta() {
        String senhaCriptografada = codificador.codificar("senhaForte123");

        assertThat(senhaCriptografada).startsWith("{bcrypt}$2a$").doesNotContain("senhaForte123");
        assertThat(codificador.confere("senhaForte123", senhaCriptografada)).isTrue();
        assertThat(codificador.confere("senhaErrada", senhaCriptografada)).isFalse();
    }
}
