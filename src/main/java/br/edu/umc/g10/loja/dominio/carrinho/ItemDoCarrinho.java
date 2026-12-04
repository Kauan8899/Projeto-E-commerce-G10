package br.edu.umc.g10.loja.dominio.carrinho;

import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import br.edu.umc.g10.loja.dominio.compartilhado.Quantidade;
import br.edu.umc.g10.loja.dominio.compartilhado.Regras;
import br.edu.umc.g10.loja.dominio.produto.Produto;

/** Uma linha do carrinho: o produto escolhido e quantas unidades o cliente quer. */
public record ItemDoCarrinho(Produto produto, Quantidade quantidade) {

    public ItemDoCarrinho {
        Regras.obrigatorio(produto, "o produto");
        Regras.obrigatorio(quantidade, "a quantidade");
        Regras.exigir(produto.disponivelPara(quantidade),
                "Estoque insuficiente para " + produto.nome() + ": restam "
                        + produto.estoque().quantidadeParaVenda() + " unidade(s).");
    }

    public Dinheiro subtotal() {
        return produto.precoDeVenda().multiplicar(quantidade.valor());
    }

    public boolean ehDoProduto(String produtoId) {
        return produto.id().equals(produtoId);
    }
}
