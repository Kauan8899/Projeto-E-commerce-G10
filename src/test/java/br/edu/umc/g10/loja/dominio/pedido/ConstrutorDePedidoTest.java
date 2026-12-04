package br.edu.umc.g10.loja.dominio.pedido;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.edu.umc.g10.loja.DadosDeTeste;
import br.edu.umc.g10.loja.dominio.carrinho.Carrinho;
import br.edu.umc.g10.loja.dominio.carrinho.ItemDoCarrinho;
import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import br.edu.umc.g10.loja.dominio.compartilhado.Quantidade;
import br.edu.umc.g10.loja.dominio.entrega.AdicionalDeEntrega;
import br.edu.umc.g10.loja.dominio.entrega.ModalidadeDeEntrega;
import br.edu.umc.g10.loja.dominio.entrega.SelecaoDeEntrega;
import java.time.LocalDate;
import java.util.EnumSet;
import org.junit.jupiter.api.Test;

class ConstrutorDePedidoTest {

    private final Carrinho doisMouses = Carrinho.vazio()
            .incluir(new ItemDoCarrinho(DadosDeTeste.produto(), new Quantidade(2)));
    private final SelecaoDeEntrega expressaComTudo = new SelecaoDeEntrega(ModalidadeDeEntrega.EXPRESSA,
            EnumSet.allOf(AdicionalDeEntrega.class));

    @Test
    void calculaSubtotalDescontoNoPixFreteDecoradoETotal() {
        Pedido pedido = new ConstrutorDePedido()
                .paraOCliente(DadosDeTeste.cliente())
                .comItensDo(doisMouses)
                .comEntrega(expressaComTudo)
                .comObservacoes("Entregar na portaria")
                .construir(DadosDeTeste.MOMENTO);

        assertThat(pedido.subtotal()).isEqualTo(Dinheiro.de("179.80"));
        assertThat(pedido.valorDesconto()).isEqualTo(Dinheiro.de("8.99"));
        assertThat(pedido.valorFrete()).isEqualTo(Dinheiro.de("35.00"));
        assertThat(pedido.total()).isEqualTo(Dinheiro.de("205.81"));
        assertThat(pedido.descricaoEntrega())
                .isEqualTo("Entrega expressa, Seguro contra quedas, Seguro contra roubos, Embalagem para presente");
        assertThat(pedido.prazoEntregaEmDias()).isEqualTo(2);
        assertThat(pedido.observacoes()).isEqualTo("Entregar na portaria");
    }

    @Test
    void preencheIdentificacaoStatusEnderecoEPagamento() {
        Pedido pedido = new ConstrutorDePedido().paraOCliente(DadosDeTeste.cliente()).comItensDo(doisMouses)
                .construir(DadosDeTeste.MOMENTO);

        assertThat(pedido.id()).isNull();
        assertThat(pedido.numero()).matches("G10-20261203-[0-9A-F]{8}");
        assertThat(pedido.clienteId()).isEqualTo("cliente-1");
        assertThat(pedido.status()).isEqualTo(StatusDoPedido.CONFIRMADO);
        assertThat(pedido.dataCriacao()).isEqualTo(DadosDeTeste.MOMENTO).isEqualTo(pedido.dataAtualizacao());
        assertThat(pedido.enderecoEntrega()).isEqualTo(DadosDeTeste.endereco());
        assertThat(pedido.pagamento().forma()).isEqualTo(FormaDePagamento.PIX);
        assertThat(pedido.pagamento().status()).isEqualTo(StatusDoPagamento.APROVADO);
        assertThat(pedido.pagamento().valor()).isEqualTo(pedido.total());
        assertThat(pedido.pagamento().codigoTransacao()).matches("PIX-[0-9A-F]{16}");
        assertThat(pedido.pagamento().chavePix()).isEqualTo(Pagamento.CHAVE_PIX_DA_LOJA);
    }

    @Test
    void entregaPadraoEhNormalComPrazoDeSeteDias() {
        Pedido pedido = new ConstrutorDePedido().paraOCliente(DadosDeTeste.cliente()).comItensDo(doisMouses)
                .construir(DadosDeTeste.MOMENTO);

        assertThat(pedido.descricaoEntrega()).isEqualTo("Entrega normal");
        assertThat(pedido.dataPrevistaDeEntrega()).isEqualTo(LocalDate.of(2026, 12, 10));
    }

    @Test
    void itensGuardamUmaCopiaDoProdutoNoMomentoDaCompra() {
        Pedido pedido = new ConstrutorDePedido().paraOCliente(DadosDeTeste.cliente()).comItensDo(doisMouses)
                .construir(DadosDeTeste.MOMENTO);
        ItemDoPedido item = pedido.itens().get(0);

        assertThat(item.produtoId()).isEqualTo("produto-1");
        assertThat(item.skuProduto()).isEqualTo("SKU-PRODUTO-1");
        assertThat(item.nomeProduto()).isEqualTo("Mouse gamer");
        assertThat(item.precoUnitario()).isEqualTo(Dinheiro.de("89.90"));
        assertThat(item.subtotal()).isEqualTo(Dinheiro.de("179.80"));
        assertThat(pedido.quantidadeDeUnidades()).isEqualTo(2);
    }

    @Test
    void naoConstroiSemClienteOuComCarrinhoVazio() {
        assertThatThrownBy(() -> new ConstrutorDePedido().comItensDo(doisMouses).construir(DadosDeTeste.MOMENTO))
                .hasMessage("Informe o cliente do pedido.");
        assertThatThrownBy(() -> new ConstrutorDePedido().paraOCliente(DadosDeTeste.cliente())
                .construir(DadosDeTeste.MOMENTO)).hasMessage("O carrinho está vazio.");
    }
}
