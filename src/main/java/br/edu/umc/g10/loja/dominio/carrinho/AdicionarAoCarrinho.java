package br.edu.umc.g10.loja.dominio.carrinho;

import br.edu.umc.g10.loja.dominio.compartilhado.Quantidade;
import br.edu.umc.g10.loja.dominio.compartilhado.Regras;
import br.edu.umc.g10.loja.dominio.produto.Produto;

/** Comando que adiciona uma unidade do produto; se ele já estiver no carrinho, soma mais uma. */
public record AdicionarAoCarrinho(Produto produto) implements ComandoDoCarrinho {

    @Override
    public Carrinho executarEm(Carrinho carrinho) {
        Regras.exigir(produto.ativo(), "Este produto não está mais à venda.");
        int quantidadeAtual = carrinho.buscarItem(produto.id()).map(item -> item.quantidade().valor()).orElse(0);
        return carrinho.incluir(new ItemDoCarrinho(produto, new Quantidade(quantidadeAtual + 1)));
    }
}
