package br.edu.umc.g10.loja.infraestrutura.persistencia;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

import br.edu.umc.g10.loja.dominio.cliente.Cliente;
import br.edu.umc.g10.loja.dominio.cliente.Cpf;
import br.edu.umc.g10.loja.dominio.cliente.Email;
import br.edu.umc.g10.loja.dominio.cliente.RepositorioDeClientes;
import java.util.Optional;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Repository;

/**
 * Adaptador da porta {@link RepositorioDeClientes} para o MongoDB. Cada cliente é um documento da coleção
 * {@value #COLECAO}, com o endereço embutido (relacionamento 1:1).
 */
@Repository
public class RepositorioDeClientesMongo implements RepositorioDeClientes {

    public static final String COLECAO = "clientes";

    private final MongoTemplate mongo;

    public RepositorioDeClientesMongo(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    @Override
    public Cliente salvar(Cliente cliente) {
        Cliente comIdentificador = cliente.comId(IdentificadorMongo.garantir(cliente.id()));
        mongo.save(comIdentificador, COLECAO);
        return comIdentificador;
    }

    @Override
    public Optional<Cliente> buscarPorId(String id) {
        return Optional.ofNullable(mongo.findById(id, Cliente.class, COLECAO));
    }

    @Override
    public Optional<Cliente> buscarPorEmail(Email email) {
        return Optional.ofNullable(mongo.findOne(query(where("email").is(email.endereco())), Cliente.class, COLECAO));
    }

    @Override
    public boolean existeComEmail(Email email) {
        return mongo.exists(query(where("email").is(email.endereco())), Cliente.class, COLECAO);
    }

    @Override
    public boolean existeComCpf(Cpf cpf) {
        return mongo.exists(query(where("cpf").is(cpf.numero())), Cliente.class, COLECAO);
    }
}
