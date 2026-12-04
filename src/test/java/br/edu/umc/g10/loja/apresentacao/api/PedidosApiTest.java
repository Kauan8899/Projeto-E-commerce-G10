package br.edu.umc.g10.loja.apresentacao.api;

import static br.edu.umc.g10.loja.BancoDeTeste.ADMINISTRADOR;
import static br.edu.umc.g10.loja.BancoDeTeste.CLIENTE;
import static br.edu.umc.g10.loja.BancoDeTeste.SENHA;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.umc.g10.loja.BancoDeTeste;
import br.edu.umc.g10.loja.DadosDeTeste;
import br.edu.umc.g10.loja.TesteDeIntegracao;
import br.edu.umc.g10.loja.dominio.produto.Produto;
import br.edu.umc.g10.loja.dominio.produto.RepositorioDeProdutos;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@TesteDeIntegracao
class PedidosApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private BancoDeTeste banco;

    @Autowired
    private RepositorioDeProdutos produtos;

    private Produto monitor;

    @BeforeEach
    void prepararBanco() {
        banco.recomecarComClienteEAdministrador();
        monitor = produtos.salvar(DadosDeTeste.produto("m", "Monitor", "100.00", null, 5).comId(null));
    }

    @Test
    void simulacaoMostraOFreteDecoradoSemGravarNemBaixarEstoque() throws Exception {
        String expressaComSeguroEPresente = """
                {"itens":[{"produtoId":"%s","quantidade":2}],"modalidade":"EXPRESSA",
                 "adicionais":["EMBALAGEM_PARA_PRESENTE","SEGURO_CONTRA_QUEDAS"]}""".formatted(monitor.id());

        mvc.perform(comoCliente(post("/api/v1/pedidos/simulacao")).content(expressaComSeguroEPresente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").doesNotExist())
                .andExpect(jsonPath("$.descricaoEntrega")
                        .value("Entrega expressa, Seguro contra quedas, Embalagem para presente"))
                .andExpect(jsonPath("$.prazoEntregaEmDias").value(2))
                .andExpect(jsonPath("$.subtotal").value(200.0))
                .andExpect(jsonPath("$.valorDesconto").value(10.0))
                .andExpect(jsonPath("$.valorFrete").value(28.0))
                .andExpect(jsonPath("$.total").value(218.0));

        assertThat(produtos.buscarPorId(monitor.id()).orElseThrow().estoque().quantidadeDisponivel()).isEqualTo(5);
    }

    @Test
    void compraGravaOPedidoBaixaOEstoqueEApareceNoHistorico() throws Exception {
        String location = mvc.perform(comoCliente(post("/api/v1/pedidos")).content(pedidoNormal(3)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("http://localhost/api/v1/pedidos/")))
                .andExpect(jsonPath("$.numero").value(startsWith("G10-")))
                .andExpect(jsonPath("$.status").value("CONFIRMADO"))
                .andExpect(jsonPath("$.observacoes").value(""))
                .andExpect(jsonPath("$.itens[0].quantidade").value(3))
                .andExpect(jsonPath("$.itens[0].subtotal").value(300.0))
                .andExpect(jsonPath("$.pagamento.forma").value("PIX (simulado)"))
                .andExpect(jsonPath("$.enderecoEntrega.cidade").value("Mogi das Cruzes"))
                .andReturn().getResponse().getHeader("Location");

        assertThat(produtos.buscarPorId(monitor.id()).orElseThrow().estoque().quantidadeDisponivel()).isEqualTo(2);
        mvc.perform(comoCliente(get("/api/v1/pedidos")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(comoCliente(get(location))).andExpect(status().isOk());
        mvc.perform(get(location).with(httpBasic(ADMINISTRADOR, SENHA))).andExpect(status().isNotFound());
    }

    @Test
    void quantidadeAcimaDoEstoqueEhRegraVioladaENaoGravaNada() throws Exception {
        mvc.perform(comoCliente(post("/api/v1/pedidos")).content(pedidoNormal(9)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Estoque insuficiente para Monitor: restam 5 unidade(s)."));

        mvc.perform(comoCliente(get("/api/v1/pedidos"))).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void pedidoSemItensOuComItemInvalidoEhRequisicaoInvalida() throws Exception {
        mvc.perform(comoCliente(post("/api/v1/pedidos")).content("{\"itens\":[],\"modalidade\":\"NORMAL\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.itens").exists());
        mvc.perform(comoCliente(post("/api/v1/pedidos")).content(pedidoNormal(0)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos['itens[0].quantidade']").exists());
    }

    private String pedidoNormal(int quantidade) {
        return """
                {"itens":[{"produtoId":"%s","quantidade":%d}],"modalidade":"NORMAL","observacoes":null}"""
                .formatted(monitor.id(), quantidade);
    }

    private static MockHttpServletRequestBuilder comoCliente(MockHttpServletRequestBuilder requisicao) {
        return requisicao.with(httpBasic(CLIENTE, SENHA)).contentType(MediaType.APPLICATION_JSON);
    }
}
