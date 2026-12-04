package br.edu.umc.g10.loja.infraestrutura.seguranca;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

/**
 * Respostas 401 e 403 da API no mesmo formato {@code application/problem+json} (RFC 9457) usado pelos
 * demais erros, para que o cliente da API trate todos os erros do mesmo jeito.
 */
@Component
public class RespostasDeSegurancaDaApi implements AuthenticationEntryPoint, AccessDeniedHandler {

    static final String DESAFIO_HTTP_BASIC = "Basic realm=\"G10 Store\"";

    @Override
    public void commence(HttpServletRequest requisicao, HttpServletResponse resposta,
                         AuthenticationException falhaDeAutenticacao) throws IOException {
        resposta.setHeader(HttpHeaders.WWW_AUTHENTICATE, DESAFIO_HTTP_BASIC);
        escrever(resposta, HttpStatus.UNAUTHORIZED, "Não autenticado",
                "Informe e-mail e senha (HTTP Basic) para acessar este recurso.");
    }

    @Override
    public void handle(HttpServletRequest requisicao, HttpServletResponse resposta,
                       AccessDeniedException acessoNegado) throws IOException {
        escrever(resposta, HttpStatus.FORBIDDEN, "Acesso negado", "Seu perfil não tem permissão para este recurso.");
    }

    private static void escrever(HttpServletResponse resposta, HttpStatus status, String titulo, String detalhe)
            throws IOException {
        resposta.setStatus(status.value());
        resposta.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        resposta.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resposta.getWriter().write("""
                {"type":"about:blank","title":"%s","status":%d,"detail":"%s"}"""
                .formatted(titulo, status.value(), detalhe));
    }
}
