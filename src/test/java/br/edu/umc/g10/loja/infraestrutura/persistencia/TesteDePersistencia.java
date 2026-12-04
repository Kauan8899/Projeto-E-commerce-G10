package br.edu.umc.g10.loja.infraestrutura.persistencia;

import br.edu.umc.g10.loja.ContainerDoMongoParaTestes;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.context.annotation.Import;

/**
 * Configuração comum dos testes de persistência: sobe só a camada do MongoDB (sem web e sem segurança),
 * com os conversores e os três adaptadores, apontando para o MongoDB do Testcontainers.
 * Usar a mesma anotação em todas as classes permite que o Spring reaproveite o contexto e o contêiner.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@DataMongoTest
@Import({ContainerDoMongoParaTestes.class, ConfiguracaoDoMongo.class, RepositorioDeClientesMongo.class,
        RepositorioDeProdutosMongo.class, RepositorioDePedidosMongo.class, CriadorDeIndices.class})
public @interface TesteDePersistencia {
}
