package br.edu.umc.g10.loja.infraestrutura.seguranca;

import br.edu.umc.g10.loja.aplicacao.CodificadorDeSenhas;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Adaptador da porta {@link CodificadorDeSenhas} que usa o {@link PasswordEncoder} do Spring Security. */
@Component
public class CodificadorDeSenhasBCrypt implements CodificadorDeSenhas {

    private final PasswordEncoder codificador;

    public CodificadorDeSenhasBCrypt(PasswordEncoder codificador) {
        this.codificador = codificador;
    }

    @Override
    public String codificar(String senhaAberta) {
        return codificador.encode(senhaAberta);
    }

    @Override
    public boolean confere(String senhaAberta, String senhaCriptografada) {
        return codificador.matches(senhaAberta, senhaCriptografada);
    }
}
