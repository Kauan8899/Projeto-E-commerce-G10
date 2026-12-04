package br.edu.umc.g10.loja;

import static org.mockito.Mockito.mockStatic;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

class AplicacaoLojaTest {

    @Test
    void deveIniciarOSpringBootComOsArgumentosRecebidos() {
        String[] argumentos = {"--server.port=0"};
        try (MockedStatic<SpringApplication> spring = mockStatic(SpringApplication.class)) {
            AplicacaoLoja.main(argumentos);

            spring.verify(() -> SpringApplication.run(AplicacaoLoja.class, argumentos));
        }
    }
}
