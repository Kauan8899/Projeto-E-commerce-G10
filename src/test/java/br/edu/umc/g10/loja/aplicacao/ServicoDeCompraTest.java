package br.edu.umc.g10.loja.aplicacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import br.edu.umc.g10.loja.DadosDeTeste;
import br.edu.umc.g10.loja.dominio.carrinho.Carrinho;
import br.edu.umc.g10.loja.dominio.carrinho.ItemDoCarrinho;
import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import br.edu.umc.g10.loja.dominio.compartilhado.Quantidade;
import br.edu.umc.g10.loja.dominio.entrega.AdicionalDeEntrega;
import br.edu.umc.g10.loja.dominio.entrega.ModalidadeDeEntrega;
import br.edu.umc.g10.loja.dominio.entrega.SelecaoDeEntrega;
import br.edu.umc.g10.loja.dominio.pedido.Pedido;
import br.edu.umc.g10.loja.dominio.pedido.RepositorioDePedidos;
import br.edu.umc.g10.loja.dominio.produto.Produto;
import br.edu.umc.g10.loja.dominio.produto.RepositorioDeProdutos;
import java.time.Clock;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ServicoDeCompraTest {

    private final ServicoDeClientes clientes = mock(ServicoDeClientes.class);
    private final RepositorioDeProdutos produtos = mock(RepositorioDeProdutos.class);
    private final RepositorioDePedidos pedidos = mock(RepositorioDePedidos.class);
    private final ServicoDeCompra servico = new ServicoDeCompra(clientes, produtos, pedidos,
            Clock.fixed(DadosDeTeste.MOMENTO, Pedido.FUSO_HORARIO_DA_LOJA));

    private final Produto mouse = DadosDeTeste.produto();
    private final Produto teclado = DadosDeTeste.produto("produto-2", "Teclado", "199.90", null, 5);
    private final Carrinho carrinho = Carrinho.vazio()
            .incluir(new ItemDoCarrinho(mouse, new Quantidade(2)))
            .incluir(new ItemDoCarrinho(teclado, new Quantidade(1)));
    private final SelecaoDeEntrega expressaComSeguro = new SelecaoDeEntrega(ModalidadeDeEntrega.EXPRESSA,
            Set.of(AdicionalDeEntrega.SEGURO_CONTRA_QUEDAS));

    @BeforeEach
    void prepararDubles() {
        when(clientes.buscarPorEmail("maria@example.com")).thenReturn(DadosDeTeste.cliente());
        when(produtos.buscarPorId("produto-1")).thenReturn(Optional.of(mouse));
        when(produtos.buscarPorId("produto-2")).thenReturn(Optional.of(teclado));
        when(pedidos.salvar(any())).thenAnswer(chamada -> chamada.getArgument(0, Pedido.class).comId("pedido-1"));
    }

    @Test
    void previsualizarCalculaOsValoresSemGravarNemDarBaixa() {
        Pedido previa = servico.previsualizar("maria@example.com", carrinho, expressaComSeguro);

        assertThat(previa.subtotal()).isEqualTo(Dinheiro.de("379.70"));
        assertThat(previa.valorFrete()).isEqualTo(Dinheiro.de("23.00"));
        verifyNoInteractions(pedidos);
        verify(produtos, never()).darBaixaNoEstoque(anyString(), any(), any());
    }

    @Test
    void finalizarDaBaixaEmCadaItemEGravaOPedido() {
        when(produtos.darBaixaNoEstoque(anyString(), any(), any())).thenReturn(true);

        Pedido pedido = servico.finalizar("maria@example.com", carrinho, expressaComSeguro, "Sem pressa");

        assertThat(pedido.id()).isEqualTo("pedido-1");
        assertThat(pedido.observacoes()).isEqualTo("Sem pressa");
        verify(produtos).darBaixaNoEstoque("produto-1", new Quantidade(2), DadosDeTeste.MOMENTO);
        verify(produtos).darBaixaNoEstoque("produto-2", new Quantidade(1), DadosDeTeste.MOMENTO);
        verify(produtos, never()).devolverAoEstoque(anyString(), any());
    }

    @Test
    void finalizarUsaOPrecoAtualDoCatalogo() {
        Produto mouseMaisCaro = DadosDeTeste.produto("produto-1", "Mouse gamer", "99.90", null, 10);
        when(produtos.buscarPorId("produto-1")).thenReturn(Optional.of(mouseMaisCaro));
        when(produtos.darBaixaNoEstoque(anyString(), any(), any())).thenReturn(true);

        Pedido pedido = servico.finalizar("maria@example.com", carrinho, expressaComSeguro, "");

        assertThat(pedido.subtotal()).isEqualTo(Dinheiro.de("399.70"));
    }

    @Test
    void finalizarRecusaProdutoQueSaiuDoCatalogo() {
        when(produtos.buscarPorId("produto-2")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servico.finalizar("maria@example.com", carrinho, expressaComSeguro, ""))
                .hasMessage("Teclado não está mais disponível.");
        verifyNoInteractions(pedidos);
    }

    @Test
    void quandoUmaBaixaFalhaDevolveOQueJaTinhaSidoBaixado() {
        when(produtos.darBaixaNoEstoque(eq("produto-1"), any(), any())).thenReturn(true);
        when(produtos.darBaixaNoEstoque(eq("produto-2"), any(), any())).thenReturn(false);

        assertThatThrownBy(() -> servico.finalizar("maria@example.com", carrinho, expressaComSeguro, ""))
                .hasMessage("O estoque de Teclado mudou enquanto você comprava. Atualize o carrinho.");
        verify(produtos).devolverAoEstoque("produto-1", new Quantidade(2));
        verify(produtos, never()).devolverAoEstoque(eq("produto-2"), any());
        verify(pedidos, never()).salvar(any());
    }

    @Test
    void quandoAGravacaoFalhaDevolveTodosOsItens() {
        when(produtos.darBaixaNoEstoque(anyString(), any(), any())).thenReturn(true);
        doThrow(new IllegalStateException("banco indisponível")).when(pedidos).salvar(any());

        assertThatThrownBy(() -> servico.finalizar("maria@example.com", carrinho, expressaComSeguro, ""))
                .hasMessage("banco indisponível");
        verify(produtos).devolverAoEstoque("produto-1", new Quantidade(2));
        verify(produtos).devolverAoEstoque("produto-2", new Quantidade(1));
    }
}
