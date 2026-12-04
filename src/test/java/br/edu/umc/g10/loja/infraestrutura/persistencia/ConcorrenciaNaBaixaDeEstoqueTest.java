package br.edu.umc.g10.loja.infraestrutura.persistencia;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import br.edu.umc.g10.loja.DadosDeTeste;
import br.edu.umc.g10.loja.dominio.compartilhado.Quantidade;
import br.edu.umc.g10.loja.dominio.produto.Produto;
import com.mongodb.client.result.UpdateResult;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.UpdateDefinition;

/**
 * Simula a corrida entre duas compras: o produto é lido com estoque, mas outra compra grava antes.
 * A condição "comparar e trocar" não encontra o documento e a baixa é recusada.
 */
class ConcorrenciaNaBaixaDeEstoqueTest {

    @Test
    void baixaEhRecusadaQuandoOutraCompraMudouOEstoqueDepoisDaLeitura() {
        MongoTemplate mongo = mock(MongoTemplate.class);
        when(mongo.findById("produto-1", Produto.class, RepositorioDeProdutosMongo.COLECAO))
                .thenReturn(DadosDeTeste.produto());
        when(mongo.updateFirst(any(Query.class), any(UpdateDefinition.class), eq(Produto.class),
                eq(RepositorioDeProdutosMongo.COLECAO))).thenReturn(UpdateResult.acknowledged(0, 0L, null));

        boolean baixou = new RepositorioDeProdutosMongo(mongo)
                .darBaixaNoEstoque("produto-1", new Quantidade(1), DadosDeTeste.MOMENTO);

        assertThat(baixou).isFalse();
    }
}
