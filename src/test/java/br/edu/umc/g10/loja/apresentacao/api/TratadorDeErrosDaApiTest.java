package br.edu.umc.g10.loja.apresentacao.api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;

class TratadorDeErrosDaApiTest {

    @Test
    void chaveDuplicadaNoMongoViraConflito() {
        ProblemDetail problema = new TratadorDeErrosDaApi().chaveDuplicada();

        assertThat(problema.getStatus()).isEqualTo(409);
        assertThat(problema.getTitle()).isEqualTo("Dado duplicado");
        assertThat(problema.getDetail()).isEqualTo("Já existe um registro com estes dados.");
    }
}
