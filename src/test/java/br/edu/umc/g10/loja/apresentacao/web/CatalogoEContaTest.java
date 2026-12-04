package br.edu.umc.g10.loja.apresentacao.web;

import static br.edu.umc.g10.loja.BancoDeTeste.CLIENTE;
import static br.edu.umc.g10.loja.BancoDeTeste.SENHA;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import br.edu.umc.g10.loja.BancoDeTeste;
import br.edu.umc.g10.loja.DadosDeTeste;
import br.edu.umc.g10.loja.TesteDeIntegracao;
import br.edu.umc.g10.loja.dominio.cliente.Email;
import br.edu.umc.g10.loja.dominio.cliente.RepositorioDeClientes;
import br.edu.umc.g10.loja.dominio.compartilhado.Pagina;
import br.edu.umc.g10.loja.dominio.produto.RepositorioDeProdutos;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@TesteDeIntegracao
class CatalogoEContaTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private BancoDeTeste banco;

    @Autowired
    private RepositorioDeProdutos produtos;

    @Autowired
    private RepositorioDeClientes clientes;

    @Autowired
    private PasswordEncoder codificador;

    @BeforeEach
    void prepararBanco() {
        banco.recomecarComClienteEAdministrador();
        produtos.salvar(DadosDeTeste.produto("a", "Mouse gamer", "89.90", null, 10).comId(null));
        produtos.salvar(DadosDeTeste.produto("b", "Teclado", "199.90", null, 0).comId(null));
    }

    @Test
    void visitanteVeOCatalogoEABusca() throws Exception {
        Map<String, Object> vitrine = mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("catalogo"))
                .andExpect(model().attribute("busca", ""))
                .andExpect(model().attribute("quantidadeNoCarrinho", 0))
                .andReturn().getModelAndView().getModel();
        Map<String, Object> busca = mvc.perform(get("/").param("busca", "teclado").param("pagina", "-4"))
                .andReturn().getModelAndView().getModel();

        assertThat(((Pagina<?>) vitrine.get("pagina")).totalDeItens()).isEqualTo(2);
        assertThat(((Pagina<?>) busca.get("pagina")).itens()).hasSize(1);
    }

    @Test
    void telasDeEntrarECadastroSaoPublicas() throws Exception {
        mvc.perform(get("/entrar")).andExpect(status().isOk()).andExpect(view().name("entrar"));
        mvc.perform(get("/cadastro"))
                .andExpect(view().name("cadastro"))
                .andExpect(model().attribute("formulario", FormularioDeCadastro.vazio()))
                .andExpect(model().attributeExists("tiposDeEndereco"));
    }

    @Test
    void cadastroValidoCriaAContaELevaParaOLogin() throws Exception {
        mvc.perform(cadastro().param("senha", SENHA).param("confirmacaoDaSenha", SENHA).param("aceitaComunicacoes", "true"))
                .andExpect(redirectedUrl("/entrar?cadastrado"));

        assertThat(clientes.buscarPorEmail(new Email("joao@example.com")).orElseThrow().aceitaComunicacoes()).isTrue();
    }

    @Test
    void cadastroRecusadoVoltaParaATelaComOsDadosEOErro() throws Exception {
        Map<String, Object> tela = mvc.perform(cadastro().param("senha", SENHA).param("confirmacaoDaSenha", "outraSenha1"))
                .andExpect(status().isOk())
                .andExpect(view().name("cadastro"))
                .andExpect(model().attribute("erro", "A confirmação não confere com a senha."))
                .andReturn().getModelAndView().getModel();

        FormularioDeCadastro formularioDevolvido = (FormularioDeCadastro) tela.get("formulario");
        assertThat(formularioDevolvido.nome()).isEqualTo("João Souza");
        assertThat(formularioDevolvido.aceitaComunicacoes()).isNull();
        assertThat(clientes.existeComEmail(new Email("joao@example.com"))).isFalse();
    }

    @Test
    void clienteAlteraASenhaQuandoASenhaAtualConfere() throws Exception {
        mvc.perform(get("/conta/senha").with(user(CLIENTE))).andExpect(view().name("alterar-senha"));

        mvc.perform(trocaDeSenha(SENHA)).andExpect(redirectedUrl("/conta/senha?alterada"));

        String novaSenhaGravada = clientes.buscarPorEmail(new Email(CLIENTE)).orElseThrow().senhaCriptografada();
        assertThat(codificador.matches("novaSenha456", novaSenhaGravada)).isTrue();
    }

    @Test
    void senhaAtualErradaMantemATelaComOErro() throws Exception {
        mvc.perform(trocaDeSenha("senhaErrada"))
                .andExpect(view().name("alterar-senha"))
                .andExpect(model().attribute("erro", "A senha atual não confere."));
    }

    private static MockHttpServletRequestBuilder cadastro() {
        return post("/cadastro").with(csrf())
                .param("nome", "João Souza").param("cpf", "390.533.447-05").param("email", "joao@example.com")
                .param("telefone", "11988887777").param("dataNascimento", "1998-03-20")
                .param("destinatario", "João Souza").param("cep", "08780-911").param("logradouro", "Rua A")
                .param("numero", "15").param("bairro", "Centro").param("cidade", "Mogi das Cruzes").param("uf", "SP")
                .param("tipoDeEndereco", "RESIDENCIAL");
    }

    private static MockHttpServletRequestBuilder trocaDeSenha(String senhaAtual) {
        return post("/conta/senha").with(csrf()).with(user(CLIENTE))
                .param("senhaAtual", senhaAtual).param("novaSenha", "novaSenha456").param("confirmacao", "novaSenha456");
    }
}
