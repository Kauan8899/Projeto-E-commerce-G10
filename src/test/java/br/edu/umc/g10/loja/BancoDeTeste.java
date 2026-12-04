package br.edu.umc.g10.loja;

import br.edu.umc.g10.loja.dominio.cliente.RepositorioDeClientes;
import br.edu.umc.g10.loja.infraestrutura.persistencia.RepositorioDeClientesMongo;
import br.edu.umc.g10.loja.infraestrutura.persistencia.RepositorioDePedidosMongo;
import br.edu.umc.g10.loja.infraestrutura.persistencia.RepositorioDeProdutosMongo;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Prepara o MongoDB dos testes de integração: esvazia as coleções (mantendo os índices) e cadastra a cliente
 * Maria e o administrador, ambos com a senha {@link #SENHA}.
 */
@TestComponent
public class BancoDeTeste {

    public static final String SENHA = "senhaForte123";
    public static final String CLIENTE = "maria@example.com";
    public static final String ADMINISTRADOR = "admin@example.com";

    private final MongoTemplate mongo;
    private final RepositorioDeClientes clientes;
    private final PasswordEncoder codificador;

    public BancoDeTeste(MongoTemplate mongo, RepositorioDeClientes clientes, PasswordEncoder codificador) {
        this.mongo = mongo;
        this.clientes = clientes;
        this.codificador = codificador;
    }

    public void recomecarComClienteEAdministrador() {
        mongo.remove(new Query(), RepositorioDeClientesMongo.COLECAO);
        mongo.remove(new Query(), RepositorioDeProdutosMongo.COLECAO);
        mongo.remove(new Query(), RepositorioDePedidosMongo.COLECAO);
        clientes.salvar(DadosDeTeste.cliente().comId(null).comSenha(codificador.encode(SENHA)));
        clientes.salvar(DadosDeTeste.administrador().comId(null).comSenha(codificador.encode(SENHA)));
    }
}
