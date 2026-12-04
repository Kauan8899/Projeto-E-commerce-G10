package br.edu.umc.g10.loja.dominio.pedido;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.edu.umc.g10.loja.DadosDeTeste;
import br.edu.umc.g10.loja.dominio.carrinho.Carrinho;
import br.edu.umc.g10.loja.dominio.carrinho.ItemDoCarrinho;
import br.edu.umc.g10.loja.dominio.compartilhado.Quantidade;
import java.util.List;
import org.junit.jupiter.api.Test;

class PedidoTest {

    private final Pedido pedido = new ConstrutorDePedido()
            .paraOCliente(DadosDeTeste.cliente())
            .comItensDo(Carrinho.vazio().incluir(new ItemDoCarrinho(DadosDeTeste.produto(), new Quantidade(1))))
            .construir(DadosDeTeste.MOMENTO);

    @Test
    void comIdDevolveUmaCopiaComOIdentificador() {
        Pedido gravado = pedido.comId("pedido-1");

        assertThat(gravado.id()).isEqualTo("pedido-1");
        assertThat(gravado.numero()).isEqualTo(pedido.numero());
        assertThat(pedido.id()).isNull();
    }

    @Test
    void recusaPedidoSemItensOuComPrazoInvalido() {
        assertThatThrownBy(() -> new Pedido(null, pedido.numero(), "c1", pedido.status(), pedido.dataCriacao(),
                pedido.dataAtualizacao(), pedido.subtotal(), pedido.valorDesconto(), pedido.valorFrete(),
                pedido.descricaoEntrega(), 7, pedido.total(), null, pedido.enderecoEntrega(), List.of(),
                pedido.pagamento())).hasMessage("O pedido precisa de pelo menos um item.");
        assertThatThrownBy(() -> new Pedido(null, pedido.numero(), "c1", pedido.status(), pedido.dataCriacao(),
                pedido.dataAtualizacao(), pedido.subtotal(), pedido.valorDesconto(), pedido.valorFrete(),
                pedido.descricaoEntrega(), 0, pedido.total(), null, pedido.enderecoEntrega(), pedido.itens(),
                pedido.pagamento())).hasMessage("O prazo de entrega deve ser de pelo menos um dia.");
    }

    @Test
    void enumeracoesTemDescricaoParaAsTelas() {
        assertThat(StatusDoPedido.EM_SEPARACAO.getDescricao()).isEqualTo("Em separação");
        assertThat(FormaDePagamento.PIX.getDescricao()).isEqualTo("PIX (simulado)");
        assertThat(StatusDoPagamento.ESTORNADO.getDescricao()).isEqualTo("Estornado");
    }
}
