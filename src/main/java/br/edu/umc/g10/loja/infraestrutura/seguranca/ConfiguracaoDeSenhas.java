package br.edu.umc.g10.loja.infraestrutura.seguranca;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Define o algoritmo de senhas: BCrypt, com prefixo {@code {bcrypt}} para permitir trocar de algoritmo no futuro. */
@Configuration(proxyBeanMethods = false)
public class ConfiguracaoDeSenhas {

    @Bean
    PasswordEncoder codificadorDeSenhas() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
