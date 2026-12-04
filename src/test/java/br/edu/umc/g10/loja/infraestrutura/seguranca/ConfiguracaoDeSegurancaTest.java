package br.edu.umc.g10.loja.infraestrutura.seguranca;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.umc.g10.loja.BancoDeTeste;
import br.edu.umc.g10.loja.TesteDeIntegracao;
import br.edu.umc.g10.loja.dominio.cliente.Email;
import br.edu.umc.g10.loja.dominio.cliente.RepositorioDeClientes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultMatcher;

@TesteDeIntegracao
class ConfiguracaoDeSegurancaTest {

    private static final String SENHA = BancoDeTeste.SENHA;
    private static final String CLIENTE = BancoDeTeste.CLIENTE;
    private static final String ADMINISTRADOR = BancoDeTeste.ADMINISTRADOR;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private RepositorioDeClientes clientes;

    @Autowired
    private BancoDeTeste banco;

    @BeforeEach
    void cadastrarClienteEAdministrador() {
        banco.recomecarComClienteEAdministrador();
    }

    @Test
    void apiSemCredencialRespondeNaoAutenticadoNoFormatoProblemDetail() throws Exception {
        mvc.perform(get("/api/v1/pedidos"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", RespostasDeSegurancaDaApi.DESAFIO_HTTP_BASIC))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.title").value("Não autenticado"));
    }

    @Test
    void apiComSenhaErradaRespondeNaoAutenticado() throws Exception {
        mvc.perform(get("/api/v1/pedidos").with(httpBasic(CLIENTE, "senhaErrada")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void clienteNaoPodeAlterarOCatalogoPelaApi() throws Exception {
        mvc.perform(post("/api/v1/produtos").with(httpBasic(CLIENTE, SENHA)))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.title").value("Acesso negado"));
    }

    @Test
    void administradorPassaPelaSegurancaParaAlterarOCatalogo() throws Exception {
        mvc.perform(post("/api/v1/produtos").with(httpBasic(ADMINISTRADOR, SENHA)))
                .andExpect(passouPelaSeguranca());
    }

    @Test
    void consultaDeProdutosECriacaoDeContaSaoPublicasESemSessao() throws Exception {
        MvcResult consulta = mvc.perform(get("/api/v1/produtos")).andExpect(passouPelaSeguranca()).andReturn();
        mvc.perform(post("/api/v1/clientes")).andExpect(passouPelaSeguranca());

        assertThat(consulta.getRequest().getSession(false)).isNull();
    }

    @Test
    void telaProtegidaSemLoginLevaParaATelaDeEntrar() throws Exception {
        mvc.perform(get("/pedidos"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/entrar"));
    }

    @Test
    void telaDeEntrarAbreComQualquerAvisoNaUrl() throws Exception {
        for (String aviso : new String[] {"", "?erro", "?saiu", "?cadastrado"}) {
            mvc.perform(get("/entrar" + aviso)).andExpect(status().isOk());
        }
    }

    @Test
    void loginPelaTelaAutenticaRegistraOAcessoEVoltaParaOCatalogo() throws Exception {
        mvc.perform(formLogin("/entrar").user("email", CLIENTE).password("senha", SENHA))
                .andExpect(redirectedUrl("/"))
                .andExpect(authenticated().withUsername(CLIENTE).withRoles("CLIENTE"));

        assertThat(clientes.buscarPorEmail(new Email(CLIENTE)).orElseThrow().dataUltimoAcesso()).isNotNull();
    }

    @Test
    void loginComSenhaErradaVoltaParaATelaComErro() throws Exception {
        mvc.perform(formLogin("/entrar").user("email", CLIENTE).password("senha", "senhaErrada"))
                .andExpect(redirectedUrl("/entrar?erro"))
                .andExpect(unauthenticated());
    }

    @Test
    void formularioSemTokenCsrfEhRecusado() throws Exception {
        mvc.perform(post("/entrar").param("email", CLIENTE).param("senha", SENHA))
                .andExpect(status().isForbidden())
                .andExpect(unauthenticated());
    }

    @Test
    void sairEncerraASessaoEVoltaParaATelaDeEntrar() throws Exception {
        mvc.perform(post("/sair").with(csrf()).with(user(CLIENTE)))
                .andExpect(redirectedUrl("/entrar?saiu"))
                .andExpect(unauthenticated());
    }

    @Test
    void paginasPublicasSaemComOsCabecalhosDeSeguranca() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Security-Policy", ConfiguracaoDeSeguranca.POLITICA_DE_CONTEUDO))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
    }

    /** O pedido pode até falhar depois (rota ou corpo inválido), mas não foi barrado por autenticação ou permissão. */
    private static ResultMatcher passouPelaSeguranca() {
        return resultado -> assertThat(resultado.getResponse().getStatus()).isNotIn(401, 403);
    }
}
