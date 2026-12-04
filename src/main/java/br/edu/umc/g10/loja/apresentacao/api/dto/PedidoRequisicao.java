package br.edu.umc.g10.loja.apresentacao.api.dto;

import br.edu.umc.g10.loja.aplicacao.ItemSolicitado;
import br.edu.umc.g10.loja.dominio.entrega.AdicionalDeEntrega;
import br.edu.umc.g10.loja.dominio.entrega.ModalidadeDeEntrega;
import br.edu.umc.g10.loja.dominio.entrega.SelecaoDeEntrega;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Corpo do {@code POST /api/v1/pedidos} e da simulação: itens, modalidade de entrega e adicionais.
 * A modalidade escolhe a fábrica de frete (Factory Method) e cada adicional vira um decorator do frete.
 */
public record PedidoRequisicao(@NotEmpty List<@Valid @NotNull ItemSolicitadoRequisicao> itens,
                               @NotNull ModalidadeDeEntrega modalidade, Set<AdicionalDeEntrega> adicionais,
                               String observacoes) {

    public List<ItemSolicitado> itensSolicitados() {
        return itens.stream().map(ItemSolicitadoRequisicao::paraItemSolicitado).toList();
    }

    public SelecaoDeEntrega entrega() {
        return new SelecaoDeEntrega(modalidade, Objects.requireNonNullElse(adicionais, Set.of()));
    }

    public String observacoesInformadas() {
        return Objects.requireNonNullElse(observacoes, "");
    }
}
