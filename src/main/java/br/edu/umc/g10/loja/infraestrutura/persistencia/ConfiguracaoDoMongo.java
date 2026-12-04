package br.edu.umc.g10.loja.infraestrutura.persistencia;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;

/** Registra no Spring Data MongoDB os conversores dos objetos de valor do domínio. */
@Configuration(proxyBeanMethods = false)
public class ConfiguracaoDoMongo {

    @Bean
    MongoCustomConversions conversoesPersonalizadas() {
        return ConversoresDoMongo.todos();
    }
}
