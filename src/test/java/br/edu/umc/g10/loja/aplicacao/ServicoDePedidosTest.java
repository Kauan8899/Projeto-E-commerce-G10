package br.edu.umc.g10.loja.aplicacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import br.edu.umc.g10.loja.DadosDeTeste;
import br.edu.umc.g10.loja.dominio.carrinho.Carrinho;
import br.edu.umc.g10.loja.dominio.carrinho.ItemDoCarrinho;
import br.edu.umc.g10.loja.dominio.compartilhado.Quantidade;
import br.edu.umc.g10.loja.dominio.compartilhado.RecursoNaoEncontradoException;
import br.edu.umc.g10.loja.dominio.pedido.ConstrutorDePedido;
import br.edu.umc.g10.loja.dominio.pedido.Pedido;
import br.edu.umc.g10.loja.dominio.pedido.RepositorioDePedidos;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ServicoDePedidosTest {

    private final ServicoDeClientes clientes = mock(ServicoDeClientes.class);
    private final RepositorioDePedidos pedidos = mock(RepositorioDePedidos.class);
    private final ServicoDePedidos servico = new ServicoDePedidos(clientes, pedidos);
    private final Pedido pedido = new ConstrutorDePedido().paraOCliente(DadosDeTeste.cliente())
            .comItensDo(Carrinho.vazio().incluir(new ItemDoCarrinho(DadosDeTeste.produto(), new Quantidade(1))))
            .construir(DadosDeTeste.MOMENTO).comId("pedido-1");

    @BeforeEach
    void prepararDubles() {
        when(clientes.buscarPorEmail("maria@example.com")).thenReturn(DadosDeTeste.cliente());
    }

    @Test
    void listaOsPedidosDoClienteAutenticado() {
        when(pedidos.listarDoCliente("cliente-1")).thenReturn(List.of(pedido));

        assertThat(servico.listarDoCliente("maria@example.com")).containsExactly(pedido);
    }

    @Test
    void buscaApenasPedidosDoProprioCliente() {
        when(pedidos.buscarDoCliente("pedido-1", "cliente-1")).thenReturn(Optional.of(pedido));

        assertThat(servico.buscarDoCliente("maria@example.com", "pedido-1")).isEqualTo(pedido);
        assertThatThrownBy(() -> servico.buscarDoCliente("maria@example.com", "de-outro-cliente"))
                .isInstanceOf(RecursoNaoEncontradoException.class).hasMessage("Pedido não encontrado.");
    }
}
