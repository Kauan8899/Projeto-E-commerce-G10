package br.edu.umc.g10.loja.apresentacao.api.dto;

import br.edu.umc.g10.loja.dominio.cliente.Cliente;
import br.edu.umc.g10.loja.dominio.cliente.Papel;
import java.time.Instant;
import java.time.LocalDate;

/** Perfil do cliente devolvido pela API. Nunca inclui a senha, nem mesmo criptografada. */
public record ClienteResposta(String id, String nome, String cpf, String email, String telefone,
                              LocalDate dataNascimento, Papel papel, boolean ativo, boolean aceitaComunicacoes,
                              Instant dataCadastro, Instant dataUltimoAcesso, EnderecoDto endereco) {

    public static ClienteResposta de(Cliente cliente) {
        return new ClienteResposta(cliente.id(), cliente.nome(), cliente.cpf().formatado(),
                cliente.email().endereco(), cliente.telefone().formatado(), cliente.dataNascimento(), cliente.papel(),
                cliente.ativo(), cliente.aceitaComunicacoes(), cliente.dataCadastro(), cliente.dataUltimoAcesso(),
                EnderecoDto.de(cliente.endereco()));
    }
}
