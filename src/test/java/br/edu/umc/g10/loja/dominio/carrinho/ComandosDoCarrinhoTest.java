package br.edu.umc.g10.loja.dominio.carrinho;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.edu.umc.g10.loja.DadosDeTeste;
import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import br.edu.umc.g10.loja.dominio.compartilhado.Quantidade;
import br.edu.umc.g10.loja.dominio.produto.Categoria;
import br.edu.umc.g10.loja.dominio.produto.Produto;
import org.junit.jupiter.api.Test;

class ComandosDoCarrinhoTest {

    private final Produto mouse = DadosDeTeste.produto("produto-1", "Mouse gamer", "89.90", null, 2);

    @Test
    void adicionarIncluiUmaUnidadeEDepoisSomaMaisUma() {
        ComandoDoCarrinho adicionar = new AdicionarAoCarrinho(mouse);

        Carrinho carrinho = adicionar.executarEm(adicionar.executarEm(Carrinho.vazio()));

        assertThat(carrinho.quantidadeDeUnidades()).isEqualTo(2);
        assertThat(carrinho.itens()).hasSize(1);
    }

    @Test
    void adicionarAlemDoEstoqueEhRecusado() {
        ComandoDoCarrinho adicionar = new AdicionarAoCarrinho(mouse);
        Carrinho cheio = adicionar.executarEm(adicionar.executarEm(Carrinho.vazio()));

        assertThatThrownBy(() -> adicionar.executarEm(cheio)).hasMessageContaining("Estoque insuficiente");
    }

    @Test
    void adicionarProdutoInativoEhRecusado() {
        Produto inativo = new Produto("p9", "SKU-9", "Nome", "Descrição", Categoria.AUDIO, "Marca", "Modelo",
                Dinheiro.de("10"), null, 100, 12, "", false, DadosDeTeste.MOMENTO, DadosDeTeste.estoque(10));

        assertThatThrownBy(() -> new AdicionarAoCarrinho(inativo).executarEm(Carrinho.vazio()))
                .hasMessage("Este produto não está mais à venda.");
    }

    @Test
    void alterarQuantidadeTrocaOValorDoItem() {
        Carrinho carrinho = new AdicionarAoCarrinho(mouse).executarEm(Carrinho.vazio());

        Carrinho alterado = new AlterarQuantidadeNoCarrinho(mouse, 2).executarEm(carrinho);

        assertThat(alterado.buscarItem("produto-1")).get().extracting(ItemDoCarrinho::quantidade)
                .isEqualTo(new Quantidade(2));
    }

    @Test
    void alterarParaZeroRemoveOItem() {
        Carrinho carrinho = new AdicionarAoCarrinho(mouse).executarEm(Carrinho.vazio());

        assertThat(new AlterarQuantidadeNoCarrinho(mouse, 0).executarEm(carrinho).estaVazio()).isTrue();
    }

    @Test
    void alterarProdutoForaDoCarrinhoEhRecusado() {
        assertThatThrownBy(() -> new AlterarQuantidadeNoCarrinho(mouse, 1).executarEm(Carrinho.vazio()))
                .hasMessage("Este produto não está no carrinho.");
    }

    @Test
    void removerRetiraOProduto() {
        Carrinho carrinho = new AdicionarAoCarrinho(mouse).executarEm(Carrinho.vazio());

        assertThat(new RemoverDoCarrinho("produto-1").executarEm(carrinho).estaVazio()).isTrue();
    }
}
