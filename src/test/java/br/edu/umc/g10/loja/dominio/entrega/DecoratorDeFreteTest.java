package br.edu.umc.g10.loja.dominio.entrega;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import org.junit.jupiter.api.Test;

/** Testes do Decorator montados como no exemplo da Cafeteria: {@code pedido = new Leite(pedido)}. */
class DecoratorDeFreteTest {

    @Test
    void freteBasicoNaoTemAdicionais() {
        Frete frete = new FreteNormal();

        assertThat(frete.getDescricao()).isEqualTo("Entrega normal");
        assertThat(frete.custo()).isEqualTo(Dinheiro.de("10.00"));
    }

    @Test
    void cadaDecoratorAcrescentaSuaDescricaoESeuCusto() {
        Frete frete = new FreteExpresso();
        frete = new SeguroContraQuedas(frete);
        frete = new SeguroContraRoubos(frete);
        frete = new EmbalagemParaPresente(frete);

        assertThat(frete.getDescricao())
                .isEqualTo("Entrega expressa, Seguro contra quedas, Seguro contra roubos, Embalagem para presente");
        assertThat(frete.custo()).isEqualTo(Dinheiro.de("35.00"));
    }

    @Test
    void aOrdemDosDecoratorsMudaSoADescricaoNuncaOCusto() {
        Frete umaOrdem = new SeguroContraRoubos(new SeguroContraQuedas(new FreteNormal()));
        Frete outraOrdem = new SeguroContraQuedas(new SeguroContraRoubos(new FreteNormal()));

        assertThat(umaOrdem.custo()).isEqualTo(outraOrdem.custo()).isEqualTo(Dinheiro.de("20.00"));
        assertThat(umaOrdem.getDescricao()).isEqualTo("Entrega normal, Seguro contra quedas, Seguro contra roubos");
    }

    @Test
    void oMesmoDecoratorPodeSerAplicadoMaisDeUmaVez() {
        Frete frete = new EmbalagemParaPresente(new EmbalagemParaPresente(new FreteNormal()));

        assertThat(frete.custo()).isEqualTo(Dinheiro.de("20.00"));
    }

    @Test
    void decoratorBaseApenasRepassaAsChamadasAoFreteDecorado() {
        Frete repassador = new FreteDecorator(new FreteExpresso()) {
        };

        assertThat(repassador.getDescricao()).isEqualTo("Entrega expressa");
        assertThat(repassador.custo()).isEqualTo(FreteExpresso.PRECO_BASE);
    }

    @Test
    void decoratorPrecisaDeUmFreteParaDecorar() {
        assertThatThrownBy(() -> new SeguroContraQuedas(null)).hasMessage("Informe o frete a ser decorado.");
    }
}
