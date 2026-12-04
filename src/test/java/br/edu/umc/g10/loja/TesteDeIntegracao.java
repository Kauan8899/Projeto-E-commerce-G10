package br.edu.umc.g10.loja;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;

/**
 * Sobe a aplicação inteira (segurança, API, telas e MongoDB do Testcontainers) e disponibiliza o {@code MockMvc}
 * e o {@link BancoDeTeste}. Todas as classes com esta anotação compartilham o mesmo contexto e o mesmo contêiner.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest
@AutoConfigureMockMvc
@Import({ContainerDoMongoParaTestes.class, BancoDeTeste.class})
public @interface TesteDeIntegracao {
}
