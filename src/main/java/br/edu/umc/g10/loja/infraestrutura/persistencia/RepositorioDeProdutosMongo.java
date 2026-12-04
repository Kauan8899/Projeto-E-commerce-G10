package br.edu.umc.g10.loja.infraestrutura.persistencia;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

import br.edu.umc.g10.loja.dominio.compartilhado.Pagina;
import br.edu.umc.g10.loja.dominio.compartilhado.Quantidade;
import br.edu.umc.g10.loja.dominio.produto.Estoque;
import br.edu.umc.g10.loja.dominio.produto.Produto;
import br.edu.umc.g10.loja.dominio.produto.RepositorioDeProdutos;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

/**
 * Adaptador da porta {@link RepositorioDeProdutos} para o MongoDB. Cada produto é um documento da coleção
 * {@value #COLECAO}, com o estoque embutido (relacionamento 1:1).
 */
@Repository
public class RepositorioDeProdutosMongo implements RepositorioDeProdutos {

    public static final String COLECAO = "produtos";

    private final MongoTemplate mongo;

    public RepositorioDeProdutosMongo(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    @Override
    public Produto salvar(Produto produto) {
        Produto comIdentificador = produto.comId(IdentificadorMongo.garantir(produto.id()));
        mongo.save(comIdentificador, COLECAO);
        return comIdentificador;
    }

    @Override
    public Optional<Produto> buscarPorId(String id) {
        return Optional.ofNullable(mongo.findById(id, Produto.class, COLECAO));
    }

    /** Procura o termo, sem diferenciar maiúsculas, no nome, na marca e no modelo; ordena pelo nome. */
    @Override
    public Pagina<Produto> buscar(String termo, int numeroDaPagina, int tamanhoDaPagina) {
        Pattern contemOTermo = Pattern.compile(Pattern.quote(termo), Pattern.CASE_INSENSITIVE);
        Criteria filtro = new Criteria().orOperator(
                where("nome").regex(contemOTermo), where("marca").regex(contemOTermo), where("modelo").regex(contemOTermo));
        long total = mongo.count(query(filtro), Produto.class, COLECAO);
        Query pagina = query(filtro).with(Sort.by("nome")).skip((long) numeroDaPagina * tamanhoDaPagina).limit(tamanhoDaPagina);
        List<Produto> produtos = mongo.find(pagina, Produto.class, COLECAO);
        return new Pagina<>(produtos, numeroDaPagina, tamanhoDaPagina, total);
    }

    @Override
    public boolean existeComSku(String sku) {
        return mongo.exists(query(where("sku").is(sku)), Produto.class, COLECAO);
    }

    @Override
    public boolean excluir(String id) {
        return mongo.remove(query(where("id").is(id)), Produto.class, COLECAO).getDeletedCount() == 1;
    }

    @Override
    public long contar() {
        return mongo.count(new Query(), Produto.class, COLECAO);
    }

    /**
     * Baixa atômica por "comparar e trocar": a regra de negócio calcula o novo estoque e a gravação só acontece
     * se o estoque no banco ainda for o mesmo que foi lido. Se outra compra mudou o estoque, nada é gravado.
     */
    @Override
    public boolean darBaixaNoEstoque(String produtoId, Quantidade quantidade, Instant momentoDaSaida) {
        Optional<Produto> disponivel = buscarPorId(produtoId).filter(produto -> produto.disponivelPara(quantidade));
        if (disponivel.isEmpty()) {
            return false;
        }
        Estoque lido = disponivel.get().estoque();
        Query aindaIgual = query(where("id").is(produtoId)
                .and("estoque.quantidadeDisponivel").is(lido.quantidadeDisponivel())
                .and("estoque.quantidadeReservada").is(lido.quantidadeReservada()));
        Update novoEstoque = new Update().set("estoque", lido.darBaixa(quantidade, momentoDaSaida));
        return mongo.updateFirst(aindaIgual, novoEstoque, Produto.class, COLECAO).getModifiedCount() == 1;
    }

    @Override
    public void devolverAoEstoque(String produtoId, Quantidade quantidade) {
        buscarPorId(produtoId).ifPresent(produto -> mongo.updateFirst(query(where("id").is(produtoId)),
                new Update().set("estoque", produto.estoque().devolver(quantidade)), Produto.class, COLECAO));
    }
}
