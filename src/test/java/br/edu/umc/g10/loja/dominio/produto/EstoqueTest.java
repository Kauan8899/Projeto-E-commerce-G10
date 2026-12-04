package br.edu.umc.g10.loja.dominio.produto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.edu.umc.g10.loja.DadosDeTeste;
import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import br.edu.umc.g10.loja.dominio.compartilhado.Quantidade;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class EstoqueTest {

    @Test
    void situacaoEhCalculadaPelaQuantidadeParaVendaENaoPeloValorInformado() {
        assertThat(DadosDeTeste.estoque(10).situacao()).isEqualTo(SituacaoDoEstoque.NORMAL);
        assertThat(DadosDeTeste.estoque(2).situacao()).isEqualTo(SituacaoDoEstoque.BAIXO);
        assertThat(DadosDeTeste.estoque(0).situacao()).isEqualTo(SituacaoDoEstoque.ESGOTADO);
        assertThat(estoqueComReserva(5, 5).situacao()).isEqualTo(SituacaoDoEstoque.ESGOTADO);
        assertThat(SituacaoDoEstoque.BAIXO.getDescricao()).isEqualTo("Últimas unidades");
    }

    @Test
    void quantidadeReservadaNaoPodeSerVendida() {
        Estoque estoque = estoqueComReserva(5, 3);

        assertThat(estoque.quantidadeParaVenda()).isEqualTo(2);
        assertThat(estoque.possui(new Quantidade(2))).isTrue();
        assertThat(estoque.possui(new Quantidade(3))).isFalse();
    }

    @Test
    void darBaixaDescontaAsUnidadesERegistraASaida() {
        Instant saida = Instant.parse("2026-12-05T12:00:00Z");

        Estoque depois = DadosDeTeste.estoque(4).darBaixa(new Quantidade(2), saida);

        assertThat(depois.quantidadeDisponivel()).isEqualTo(2);
        assertThat(depois.dataUltimaSaida()).isEqualTo(saida);
        assertThat(depois.situacao()).isEqualTo(SituacaoDoEstoque.BAIXO);
    }

    @Test
    void devolverSomaAsUnidadesERecalculaASituacao() {
        Estoque depois = DadosDeTeste.estoque(0).devolver(new Quantidade(5));

        assertThat(depois.quantidadeDisponivel()).isEqualTo(5);
        assertThat(depois.situacao()).isEqualTo(SituacaoDoEstoque.NORMAL);
    }

    @Test
    void darBaixaSemUnidadesSuficientesEhRecusado() {
        assertThatThrownBy(() -> DadosDeTeste.estoque(1).darBaixa(new Quantidade(2), DadosDeTeste.MOMENTO))
                .hasMessage("Estoque insuficiente.");
    }

    @Test
    void recusaLimitesIncoerentes() {
        assertThatThrownBy(() -> estoqueComReserva(1, 2)).hasMessage("A reserva não pode passar da quantidade disponível.");
        assertThatThrownBy(() -> new Estoque(60, 0, 2, 50, "A1", "L1", Dinheiro.ZERO, null, DadosDeTeste.MOMENTO, null))
                .hasMessage("A quantidade disponível passa da capacidade máxima.");
        assertThatThrownBy(() -> new Estoque(1, 0, 10, 10, "A1", "L1", Dinheiro.ZERO, null, DadosDeTeste.MOMENTO, null))
                .hasMessage("A quantidade mínima deve ser menor que a máxima.");
    }

    @Test
    void recusaQuantidadesNegativasOuMaximaZerada() {
        assertThatThrownBy(() -> estoque(-1, 0, 1, 50)).hasMessage("A quantidade disponível não pode ser negativa.");
        assertThatThrownBy(() -> estoque(1, -1, 1, 50)).hasMessage("A quantidade reservada não pode ser negativa.");
        assertThatThrownBy(() -> estoque(1, 0, -1, 50)).hasMessage("A quantidade mínima não pode ser negativa.");
        assertThatThrownBy(() -> estoque(0, 0, 0, 0)).hasMessage("A quantidade máxima deve ser de pelo menos uma unidade.");
    }

    private static Estoque estoque(int disponivel, int reservada, int minima, int maxima) {
        return new Estoque(disponivel, reservada, minima, maxima, "A1", "L1", Dinheiro.ZERO, null,
                DadosDeTeste.MOMENTO, null);
    }

    private static Estoque estoqueComReserva(int disponivel, int reservada) {
        return new Estoque(disponivel, reservada, 1, 50, "A1", "L1", Dinheiro.de("10.00"), null,
                DadosDeTeste.MOMENTO, null);
    }
}
