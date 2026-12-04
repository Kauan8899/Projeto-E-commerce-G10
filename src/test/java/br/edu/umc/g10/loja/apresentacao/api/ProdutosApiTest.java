package br.edu.umc.g10.loja.apresentacao.api;

import static br.edu.umc.g10.loja.BancoDeTeste.ADMINISTRADOR;
import static br.edu.umc.g10.loja.BancoDeTeste.SENHA;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
class ProdutosApiTest {

    private static final String PRODUTO_VALIDO = """
            {"sku":"CAB-001","nome":"Cabo HDMI","descricao":"Cabo HDMI 2.1 de 2 metros","categoria":"VIDEO",
             "marca":"Visio","modelo":"H21-2M","preco":49.90,"precoPromocional":null,"pesoEmGramas":120,
             "garantiaEmMeses":6,"imagem":null,"ativo":true,"quantidadeDisponivel":30,"quantidadeReservada":0,
             "quantidadeMinima":5,"quantidadeMaxima":100,"localizacao":"C-03","lote":"LOTE-1","custoMedioUnitario":20.00}
            """;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private BancoDeTeste banco;

    @Autowired
    private RepositorioDeProdutos produtos;

    private Produto mouse;

    @BeforeEach
    void prepararCatalogo() {
        banco.recomecarComClienteEAdministrador();
        mouse = produtos.salvar(DadosDeTeste.produto("a", "Mouse gamer", "89.90", "79.90", 10).comId(null));
        produtos.salvar(DadosDeTeste.produto("b", "Teclado", "199.90", null, 5).comId(null));
    }

    @Test
    void buscaPublicaDevolvePaginaSemDadosInternosDoEstoque() throws Exception {
        mvc.perform(get("/api/v1/produtos").param("busca", "mouse").param("tamanho", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDeItens").value(1))
                .andExpect(jsonPath("$.totalDePaginas").value(1))
                .andExpect(jsonPath("$.tamanho").value(5))
                .andExpect(jsonPath("$.itens[0].nome").value("Mouse gamer"))
                .andExpect(jsonPath("$.itens[0].precoDeVenda").value(79.9))
                .andExpect(jsonPath("$.itens[0].emPromocao").value(true))
                .andExpect(jsonPath("$.itens[0].situacaoDoEstoque").value("NORMAL"))
                .andExpect(jsonPath("$.itens[0].custoMedioUnitario").doesNotExist());
    }

    @Test
    void tamanhoDePaginaForaDoLimiteEhRequisicaoInvalida() throws Exception {
        mvc.perform(get("/api/v1/produtos").param("tamanho", "500"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Requisição inválida"));
    }

    @Test
    void detalhaUmProdutoOuRespondeNaoEncontrado() throws Exception {
        mvc.perform(get("/api/v1/produtos/{id}", mouse.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("SKU-A"))
                .andExpect(jsonPath("$.precoPromocional").value(79.9));
        mvc.perform(get("/api/v1/produtos/{id}", "000000000000000000000000"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Produto não encontrado."));
    }

    @Test
    void administradorCadastraProdutoEPegaOEnderecoNoLocation() throws Exception {
        String location = mvc.perform(comoAdministrador(post("/api/v1/produtos")).content(PRODUTO_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("http://localhost/api/v1/produtos/")))
                .andExpect(jsonPath("$.sku").value("CAB-001"))
                .andExpect(jsonPath("$.precoPromocional").doesNotExist())
                .andExpect(jsonPath("$.quantidadeParaVenda").value(30))
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(get(location)).andExpect(status().isOk()).andExpect(jsonPath("$.nome").value("Cabo HDMI"));
    }

    @Test
    void skuRepetidoEhConflito() throws Exception {
        mvc.perform(comoAdministrador(post("/api/v1/produtos")).content(PRODUTO_VALIDO.replace("CAB-001", "SKU-A")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Já existe um produto com o SKU SKU-A."));
    }

    @Test
    void camposAusentesSaoListadosNaResposta() throws Exception {
        mvc.perform(comoAdministrador(post("/api/v1/produtos")).content("{\"nome\":\"Sem SKU\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.sku").exists())
                .andExpect(jsonPath("$.campos.preco").exists())
                .andExpect(jsonPath("$.campos.nome").doesNotExist());
    }

    @Test
    void regraDeNegocioVioladaEhEntidadeImprocessavel() throws Exception {
        String promocaoMaiorQueOPreco = PRODUTO_VALIDO.replace("\"precoPromocional\":null", "\"precoPromocional\":99");

        mvc.perform(comoAdministrador(post("/api/v1/produtos")).content(promocaoMaiorQueOPreco))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.title").value("Regra de negócio violada"));
    }

    @Test
    void jsonMalformadoEhRequisicaoInvalida() throws Exception {
        mvc.perform(comoAdministrador(post("/api/v1/produtos")).content("{\"categoria\":\"INEXISTENTE\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail")
                        .value("O corpo da requisição não é um JSON válido ou tem valores de tipo errado."));
    }

    @Test
    void administradorAtualizaEExcluiProduto() throws Exception {
        mvc.perform(comoAdministrador(put("/api/v1/produtos/{id}", mouse.id()))
                        .content(PRODUTO_VALIDO.replace("Cabo HDMI", "Cabo HDMI premium")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(mouse.id()))
                .andExpect(jsonPath("$.nome").value("Cabo HDMI premium"));

        mvc.perform(comoAdministrador(delete("/api/v1/produtos/{id}", mouse.id()))).andExpect(status().isNoContent());
        mvc.perform(comoAdministrador(delete("/api/v1/produtos/{id}", mouse.id()))).andExpect(status().isNotFound());
    }

    private static MockHttpServletRequestBuilder comoAdministrador(MockHttpServletRequestBuilder requisicao) {
        return requisicao.with(httpBasic(ADMINISTRADOR, SENHA)).contentType(MediaType.APPLICATION_JSON);
    }
}
