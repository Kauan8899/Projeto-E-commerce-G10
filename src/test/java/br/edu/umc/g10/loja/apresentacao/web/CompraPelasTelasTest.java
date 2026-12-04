package br.edu.umc.g10.loja.apresentacao.web;

import static br.edu.umc.g10.loja.BancoDeTeste.CLIENTE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import br.edu.umc.g10.loja.BancoDeTeste;
import br.edu.umc.g10.loja.DadosDeTeste;
import br.edu.umc.g10.loja.TesteDeIntegracao;
import br.edu.umc.g10.loja.dominio.entrega.AdicionalDeEntrega;
import br.edu.umc.g10.loja.dominio.entrega.ModalidadeDeEntrega;
import br.edu.umc.g10.loja.dominio.entrega.SelecaoDeEntrega;
import br.edu.umc.g10.loja.dominio.pedido.Pagamento;
import br.edu.umc.g10.loja.dominio.pedido.Pedido;
import br.edu.umc.g10.loja.dominio.produto.Produto;
import br.edu.umc.g10.loja.dominio.produto.RepositorioDeProdutos;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Percorre a compra pelas telas, como um cliente no navegador: a mesma sessão guarda o carrinho. */
@TesteDeIntegracao
class CompraPelasTelasTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private BancoDeTeste banco;

    @Autowired
    private RepositorioDeProdutos produtos;

    private final MockHttpSession sessao = new MockHttpSession();
    private Produto monitor;
    private Produto webcamEsgotada;

    @BeforeEach
    void prepararBanco() {
        banco.recomecarComClienteEAdministrador();
        monitor = produtos.salvar(DadosDeTeste.produto("m", "Monitor", "100.00", null, 5).comId(null));
        webcamEsgotada = produtos.salvar(DadosDeTeste.produto("w", "Webcam", "150.00", null, 0).comId(null));
    }

    @Test
    void carrinhoVazioNaoTemPreviaEOCheckoutVoltaParaOCarrinho() throws Exception {
        mvc.perform(comoCliente(get("/carrinho")))
                .andExpect(view().name("carrinho"))
                .andExpect(model().attributeDoesNotExist("previa"))
                .andExpect(model().attributeExists("modalidades", "adicionais", "entrega"));
        mvc.perform(comoCliente(get("/checkout"))).andExpect(redirectedUrl("/carrinho"));
    }

    @Test
    void adicionarAlterarERemoverItensUsamOsComandosDoCarrinho() throws Exception {
        mvc.perform(comoCliente(post("/carrinho/adicionar")).param("produtoId", monitor.id()))
                .andExpect(redirectedUrl("/carrinho"));
        mvc.perform(comoCliente(post("/carrinho/alterar")).param("produtoId", monitor.id()).param("quantidade", "3"))
                .andExpect(redirectedUrl("/carrinho"));

        mvc.perform(comoCliente(get("/carrinho")))
                .andExpect(model().attribute("quantidadeNoCarrinho", 3))
                .andExpect(model().attributeExists("previa"));

        mvc.perform(comoCliente(post("/carrinho/remover")).param("produtoId", monitor.id()));
        mvc.perform(comoCliente(get("/carrinho"))).andExpect(model().attribute("quantidadeNoCarrinho", 0));
    }

    @Test
    void produtoEsgotadoNaoEntraNoCarrinhoEOAvisoApareceNaTela() throws Exception {
        mvc.perform(comoCliente(post("/carrinho/adicionar")).param("produtoId", webcamEsgotada.id()))
                .andExpect(redirectedUrl("/carrinho"))
                .andExpect(flash().attribute("erro", "Estoque insuficiente para Webcam: restam 0 unidade(s)."));
    }

    @Test
    void produtoInexistenteMostraAPaginaDeNaoEncontrado() throws Exception {
        mvc.perform(comoCliente(post("/carrinho/adicionar")).param("produtoId", "000000000000000000000000"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("mensagem", "Produto não encontrado."));
    }

    @Test
    void escolhaDeEntregaDefineAModalidadeEOsAdicionais() throws Exception {
        mvc.perform(comoCliente(post("/carrinho/entrega")).param("modalidade", "EXPRESSA")
                        .param("adicionais", "SEGURO_CONTRA_ROUBOS", "EMBALAGEM_PARA_PRESENTE"))
                .andExpect(redirectedUrl("/carrinho"));
        mvc.perform(comoCliente(get("/carrinho"))).andExpect(model().attribute("entrega",
                new SelecaoDeEntrega(ModalidadeDeEntrega.EXPRESSA,
                        Set.of(AdicionalDeEntrega.SEGURO_CONTRA_ROUBOS, AdicionalDeEntrega.EMBALAGEM_PARA_PRESENTE))));

        mvc.perform(comoCliente(post("/carrinho/entrega")).param("modalidade", "NORMAL"));
        mvc.perform(comoCliente(get("/carrinho"))).andExpect(model().attribute("entrega", SelecaoDeEntrega.PADRAO));
    }

    @Test
    void checkoutFinalizaACompraEsvaziaOCarrinhoEMostraOComprovante() throws Exception {
        mvc.perform(comoCliente(post("/carrinho/adicionar")).param("produtoId", monitor.id()));
        mvc.perform(comoCliente(get("/checkout")))
                .andExpect(view().name("checkout"))
                .andExpect(model().attribute("chavePix", Pagamento.CHAVE_PIX_DA_LOJA))
                .andExpect(model().attributeExists("previa"));

        MvcResult compra = mvc.perform(comoCliente(post("/checkout")).param("observacoes", "Entregar à tarde"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        String comprovante = compra.getResponse().getRedirectedUrl();

        assertThat(comprovante).startsWith("/pedidos/").endsWith("?confirmado");
        assertThat(produtos.buscarPorId(monitor.id()).orElseThrow().estoque().quantidadeDisponivel()).isEqualTo(4);
        mvc.perform(comoCliente(get("/carrinho"))).andExpect(model().attribute("quantidadeNoCarrinho", 0));
        mvc.perform(comoCliente(get("/pedidos")))
                .andExpect(view().name("pedidos"))
                .andExpect(model().attribute("pedidos", hasSize(1)));
        Pedido pedido = (Pedido) mvc.perform(comoCliente(get(comprovante.replace("?confirmado", ""))))
                .andExpect(view().name("pedido"))
                .andReturn().getModelAndView().getModel().get("pedido");

        assertThat(pedido.numero()).startsWith("G10-");
        assertThat(pedido.observacoes()).isEqualTo("Entregar à tarde");
    }

    @Test
    void checkoutRecusadoVoltaParaOCarrinhoComOAviso() throws Exception {
        mvc.perform(comoCliente(post("/checkout")))
                .andExpect(redirectedUrl("/carrinho"))
                .andExpect(flash().attribute("erro", "O carrinho está vazio."));
    }

    @Test
    void pedidoDeOutroClienteOuInexistenteNaoEhEncontrado() throws Exception {
        mvc.perform(comoCliente(get("/pedidos/000000000000000000000000")))
                .andExpect(status().isNotFound())
                .andExpect(model().attribute("mensagem", "Pedido não encontrado."));
    }

    private MockHttpServletRequestBuilder comoCliente(MockHttpServletRequestBuilder requisicao) {
        return requisicao.session(sessao).with(user(CLIENTE)).with(csrf());
    }
}
