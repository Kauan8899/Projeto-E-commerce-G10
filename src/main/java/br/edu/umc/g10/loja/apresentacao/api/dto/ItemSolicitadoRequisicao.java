package br.edu.umc.g10.loja.apresentacao.api.dto;

import br.edu.umc.g10.loja.aplicacao.ItemSolicitado;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

/** Um produto e a quantidade desejada dentro de um {@link PedidoRequisicao}. */
public record ItemSolicitadoRequisicao(@NotBlank String produtoId, @Positive int quantidade) {

    public ItemSolicitado paraItemSolicitado() {
        return new ItemSolicitado(produtoId, quantidade);
    }
}
