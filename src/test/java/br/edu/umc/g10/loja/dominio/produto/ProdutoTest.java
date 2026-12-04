package br.edu.umc.g10.loja.dominio.produto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.edu.umc.g10.loja.DadosDeTeste;
import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import br.edu.umc.g10.loja.dominio.compartilhado.Quantidade;
import org.junit.jupiter.api.Test;

class ProdutoTest {

    @Test
    void skuEhGuardadoEmMaiusculas() {
        assertThat(DadosDeTeste.produto().sku()).isEqualTo("SKU-PRODUTO-1");
        assertThat(DadosDeTeste.produto().categoria().getDescricao()).isEqualTo("Periféricos");
    }

    @Test
    void precoDeVendaUsaOPromocionalQuandoExiste() {
        Produto semPromocao = DadosDeTeste.produto();
        Produto emPromocao = DadosDeTeste.produto("p2", "Teclado", "199.90", "179.90", 5);

        assertThat(semPromocao.emPromocao()).isFalse();
        assertThat(semPromocao.precoDeVenda()).isEqualTo(Dinheiro.de("89.90"));
        assertThat(emPromocao.emPromocao()).isTrue();
        assertThat(emPromocao.precoDeVenda()).isEqualTo(Dinheiro.de("179.90"));
    }

    @Test
    void precoPromocionalIgualOuMaiorQueOPrecoEhRecusado() {
        assertThatThrownBy(() -> DadosDeTeste.produto("p2", "Teclado", "199.90", "199.90", 5))
                .hasMessage("O preço promocional deve ser menor que o preço normal.");
    }

    @Test
    void precoZeroSkuOuImagemInvalidosSaoRecusados() {
        assertThatThrownBy(() -> DadosDeTeste.produto("p2", "Teclado", "0", null, 5))
                .hasMessage("O preço deve ser maior que zero.");
        assertThatThrownBy(() -> DadosDeTeste.produto("p 2", "Teclado", "10", null, 5))
                .hasMessage("O SKU aceita apenas letras, números e hífen.");
        Produto base = DadosDeTeste.produto();
        assertThatThrownBy(() -> new Produto(null, "SKU-1", "Nome", "Descrição", Categoria.AUDIO, "Marca", "Modelo",
                Dinheiro.de("10"), null, 100, 12, "imagem.gif", true, DadosDeTeste.MOMENTO, base.estoque()))
                .hasMessage("A imagem deve ser um arquivo .png, .jpg ou .webp.");
    }

    @Test
    void pesoEGarantiaPrecisamEstarDentroDosLimites() {
        assertThatThrownBy(() -> produtoComPesoEGarantia(0, 12)).hasMessage("Informe o peso em gramas.");
        assertThatThrownBy(() -> produtoComPesoEGarantia(100, -1)).hasMessage("A garantia não pode ser negativa.");
        assertThatThrownBy(() -> produtoComPesoEGarantia(100, 121)).hasMessage("A garantia aceita no máximo 120 meses.");
        assertThat(produtoComPesoEGarantia(100, 120).garantiaEmMeses()).isEqualTo(120);
    }

    private static Produto produtoComPesoEGarantia(int pesoEmGramas, int garantiaEmMeses) {
        return new Produto(null, "SKU-1", "Nome", "Descrição", Categoria.AUDIO, "Marca", "Modelo", Dinheiro.de("10"),
                null, pesoEmGramas, garantiaEmMeses, "", true, DadosDeTeste.MOMENTO, DadosDeTeste.estoque(1));
    }

    @Test
    void imagemEhOpcional() {
        Produto produto = new Produto(null, "SKU-1", "Nome", "Descrição", Categoria.AUDIO, "Marca", "Modelo",
                Dinheiro.de("10"), null, 100, 0, null, true, DadosDeTeste.MOMENTO, DadosDeTeste.estoque(1));

        assertThat(produto.imagem()).isEmpty();
    }

    @Test
    void disponibilidadeDependeDeEstarAtivoETerEstoque() {
        Produto produto = DadosDeTeste.produto();
        Produto inativo = new Produto("p9", "SKU-9", "Nome", "Descrição", Categoria.AUDIO, "Marca", "Modelo",
                Dinheiro.de("10"), null, 100, 12, "", false, DadosDeTeste.MOMENTO, DadosDeTeste.estoque(10));

        assertThat(produto.disponivelPara(new Quantidade(10))).isTrue();
        assertThat(produto.disponivelPara(new Quantidade(11))).isFalse();
        assertThat(inativo.disponivelPara(new Quantidade(1))).isFalse();
    }

    @Test
    void alteracoesDevolvemNovasInstancias() {
        Produto produto = DadosDeTeste.produto();

        assertThat(produto.comId("outro").id()).isEqualTo("outro");
        assertThat(produto.comEstoque(DadosDeTeste.estoque(1)).estoque().quantidadeDisponivel()).isEqualTo(1);
        assertThat(produto.estoque().quantidadeDisponivel()).isEqualTo(10);
    }
}
