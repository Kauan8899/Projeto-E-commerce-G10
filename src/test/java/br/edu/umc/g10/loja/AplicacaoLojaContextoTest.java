package br.edu.umc.g10.loja;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;

/** Garante que todas as peças da aplicação se conectam quando o Spring Boot sobe com um MongoDB real. */
@SpringBootTest
@Import(ContainerDoMongoParaTestes.class)
class AplicacaoLojaContextoTest {

    @Autowired
    private ApplicationContext contexto;

    @Test
    void deveCarregarOContextoCompletoDaAplicacao() {
        assertThat(contexto.getBean(AplicacaoLoja.class)).isNotNull();
    }
}
