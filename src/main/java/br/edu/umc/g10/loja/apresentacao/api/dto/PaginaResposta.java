package br.edu.umc.g10.loja.apresentacao.api.dto;

import br.edu.umc.g10.loja.dominio.compartilhado.Pagina;
import java.util.List;

/** Envelope das listas paginadas: os itens da página e os dados para navegar entre as páginas. */
public record PaginaResposta<T>(List<T> itens, int pagina, int tamanho, long totalDeItens, int totalDePaginas) {

    public static <T> PaginaResposta<T> de(Pagina<T> pagina) {
        return new PaginaResposta<>(pagina.itens(), pagina.numero(), pagina.tamanho(), pagina.totalDeItens(),
                pagina.totalDePaginas());
    }
}
