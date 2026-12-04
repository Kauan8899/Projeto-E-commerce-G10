package br.edu.umc.g10.loja.dominio.entrega;

import static br.edu.umc.g10.loja.dominio.entrega.AdicionalDeEntrega.EMBALAGEM_PARA_PRESENTE;
import static br.edu.umc.g10.loja.dominio.entrega.AdicionalDeEntrega.SEGURO_CONTRA_QUEDAS;
import static br.edu.umc.g10.loja.dominio.entrega.AdicionalDeEntrega.SEGURO_CONTRA_ROUBOS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class FabricaDeFreteTest {

    @Test
    void cadaFabricaConcretaCriaOSeuFreteBasico() {
        assertThat(new FabricaDeFreteNormal().criarFrete(Set.of())).isInstanceOf(FreteNormal.class);
        assertThat(new FabricaDeFreteExpresso().criarFrete(Set.of())).isInstanceOf(FreteExpresso.class);
    }

    @Test
    void fabricaDecoraOFreteComOsAdicionaisSempreNaMesmaOrdem() {
        Set<AdicionalDeEntrega> escolhidosForaDeOrdem = new LinkedHashSet<>(
                List.of(EMBALAGEM_PARA_PRESENTE, SEGURO_CONTRA_ROUBOS, SEGURO_CONTRA_QUEDAS));

        Frete frete = new FabricaDeFreteExpresso().criarFrete(escolhidosForaDeOrdem);

        assertThat(frete).isInstanceOf(EmbalagemParaPresente.class);
        assertThat(frete.getDescricao())
                .isEqualTo("Entrega expressa, Seguro contra quedas, Seguro contra roubos, Embalagem para presente");
        assertThat(frete.custo()).isEqualTo(Dinheiro.de("35.00"));
    }

    @Test
    void modalidadeEscolheAFabricaEInformaOPrazo() {
        assertThat(ModalidadeDeEntrega.NORMAL.fabrica()).isInstanceOf(FabricaDeFreteNormal.class);
        assertThat(ModalidadeDeEntrega.EXPRESSA.fabrica()).isInstanceOf(FabricaDeFreteExpresso.class);
        assertThat(ModalidadeDeEntrega.EXPRESSA.getPrazoEmDias()).isEqualTo(2);
        assertThat(ModalidadeDeEntrega.NORMAL.getDescricao()).isEqualTo("Normal");
    }

    @Test
    void adicionalInformaDescricaoEValorParaATela() {
        assertThat(SEGURO_CONTRA_ROUBOS.getDescricao()).isEqualTo("Seguro contra roubos");
        assertThat(SEGURO_CONTRA_ROUBOS.getValorAdicional()).isEqualTo(Dinheiro.de("7.00"));
    }

    @Test
    void selecaoMontaOFreteComPrazoEAdicionais() {
        SelecaoDeEntrega selecao = new SelecaoDeEntrega(ModalidadeDeEntrega.NORMAL, Set.of(SEGURO_CONTRA_QUEDAS));

        assertThat(selecao.montarFrete().getDescricao()).isEqualTo("Entrega normal, Seguro contra quedas");
        assertThat(selecao.montarFrete().custo()).isEqualTo(Dinheiro.de("13.00"));
        assertThat(selecao.prazoEmDias()).isEqualTo(7);
        assertThat(selecao.possui(SEGURO_CONTRA_QUEDAS)).isTrue();
        assertThat(selecao.possui(SEGURO_CONTRA_ROUBOS)).isFalse();
    }

    @Test
    void selecaoPadraoEhEntregaNormalSemAdicionais() {
        assertThat(SelecaoDeEntrega.PADRAO.montarFrete().custo()).isEqualTo(FreteNormal.PRECO_BASE);
        assertThat(SelecaoDeEntrega.PADRAO.adicionais()).isEmpty();
    }

    @Test
    void selecaoNaoPodeSerAlteradaDepoisDeCriada() {
        SelecaoDeEntrega selecao = new SelecaoDeEntrega(ModalidadeDeEntrega.NORMAL, Set.of());

        assertThatThrownBy(() -> selecao.adicionais().add(SEGURO_CONTRA_QUEDAS))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> new SelecaoDeEntrega(null, Set.of()))
                .hasMessage("Informe a modalidade de entrega.");
    }
}
