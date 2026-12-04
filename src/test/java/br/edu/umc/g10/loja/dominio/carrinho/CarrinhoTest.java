package br.edu.umc.g10.loja.dominio.carrinho;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.edu.umc.g10.loja.DadosDeTeste;
import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import br.edu.umc.g10.loja.dominio.compartilhado.Quantidade;
import br.edu.umc.g10.loja.dominio.produto.Produto;
import org.junit.jupiter.api.Test;

class CarrinhoTest {

    private final Produto mouse = DadosDeTeste.produto();
    private final Produto teclado = DadosDeTeste.produto("produto-2", "Teclado", "199.90", "179.90", 5);

    @Test
    void carrinhoVazioNaoTemItensNemValor() {
        Carrinho carrinho = Carrinho.vazio();

        assertThat(carrinho.estaVazio()).isTrue();
        assertThat(carrinho.subtotal()).isEqualTo(Dinheiro.ZERO);
        assertThat(carrinho.quantidadeDeUnidades()).isZero();
    }

    @Test
    void somaOsSubtotaisUsandoOPrecoDeVenda() {
        Carrinho carrinho = Carrinho.vazio()
                .incluir(new ItemDoCarrinho(mouse, new Quantidade(2)))
                .incluir(new ItemDoCarrinho(teclado, new Quantidade(1)));

        assertThat(carrinho.subtotal()).isEqualTo(Dinheiro.de("359.70"));
        assertThat(carrinho.quantidadeDeUnidades()).isEqualTo(3);
        assertThat(carrinho.estaVazio()).isFalse();
    }

    @Test
    void incluirOMesmoProdutoSubstituiALinhaNaMesmaPosicao() {
        Carrinho carrinho = Carrinho.vazio()
                .incluir(new ItemDoCarrinho(mouse, new Quantidade(1)))
                .incluir(new ItemDoCarrinho(teclado, new Quantidade(1)))
                .incluir(new ItemDoCarrinho(mouse, new Quantidade(3)));

        assertThat(carrinho.itens()).extracting(item -> item.produto().nome()).containsExactly("Mouse gamer", "Teclado");
        assertThat(carrinho.buscarItem("produto-1")).get().extracting(ItemDoCarrinho::quantidade)
                .isEqualTo(new Quantidade(3));
    }

    @Test
    void retirarRemoveApenasOProdutoInformado() {
        Carrinho carrinho = Carrinho.vazio()
                .incluir(new ItemDoCarrinho(mouse, new Quantidade(1)))
                .incluir(new ItemDoCarrinho(teclado, new Quantidade(1)))
                .retirar("produto-1");

        assertThat(carrinho.buscarItem("produto-1")).isEmpty();
        assertThat(carrinho.buscarItem("produto-2")).isPresent();
    }

    @Test
    void itemNaoAceitaQuantidadeAcimaDoEstoque() {
        assertThatThrownBy(() -> new ItemDoCarrinho(teclado, new Quantidade(6)))
                .hasMessage("Estoque insuficiente para Teclado: restam 5 unidade(s).");
    }
}
