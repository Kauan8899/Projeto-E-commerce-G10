package br.edu.umc.g10.loja.infraestrutura.seguranca;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Regras de acesso da loja, em duas cadeias de filtros independentes.
 *
 * <ul>
 *   <li><b>API</b> ({@code /api/**}): sem sessão, autenticação HTTP Basic e sem CSRF (não há cookie de sessão
 *   para ser explorado). Consultar produtos e criar conta são públicos; alterar o catálogo exige
 *   {@code ADMINISTRADOR}; o resto exige login.</li>
 *   <li><b>Telas</b> (todo o resto): login por formulário em {@code /entrar}, sessão trocada no login, proteção
 *   CSRF em todos os formulários e cabeçalhos de segurança, incluindo Content-Security-Policy.</li>
 * </ul>
 */
@Configuration(proxyBeanMethods = false)
public class ConfiguracaoDeSeguranca {

    static final String POLITICA_DE_CONTEUDO = "default-src 'self'; img-src 'self' data:; "
            + "style-src 'self' 'unsafe-inline'; script-src 'self'; object-src 'none'; "
            + "frame-ancestors 'none'; form-action 'self'; base-uri 'self'";

    private static final String PAPEL_ADMINISTRADOR = "ADMINISTRADOR";

    @Bean
    @Order(1)
    SecurityFilterChain cadeiaDaApi(HttpSecurity http, RespostasDeSegurancaDaApi respostas) throws Exception {
        return http
                .securityMatcher("/api/**")
                .authorizeHttpRequests(regras -> regras
                        .requestMatchers(HttpMethod.GET, "/api/v1/produtos", "/api/v1/produtos/*").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/clientes").permitAll()
                        .requestMatchers("/api/v1/produtos/**").hasRole(PAPEL_ADMINISTRADOR)
                        .anyRequest().authenticated())
                .httpBasic(basic -> basic.authenticationEntryPoint(respostas))
                .exceptionHandling(erros -> erros.authenticationEntryPoint(respostas).accessDeniedHandler(respostas))
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(AbstractHttpConfigurer::disable)
                .build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain cadeiaDasTelas(HttpSecurity http, TratadorDeLoginBemSucedido tratadorDeLogin)
            throws Exception {
        return http
                .authorizeHttpRequests(regras -> regras
                        .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/", "/entrar", "/cadastro", "/css/**", "/imagens/**",
                                "/actuator/health", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**")
                        .permitAll()
                        .requestMatchers(HttpMethod.POST, "/cadastro").permitAll()
                        .anyRequest().authenticated())
                .formLogin(login -> login
                        .loginPage("/entrar")
                        .usernameParameter("email")
                        .passwordParameter("senha")
                        .successHandler(tratadorDeLogin)
                        .failureUrl("/entrar?erro")
                        .permitAll())
                .logout(saida -> saida.logoutUrl("/sair").logoutSuccessUrl("/entrar?saiu"))
                .headers(cabecalhos -> cabecalhos
                        .contentSecurityPolicy(politica -> politica.policyDirectives(POLITICA_DE_CONTEUDO)))
                .build();
    }
}
