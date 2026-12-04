package br.edu.umc.g10.loja.infraestrutura.seguranca;

import br.edu.umc.g10.loja.aplicacao.ServicoDeClientes;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

/**
 * Executado depois de um login bem-sucedido pela tela: grava a data do último acesso do cliente e o leva
 * para a página que ele tentou abrir antes do login (ou para o catálogo).
 */
@Component
public class TratadorDeLoginBemSucedido extends SavedRequestAwareAuthenticationSuccessHandler {

    private final ServicoDeClientes servicoDeClientes;

    public TratadorDeLoginBemSucedido(ServicoDeClientes servicoDeClientes) {
        this.servicoDeClientes = servicoDeClientes;
        setDefaultTargetUrl("/");
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest requisicao, HttpServletResponse resposta,
                                        Authentication autenticacao) throws ServletException, IOException {
        servicoDeClientes.registrarAcesso(autenticacao.getName());
        super.onAuthenticationSuccess(requisicao, resposta, autenticacao);
    }
}
