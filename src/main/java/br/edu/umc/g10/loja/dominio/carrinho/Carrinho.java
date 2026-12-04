package br.edu.umc.g10.loja.dominio.carrinho;

import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * Carrinho de compras como coleção de primeira classe (Calistenia de Objetos): a lista de itens fica
 * encapsulada aqui, junto com as regras de soma e de troca de itens. É imutável: cada operação
 * devolve um novo carrinho.
 */
public record Carrinho(List<ItemDoCarrinho> itens) {

    public Carrinho {
        itens = List.copyOf(itens);
    }

    public static Carrinho vazio() {
        return new Carrinho(List.of());
    }

    public boolean estaVazio() {
        return itens.isEmpty();
    }

    public Dinheiro subtotal() {
        return itens.stream().map(ItemDoCarrinho::subtotal).reduce(Dinheiro.ZERO, Dinheiro::somar);
    }

    public int quantidadeDeUnidades() {
        return itens.stream().mapToInt(item -> item.quantidade().valor()).sum();
    }

    public Optional<ItemDoCarrinho> buscarItem(String produtoId) {
        return itens.stream().filter(item -> item.ehDoProduto(produtoId)).findFirst();
    }

    /** Inclui o item; se o produto já estiver no carrinho, a linha antiga é substituída na mesma posição. */
    public Carrinho incluir(ItemDoCarrinho novoItem) {
        List<ItemDoCarrinho> novosItens = new ArrayList<>(itens);
        int posicao = posicaoDoProduto(novoItem.produto().id());
        if (posicao < 0) {
            novosItens.add(novoItem);
            return new Carrinho(novosItens);
        }
        novosItens.set(posicao, novoItem);
        return new Carrinho(novosItens);
    }

    public Carrinho retirar(String produtoId) {
        return new Carrinho(itens.stream().filter(item -> !item.ehDoProduto(produtoId)).toList());
    }

    private int posicaoDoProduto(String produtoId) {
        return IntStream.range(0, itens.size())
                .filter(posicao -> itens.get(posicao).ehDoProduto(produtoId))
                .findFirst()
                .orElse(-1);
    }
}
