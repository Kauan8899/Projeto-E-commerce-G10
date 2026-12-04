package br.edu.umc.g10.loja.aplicacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import br.edu.umc.g10.loja.DadosDeTeste;
import br.edu.umc.g10.loja.dominio.carrinho.Carrinho;
import br.edu.umc.g10.loja.dominio.carrinho.ItemDoCarrinho;
import br.edu.umc.g10.loja.dominio.compartilhado.Quantidade;
import br.edu.umc.g10.loja.dominio.produto.Produto;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ServicoDeCarrinhoTest {

    private final ServicoDeCatalogo catalogo = mock(ServicoDeCatalogo.class);
    private final ServicoDeCarrinho servico = new ServicoDeCarrinho(catalogo);
    private final Produto mouse = DadosDeTeste.produto();
    private final Produto teclado = DadosDeTeste.produto("produto-2", "Teclado", "199.90", null, 5);

    @BeforeEach
    void prepararCatalogo() {
        when(catalogo.buscarPorId("produto-1")).thenReturn(mouse);
        when(catalogo.buscarPorId("produto-2")).thenReturn(teclado);
    }

    @Test
    void adicionaAlteraERemoveUsandoOsComandos() {
        Carrinho carrinho = servico.adicionar(Carrinho.vazio(), "produto-1");
        assertThat(carrinho.quantidadeDeUnidades()).isEqualTo(1);

        carrinho = servico.alterarQuantidade(carrinho, "produto-1", 4);
        assertThat(carrinho.quantidadeDeUnidades()).isEqualTo(4);

        assertThat(servico.remover(carrinho, "produto-1").estaVazio()).isTrue();
    }

    @Test
    void montaUmCarrinhoComAsQuantidadesPedidas() {
        Carrinho carrinho = servico.montar(List.of(new ItemSolicitado("produto-1", 3), new ItemSolicitado("produto-2", 1)));

        assertThat(carrinho.itens()).containsExactly(
                new ItemDoCarrinho(mouse, new Quantidade(3)), new ItemDoCarrinho(teclado, new Quantidade(1)));
    }
}
