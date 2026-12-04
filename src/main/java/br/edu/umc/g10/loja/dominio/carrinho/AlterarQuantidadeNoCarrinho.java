package br.edu.umc.g10.loja.dominio.carrinho;

import br.edu.umc.g10.loja.dominio.compartilhado.Quantidade;
import br.edu.umc.g10.loja.dominio.compartilhado.Regras;
import br.edu.umc.g10.loja.dominio.produto.Produto;

/** Comando que troca a quantidade de um item; zero ou menos remove o item do carrinho. */
public record AlterarQuantidadeNoCarrinho(Produto produto, int novaQuantidade) implements ComandoDoCarrinho {

    @Override
    public Carrinho executarEm(Carrinho carrinho) {
        Regras.exigir(carrinho.buscarItem(produto.id()).isPresent(), "Este produto não está no carrinho.");
        if (novaQuantidade <= 0) {
            return new RemoverDoCarrinho(produto.id()).executarEm(carrinho);
        }
        return carrinho.incluir(new ItemDoCarrinho(produto, new Quantidade(novaQuantidade)));
    }
}
