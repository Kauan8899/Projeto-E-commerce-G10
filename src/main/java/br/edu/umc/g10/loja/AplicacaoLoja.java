package br.edu.umc.g10.loja;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada da G10 Store. Inicia o Spring Boot, que sobe o Tomcat embarcado,
 * conecta ao MongoDB e registra a configuração do Spring Security.
 */
@SpringBootApplication
public class AplicacaoLoja {

    public static void main(String[] argumentos) {
        SpringApplication.run(AplicacaoLoja.class, argumentos);
    }
}
