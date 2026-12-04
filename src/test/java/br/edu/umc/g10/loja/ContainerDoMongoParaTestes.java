package br.edu.umc.g10.loja;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.mongodb.MongoDBContainer;

/**
 * Sobe um MongoDB real em contêiner Docker para os testes que precisam do banco.
 * O {@link ServiceConnection} faz o Spring Boot apontar a conexão para esse contêiner.
 */
@TestConfiguration(proxyBeanMethods = false)
public class ContainerDoMongoParaTestes {

    @Bean
    @ServiceConnection
    MongoDBContainer containerDoMongo() {
        return new MongoDBContainer("mongo:8.0");
    }
}
