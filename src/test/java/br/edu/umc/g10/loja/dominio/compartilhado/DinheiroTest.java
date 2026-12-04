package br.edu.umc.g10.loja.dominio.compartilhado;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class DinheiroTest {

    @Test
    void guardaSempreDuasCasasDecimais() {
        assertThat(Dinheiro.de("10").valor()).isEqualByComparingTo("10.00").hasToString("10.00");
        assertThat(Dinheiro.de("0.005").valor()).hasToString("0.00");
    }

    @Test
    void recusaValorNuloOuNegativo() {
        assertThatThrownBy(() -> new Dinheiro(null)).hasMessage("Informe um valor em dinheiro.");
        assertThatThrownBy(() -> new Dinheiro(new BigDecimal("-0.01")))
                .hasMessage("Valores em dinheiro não podem ser negativos.");
    }

    @Test
    void realizaOperacoesSemErroDeArredondamento() {
        Dinheiro dezCentavos = Dinheiro.de("0.10");

        assertThat(dezCentavos.somar(Dinheiro.de("0.20"))).isEqualTo(Dinheiro.de("0.30"));
        assertThat(Dinheiro.de("1.00").subtrair(dezCentavos)).isEqualTo(Dinheiro.de("0.90"));
        assertThat(Dinheiro.de("89.90").multiplicar(2)).isEqualTo(Dinheiro.de("179.80"));
        assertThat(Dinheiro.de("179.80").percentual(5)).isEqualTo(Dinheiro.de("8.99"));
    }

    @Test
    void subtracaoQueFicariaNegativaEhRecusada() {
        assertThatThrownBy(() -> Dinheiro.de("1.00").subtrair(Dinheiro.de("2.00")))
                .isInstanceOf(RegraDeNegocioVioladaException.class);
    }

    @Test
    void comparaValores() {
        assertThat(Dinheiro.de("1.00").ehMenorQue(Dinheiro.de("2.00"))).isTrue();
        assertThat(Dinheiro.de("2.00").ehMenorQue(Dinheiro.de("2.00"))).isFalse();
        assertThat(Dinheiro.de("3.00").compareTo(Dinheiro.ZERO)).isPositive();
    }

    @Test
    void formataNoPadraoBrasileiro() {
        assertThat(Dinheiro.de("1234.5").formatado()).isEqualTo("R$ 1.234,50");
        assertThat(Dinheiro.de("10")).hasToString("R$ 10,00");
    }
}
