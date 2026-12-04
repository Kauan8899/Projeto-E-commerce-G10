package br.edu.umc.g10.loja.infraestrutura.configuracao;

import br.edu.umc.g10.loja.dominio.pedido.Pedido;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Beans gerais da aplicação. */
@Configuration(proxyBeanMethods = false)
public class ConfiguracaoDaAplicacao {

    /**
     * Relógio no fuso horário da loja. Os serviços recebem o relógio por injeção em vez de chamar
     * {@code Instant.now()} diretamente, o que permite testes com datas fixas.
     */
    @Bean
    Clock relogio() {
        return Clock.system(Pedido.FUSO_HORARIO_DA_LOJA);
    }
}
