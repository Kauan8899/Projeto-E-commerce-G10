package br.edu.umc.g10.loja.dominio.pedido;

import br.edu.umc.g10.loja.dominio.carrinho.ItemDoCarrinho;
import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import br.edu.umc.g10.loja.dominio.compartilhado.Quantidade;
import br.edu.umc.g10.loja.dominio.compartilhado.Regras;
import br.edu.umc.g10.loja.dominio.produto.Produto;

/**
 * Linha do pedido. Relacionamento 1:n entre {@link Pedido} e itens (array embutido no documento).
 * Guarda uma cópia do SKU, do nome e do preço da época da compra; o {@code produtoId} referencia o produto.
 */
public record ItemDoPedido(String produtoId, String skuProduto, String nomeProduto, Quantidade quantidade,
                           Dinheiro precoUnitario) {

    public ItemDoPedido {
        Regras.obrigatorio(produtoId, "o produto");
        Regras.textoObrigatorio(skuProduto, "o SKU", 30);
        Regras.textoObrigatorio(nomeProduto, "o nome do produto", 120);
        Regras.obrigatorio(quantidade, "a quantidade");
        Regras.obrigatorio(precoUnitario, "o preço unitário");
    }

    public static ItemDoPedido de(ItemDoCarrinho item) {
        Produto produto = item.produto();
        return new ItemDoPedido(produto.id(), produto.sku(), produto.nome(), item.quantidade(), produto.precoDeVenda());
    }

    public Dinheiro subtotal() {
        return precoUnitario.multiplicar(quantidade.valor());
    }
}
