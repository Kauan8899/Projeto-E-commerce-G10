package br.edu.umc.g10.loja.apresentacao.api.dto;

import br.edu.umc.g10.loja.dominio.cliente.Endereco;
import br.edu.umc.g10.loja.dominio.cliente.TipoDeEndereco;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Endereço trocado com a API, tanto na entrada (cadastro) quanto na saída (perfil e pedido). */
public record EnderecoDto(@NotBlank String destinatario, @NotBlank String cep, @NotBlank String logradouro,
                          @NotBlank String numero, String complemento, @NotBlank String bairro,
                          @NotBlank String cidade, @NotBlank String uf, String pontoDeReferencia,
                          @NotNull TipoDeEndereco tipo) {

    public static EnderecoDto de(Endereco endereco) {
        return new EnderecoDto(endereco.destinatario(), endereco.cepFormatado(), endereco.logradouro(),
                endereco.numero(), endereco.complemento(), endereco.bairro(), endereco.cidade(), endereco.uf(),
                endereco.pontoDeReferencia(), endereco.tipo());
    }

    public Endereco paraEndereco() {
        return new Endereco(destinatario, cep, logradouro, numero, complemento, bairro, cidade, uf,
                pontoDeReferencia, tipo);
    }
}
