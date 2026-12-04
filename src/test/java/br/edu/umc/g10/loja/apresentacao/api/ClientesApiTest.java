package br.edu.umc.g10.loja.apresentacao.api;

import static br.edu.umc.g10.loja.BancoDeTeste.CLIENTE;
import static br.edu.umc.g10.loja.BancoDeTeste.SENHA;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.umc.g10.loja.BancoDeTeste;
import br.edu.umc.g10.loja.TesteDeIntegracao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@TesteDeIntegracao
class ClientesApiTest {

    private static final String NOVO_CLIENTE = """
            {"nome":"João Souza","cpf":"390.533.447-05","email":"Joao@Example.com","telefone":"(11) 98888-7777",
             "dataNascimento":"1998-03-20","senha":"senhaForte123","confirmacaoDaSenha":"senhaForte123",
             "aceitaComunicacoes":true,
             "endereco":{"destinatario":"João Souza","cep":"08780-911","logradouro":"Rua das Flores","numero":"15",
                         "complemento":null,"bairro":"Centro","cidade":"Mogi das Cruzes","uf":"SP",
                         "pontoDeReferencia":null,"tipo":"RESIDENCIAL"}}
            """;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private BancoDeTeste banco;

    @BeforeEach
    void prepararBanco() {
        banco.recomecarComClienteEAdministrador();
    }

    @Test
    void cadastroPublicoCriaAContaSemExporASenha() throws Exception {
        mvc.perform(json(post("/api/v1/clientes")).content(NOVO_CLIENTE))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/v1/clientes/eu"))
                .andExpect(jsonPath("$.email").value("joao@example.com"))
                .andExpect(jsonPath("$.cpf").value("390.533.447-05"))
                .andExpect(jsonPath("$.papel").value("CLIENTE"))
                .andExpect(jsonPath("$.endereco.cep").value("08780-911"))
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.senhaCriptografada").doesNotExist());
    }

    @Test
    void emailJaCadastradoEhConflito() throws Exception {
        mvc.perform(json(post("/api/v1/clientes")).content(NOVO_CLIENTE.replace("Joao@Example.com", CLIENTE)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Já existe uma conta com este e-mail."));
    }

    @Test
    void menorDeIdadeNaoPodeSeCadastrar() throws Exception {
        mvc.perform(json(post("/api/v1/clientes")).content(NOVO_CLIENTE.replace("1998-03-20", "2015-01-01")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("É preciso ter 18 anos ou mais para comprar na loja."));
    }

    @Test
    void enderecoIncompletoEhRequisicaoInvalida() throws Exception {
        mvc.perform(json(post("/api/v1/clientes")).content(NOVO_CLIENTE.replace("\"uf\":\"SP\"", "\"uf\":\"\"")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos['endereco.uf']").exists());
    }

    @Test
    void clienteAutenticadoVeOProprioPerfil() throws Exception {
        mvc.perform(get("/api/v1/clientes/eu").with(httpBasic(CLIENTE, SENHA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Maria Silva"))
                .andExpect(jsonPath("$.telefone").value("(11) 98765-4321"));
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder requisicao) {
        return requisicao.contentType(MediaType.APPLICATION_JSON);
    }
}
