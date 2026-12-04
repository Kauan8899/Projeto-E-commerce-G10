package br.edu.umc.g10.loja.infraestrutura.persistencia;

import static org.assertj.core.api.Assertions.assertThat;

import br.edu.umc.g10.loja.DadosDeTeste;
import br.edu.umc.g10.loja.dominio.carrinho.Carrinho;
import br.edu.umc.g10.loja.dominio.carrinho.ItemDoCarrinho;
import br.edu.umc.g10.loja.dominio.compartilhado.Quantidade;
import br.edu.umc.g10.loja.dominio.entrega.AdicionalDeEntrega;
import br.edu.umc.g10.loja.dominio.entrega.ModalidadeDeEntrega;
import br.edu.umc.g10.loja.dominio.entrega.SelecaoDeEntrega;
import br.edu.umc.g10.loja.dominio.pedido.ConstrutorDePedido;
import br.edu.umc.g10.loja.dominio.pedido.Pedido;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;

@TesteDePersistencia
class RepositorioDePedidosMongoTest {

    @Autowired
    private RepositorioDePedidosMongo repositorio;

    @Autowired
    private MongoTemplate mongo;

    @BeforeEach
    void limparColecao() {
        mongo.remove(new Query(), RepositorioDePedidosMongo.COLECAO);
    }

    @Test
    void gravaOPedidoComItensEPagamentoEmbutidosEReferenciaAoCliente() {
        Pedido salvo = repositorio.salvar(pedidoEm(DadosDeTeste.MOMENTO));

        assertThat(salvo.id()).isNotNull();
        assertThat(repositorio.buscarDoCliente(salvo.id(), "cliente-1")).contains(salvo);
        Document documento = mongo.getCollection(RepositorioDePedidosMongo.COLECAO).find().first();
        assertThat(documento.getString("clienteId")).isEqualTo("cliente-1");
        assertThat(documento.getList("itens", Document.class)).hasSize(1);
        assertThat(documento.getList("itens", Document.class).get(0).getInteger("quantidade")).isEqualTo(2);
        assertThat(documento.get("pagamento", Document.class).getString("forma")).isEqualTo("PIX");
        assertThat(documento.get("enderecoEntrega", Document.class).getString("uf")).isEqualTo("SP");
    }

    @Test
    void clienteNaoEnxergaPedidoDeOutroCliente() {
        Pedido salvo = repositorio.salvar(pedidoEm(DadosDeTeste.MOMENTO));

        assertThat(repositorio.buscarDoCliente(salvo.id(), "outro-cliente")).isEmpty();
    }

    @Test
    void listaOsPedidosDoClienteDoMaisRecenteParaOMaisAntigo() {
        Pedido antigo = repositorio.salvar(pedidoEm(Instant.parse("2026-11-01T10:00:00Z")));
        Pedido recente = repositorio.salvar(pedidoEm(Instant.parse("2026-12-01T10:00:00Z")));

        List<Pedido> pedidos = repositorio.listarDoCliente("cliente-1");

        assertThat(pedidos).containsExactly(recente, antigo);
        assertThat(repositorio.listarDoCliente("outro-cliente")).isEmpty();
    }

    private static Pedido pedidoEm(Instant momento) {
        return new ConstrutorDePedido()
                .paraOCliente(DadosDeTeste.cliente())
                .comItensDo(Carrinho.vazio().incluir(new ItemDoCarrinho(DadosDeTeste.produto(), new Quantidade(2))))
                .comEntrega(new SelecaoDeEntrega(ModalidadeDeEntrega.EXPRESSA, Set.of(AdicionalDeEntrega.SEGURO_CONTRA_ROUBOS)))
                .construir(momento);
    }
}
