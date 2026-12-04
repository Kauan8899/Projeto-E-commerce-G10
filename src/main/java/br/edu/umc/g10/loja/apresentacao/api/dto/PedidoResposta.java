package br.edu.umc.g10.loja.apresentacao.api.dto;

import br.edu.umc.g10.loja.dominio.pedido.ItemDoPedido;
import br.edu.umc.g10.loja.dominio.pedido.Pagamento;
import br.edu.umc.g10.loja.dominio.pedido.Pedido;
import br.edu.umc.g10.loja.dominio.pedido.StatusDoPedido;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** Pedido devolvido pela API, com os itens (1:n), o pagamento (1:1) e o endereço de entrega copiado. */
public record PedidoResposta(String id, String numero, StatusDoPedido status, Instant dataCriacao,
                             Instant dataAtualizacao, BigDecimal subtotal, BigDecimal valorDesconto,
                             BigDecimal valorFrete, String descricaoEntrega, int prazoEntregaEmDias,
                             LocalDate dataPrevistaDeEntrega, BigDecimal total, String observacoes,
                             EnderecoDto enderecoEntrega, List<Item> itens, PagamentoResposta pagamento) {

    public static PedidoResposta de(Pedido pedido) {
        return new PedidoResposta(pedido.id(), pedido.numero(), pedido.status(), pedido.dataCriacao(),
                pedido.dataAtualizacao(), pedido.subtotal().valor(), pedido.valorDesconto().valor(),
                pedido.valorFrete().valor(), pedido.descricaoEntrega(), pedido.prazoEntregaEmDias(),
                pedido.dataPrevistaDeEntrega(), pedido.total().valor(), pedido.observacoes(),
                EnderecoDto.de(pedido.enderecoEntrega()), pedido.itens().stream().map(Item::de).toList(),
                PagamentoResposta.de(pedido.pagamento()));
    }

    /** Linha do pedido: cópia do produto no momento da compra. */
    public record Item(String produtoId, String skuProduto, String nomeProduto, int quantidade,
                       BigDecimal precoUnitario, BigDecimal subtotal) {

        static Item de(ItemDoPedido item) {
            return new Item(item.produtoId(), item.skuProduto(), item.nomeProduto(), item.quantidade().valor(),
                    item.precoUnitario().valor(), item.subtotal().valor());
        }
    }

    /** Pagamento simulado do pedido. */
    public record PagamentoResposta(String forma, String status, BigDecimal valor, String codigoTransacao,
                                    String chavePix, Instant dataPagamento) {

        static PagamentoResposta de(Pagamento pagamento) {
            return new PagamentoResposta(pagamento.forma().getDescricao(), pagamento.status().getDescricao(),
                    pagamento.valor().valor(), pagamento.codigoTransacao(), pagamento.chavePix(),
                    pagamento.dataPagamento());
        }
    }
}
