package br.edu.umc.g10.loja.infraestrutura.persistencia;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

import br.edu.umc.g10.loja.dominio.pedido.Pedido;
import br.edu.umc.g10.loja.dominio.pedido.RepositorioDePedidos;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Repository;

/**
 * Adaptador da porta {@link RepositorioDePedidos} para o MongoDB. Cada pedido é um documento da coleção
 * {@value #COLECAO}: os itens (1:n) e o pagamento (1:1) ficam embutidos, e o campo {@code clienteId}
 * referencia o documento do cliente (relacionamento 1:n cliente → pedidos).
 */
@Repository
public class RepositorioDePedidosMongo implements RepositorioDePedidos {

    public static final String COLECAO = "pedidos";

    private final MongoTemplate mongo;

    public RepositorioDePedidosMongo(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    @Override
    public Pedido salvar(Pedido pedido) {
        Pedido comIdentificador = pedido.comId(IdentificadorMongo.garantir(pedido.id()));
        mongo.save(comIdentificador, COLECAO);
        return comIdentificador;
    }

    @Override
    public List<Pedido> listarDoCliente(String clienteId) {
        return mongo.find(query(where("clienteId").is(clienteId)).with(Sort.by(Sort.Direction.DESC, "dataCriacao")),
                Pedido.class, COLECAO);
    }

    @Override
    public Optional<Pedido> buscarDoCliente(String pedidoId, String clienteId) {
        return Optional.ofNullable(mongo.findOne(query(where("id").is(pedidoId).and("clienteId").is(clienteId)),
                Pedido.class, COLECAO));
    }
}
