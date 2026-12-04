package br.edu.umc.g10.loja.dominio.produto;

import br.edu.umc.g10.loja.dominio.compartilhado.Pagina;
import br.edu.umc.g10.loja.dominio.compartilhado.Quantidade;
import java.time.Instant;
import java.util.Optional;

/**
 * Porta de persistência de produtos (Inversão de Dependência). A implementação com MongoDB fica em
 * {@code infraestrutura.persistencia}; os testes dos serviços usam um dublê desta interface.
 */
public interface RepositorioDeProdutos {

    Produto salvar(Produto produto);

    Optional<Produto> buscarPorId(String id);

    /** Busca produtos cujo nome, marca ou modelo contém o termo; termo vazio devolve todos. */
    Pagina<Produto> buscar(String termo, int numeroDaPagina, int tamanhoDaPagina);

    boolean existeComSku(String sku);

    boolean excluir(String id);

    long contar();

    /**
     * Dá baixa de forma atômica: só desconta se ainda houver unidades suficientes no momento da gravação.
     *
     * @return {@code false} se outro cliente comprou antes e o estoque ficou insuficiente
     */
    boolean darBaixaNoEstoque(String produtoId, Quantidade quantidade, Instant momentoDaSaida);

    /** Desfaz uma baixa quando a compra não pôde ser concluída. */
    void devolverAoEstoque(String produtoId, Quantidade quantidade);
}
