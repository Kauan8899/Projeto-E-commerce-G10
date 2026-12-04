package br.edu.umc.g10.loja.apresentacao.api.dto;

import br.edu.umc.g10.loja.aplicacao.NovoCliente;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import java.time.LocalDate;

/** Corpo do {@code POST /api/v1/clientes}: dados pessoais, senha com confirmação e endereço. */
public record ClienteRequisicao(@NotBlank String nome, @NotBlank String cpf, @NotBlank String email,
                                @NotBlank String telefone, @NotNull @Past LocalDate dataNascimento,
                                @NotBlank String senha, @NotBlank String confirmacaoDaSenha,
                                boolean aceitaComunicacoes, @NotNull @Valid EnderecoDto endereco) {

    public NovoCliente paraNovoCliente() {
        return new NovoCliente(nome, cpf, email, telefone, dataNascimento, senha, confirmacaoDaSenha,
                aceitaComunicacoes, endereco.paraEndereco());
    }
}
