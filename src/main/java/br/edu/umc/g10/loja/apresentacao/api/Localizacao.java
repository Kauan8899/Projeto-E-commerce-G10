package br.edu.umc.g10.loja.apresentacao.api;

import java.net.URI;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** Monta o cabeçalho {@code Location} das respostas 201: a URL da requisição atual seguida do id criado. */
final class Localizacao {

    private Localizacao() {
    }

    static URI doNovoRecurso(String id) {
        return ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
    }
}
