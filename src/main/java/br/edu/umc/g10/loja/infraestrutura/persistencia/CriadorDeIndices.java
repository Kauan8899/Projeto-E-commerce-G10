package br.edu.umc.g10.loja.infraestrutura.persistencia;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.stereotype.Component;

/**
 * Cria os índices na subida da aplicação: e-mail, CPF, SKU e número do pedido são únicos (o banco garante
 * mesmo com acessos simultâneos) e os pedidos de um cliente são encontrados pelo índice de {@code clienteId}.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CriadorDeIndices implements ApplicationRunner {

    private final MongoTemplate mongo;

    public CriadorDeIndices(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    @Override
    public void run(ApplicationArguments argumentos) {
        criarUnico(RepositorioDeClientesMongo.COLECAO, "email");
        criarUnico(RepositorioDeClientesMongo.COLECAO, "cpf");
        criarUnico(RepositorioDeProdutosMongo.COLECAO, "sku");
        criarUnico(RepositorioDePedidosMongo.COLECAO, "numero");
        mongo.indexOps(RepositorioDePedidosMongo.COLECAO).createIndex(
                new Index().on("clienteId", Sort.Direction.ASC).on("dataCriacao", Sort.Direction.DESC)
                        .named("pedidos_do_cliente"));
    }

    private void criarUnico(String colecao, String campo) {
        mongo.indexOps(colecao).createIndex(new Index().on(campo, Sort.Direction.ASC).unique().named(colecao + "_" + campo));
    }
}
