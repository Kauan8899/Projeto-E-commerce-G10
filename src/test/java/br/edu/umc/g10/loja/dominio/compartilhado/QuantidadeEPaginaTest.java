package br.edu.umc.g10.loja.dominio.compartilhado;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class QuantidadeEPaginaTest {

    @Test
    void quantidadePrecisaSerPositivaEPodeSerSomada() {
        assertThat(new Quantidade(1).somar(2)).isEqualTo(new Quantidade(3));
        assertThatThrownBy(() -> new Quantidade(0)).hasMessage("A quantidade deve ser de pelo menos uma unidade.");
    }

    @Test
    void paginaCalculaOTotalDePaginasArredondandoParaCima() {
        assertThat(new Pagina<>(List.of("a", "b", "c"), 0, 3, 10).totalDePaginas()).isEqualTo(4);
        assertThat(new Pagina<>(List.of(), 0, 20, 0).totalDePaginas()).isZero();
    }

    @Test
    void paginaConverteOsItensMantendoAPaginacao() {
        Pagina<Integer> convertida = new Pagina<>(List.of("a", "bb"), 1, 2, 4).converter(String::length);

        assertThat(convertida).isEqualTo(new Pagina<>(List.of(1, 2), 1, 2, 4));
    }

    @Test
    void paginaGuardaUmaCopiaDosItensEValidaNumeroETamanho() {
        List<String> itens = new ArrayList<>(List.of("a"));
        Pagina<String> pagina = new Pagina<>(itens, 0, 1, 1);
        itens.add("b");

        assertThat(pagina.itens()).containsExactly("a");
        assertThatThrownBy(() -> new Pagina<>(List.of(), -1, 1, 0)).hasMessage("A página deve ser zero ou maior.");
        assertThatThrownBy(() -> new Pagina<>(List.of(), 0, 0, 0))
                .hasMessage("O tamanho da página deve ser de pelo menos um item.");
    }
}
