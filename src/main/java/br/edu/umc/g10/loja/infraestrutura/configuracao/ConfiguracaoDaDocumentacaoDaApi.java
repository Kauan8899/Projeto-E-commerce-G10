package br.edu.umc.g10.loja.infraestrutura.configuracao;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Título, descrição e esquema de autenticação (HTTP Basic) exibidos no Swagger UI em {@code /swagger-ui.html}. */
@Configuration(proxyBeanMethods = false)
public class ConfiguracaoDaDocumentacaoDaApi {

    static final String ESQUEMA_HTTP_BASIC = "httpBasic";

    @Bean
    OpenAPI documentacaoDaApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("G10 Store — API REST")
                        .version("v1")
                        .description("Catálogo, cadastro de clientes e pedidos da loja G10. "
                                + "Use o e-mail e a senha de uma conta (HTTP Basic) nas rotas protegidas."))
                .components(new Components().addSecuritySchemes(ESQUEMA_HTTP_BASIC,
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_HTTP_BASIC));
    }
}
