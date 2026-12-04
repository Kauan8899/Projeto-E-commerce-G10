package br.edu.umc.g10.loja.dominio.compartilhado;

import java.util.List;
import java.util.function.Function;

/**
 * Uma página de resultados de uma consulta. Mantém o domínio independente da paginação do Spring Data.
 *
 * @param itens        registros desta página
 * @param numero       número da página, começando em zero
 * @param tamanho      quantidade máxima de registros por página
 * @param totalDeItens total de registros encontrados em todas as páginas
 */
public record Pagina<T>(List<T> itens, int numero, int tamanho, long totalDeItens) {

    public Pagina {
        itens = List.copyOf(itens);
        Regras.exigir(numero >= 0, "A página deve ser zero ou maior.");
        Regras.exigir(tamanho >= 1, "O tamanho da página deve ser de pelo menos um item.");
    }

    public int totalDePaginas() {
        return (int) ((totalDeItens + tamanho - 1) / tamanho);
    }

    /** Converte os itens mantendo os dados de paginação, por exemplo de entidade para resposta da API. */
    public <R> Pagina<R> converter(Function<T, R> conversao) {
        return new Pagina<>(itens.stream().map(conversao).toList(), numero, tamanho, totalDeItens);
    }
}
