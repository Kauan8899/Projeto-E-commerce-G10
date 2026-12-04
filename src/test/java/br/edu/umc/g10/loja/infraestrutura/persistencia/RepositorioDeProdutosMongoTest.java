package br.edu.umc.g10.loja.infraestrutura.persistencia;

import static org.assertj.core.api.Assertions.assertThat;

import br.edu.umc.g10.loja.DadosDeTeste;
import br.edu.umc.g10.loja.dominio.compartilhado.Pagina;
import br.edu.umc.g10.loja.dominio.compartilhado.Quantidade;
import br.edu.umc.g10.loja.dominio.produto.Produto;
import br.edu.umc.g10.loja.dominio.produto.SituacaoDoEstoque;
import java.time.Instant;
import org.bson.Document;
import org.bson.types.Decimal128;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;

@TesteDePersistencia
class RepositorioDeProdutosMongoTest {

    private static final String SEM_DONO = "000000000000000000000000";

    @Autowired
    private RepositorioDeProdutosMongo repositorio;

    @Autowired
    private MongoTemplate mongo;

    @BeforeEach
    void limparColecao() {
        mongo.remove(new org.springframework.data.mongodb.core.query.Query(), RepositorioDeProdutosMongo.COLECAO);
    }

    @Test
    void gravaProdutoComEstoqueEmbutidoEPrecoDecimal() {
        Produto salvo = repositorio.salvar(DadosDeTeste.produto("p", "Teclado", "199.90", "179.90", 5).comId(null));

        assertThat(repositorio.buscarPorId(salvo.id())).contains(salvo);
        Document documento = mongo.getCollection(RepositorioDeProdutosMongo.COLECAO).find().first();
        assertThat(documento.get("preco")).isEqualTo(new Decimal128(new java.math.BigDecimal("199.90")));
        assertThat(documento.get("estoque", Document.class).getInteger("quantidadeDisponivel")).isEqualTo(5);
        assertThat(documento.get("estoque", Document.class).getString("situacao")).isEqualTo("NORMAL");
        assertThat(repositorio.buscarPorId(SEM_DONO)).isEmpty();
    }

    @Test
    void buscaPorNomeMarcaOuModeloSemDiferenciarMaiusculasEComPaginacao() {
        repositorio.salvar(DadosDeTeste.produto("a", "Mouse gamer", "10", null, 1).comId(null));
        repositorio.salvar(DadosDeTeste.produto("b", "Teclado", "10", null, 1).comId(null));
        repositorio.salvar(DadosDeTeste.produto("c", "Headset", "10", null, 1).comId(null));

        Pagina<Produto> porNome = repositorio.buscar("MOUSE", 0, 10);
        Pagina<Produto> porMarca = repositorio.buscar("marca g10", 0, 2);
        Pagina<Produto> segundaPagina = repositorio.buscar("", 1, 2);

        assertThat(porNome.itens()).extracting(Produto::nome).containsExactly("Mouse gamer");
        assertThat(porMarca.itens()).extracting(Produto::nome).containsExactly("Headset", "Mouse gamer");
        assertThat(porMarca.totalDeItens()).isEqualTo(3);
        assertThat(segundaPagina.itens()).extracting(Produto::nome).containsExactly("Teclado");
        assertThat(repositorio.buscar("a.b", 0, 10).itens()).isEmpty();
    }

    @Test
    void confereSkuContaEExclui() {
        Produto salvo = repositorio.salvar(DadosDeTeste.produto().comId(null));

        assertThat(repositorio.existeComSku("SKU-PRODUTO-1")).isTrue();
        assertThat(repositorio.existeComSku("SKU-OUTRO")).isFalse();
        assertThat(repositorio.contar()).isEqualTo(1);
        assertThat(repositorio.excluir(salvo.id())).isTrue();
        assertThat(repositorio.excluir(salvo.id())).isFalse();
        assertThat(repositorio.contar()).isZero();
    }

    @Test
    void darBaixaDescontaRecalculaASituacaoERegistraASaida() {
        Produto salvo = repositorio.salvar(DadosDeTeste.produto("p", "Controle", "10", null, 5).comId(null));
        Instant saida = Instant.parse("2026-12-05T10:00:00Z");

        boolean baixou = repositorio.darBaixaNoEstoque(salvo.id(), new Quantidade(3), saida);

        Produto depois = repositorio.buscarPorId(salvo.id()).orElseThrow();
        assertThat(baixou).isTrue();
        assertThat(depois.estoque().quantidadeDisponivel()).isEqualTo(2);
        assertThat(depois.estoque().situacao()).isEqualTo(SituacaoDoEstoque.BAIXO);
        assertThat(depois.estoque().dataUltimaSaida()).isEqualTo(saida);
    }

    @Test
    void darBaixaSemEstoqueOuDeProdutoInexistenteNaoAlteraNada() {
        Produto salvo = repositorio.salvar(DadosDeTeste.produto("p", "Controle", "10", null, 1).comId(null));

        assertThat(repositorio.darBaixaNoEstoque(salvo.id(), new Quantidade(2), DadosDeTeste.MOMENTO)).isFalse();
        assertThat(repositorio.darBaixaNoEstoque(SEM_DONO, new Quantidade(1), DadosDeTeste.MOMENTO)).isFalse();
        assertThat(repositorio.buscarPorId(salvo.id()).orElseThrow().estoque().quantidadeDisponivel()).isEqualTo(1);
    }

    @Test
    void devolverAoEstoqueSomaAsUnidadesEIgnoraProdutoInexistente() {
        Produto salvo = repositorio.salvar(DadosDeTeste.produto("p", "Controle", "10", null, 1).comId(null));

        repositorio.devolverAoEstoque(salvo.id(), new Quantidade(4));
        repositorio.devolverAoEstoque(SEM_DONO, new Quantidade(4));

        assertThat(repositorio.buscarPorId(salvo.id()).orElseThrow().estoque().quantidadeDisponivel()).isEqualTo(5);
    }
}
