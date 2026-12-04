package br.edu.umc.g10.loja.dominio.carrinho;

/** Comando que retira o produto do carrinho, qualquer que seja a quantidade. */
public record RemoverDoCarrinho(String produtoId) implements ComandoDoCarrinho {

    @Override
    public Carrinho executarEm(Carrinho carrinho) {
        return carrinho.retirar(produtoId);
    }
}
