package br.edu.umc.g10.loja.apresentacao.api.dto;

import br.edu.umc.g10.loja.aplicacao.DadosDoProduto;
import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import br.edu.umc.g10.loja.dominio.produto.Categoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Corpo do {@code POST} e do {@code PUT /api/v1/produtos}: dados do produto e do seu estoque.
 * Aqui só se confere a presença dos campos; as regras de negócio (SKU, preço promocional, limites) ficam no domínio.
 */
public record ProdutoRequisicao(@NotBlank String sku, @NotBlank String nome, @NotBlank String descricao,
                                @NotNull Categoria categoria, @NotBlank String marca, @NotBlank String modelo,
                                @NotNull BigDecimal preco, BigDecimal precoPromocional,
                                @NotNull Integer pesoEmGramas, @NotNull Integer garantiaEmMeses, String imagem,
                                @NotNull Boolean ativo, @NotNull Integer quantidadeDisponivel,
                                @NotNull Integer quantidadeReservada, @NotNull Integer quantidadeMinima,
                                @NotNull Integer quantidadeMaxima, @NotBlank String localizacao,
                                @NotBlank String lote, @NotNull BigDecimal custoMedioUnitario) {

    public DadosDoProduto paraDados() {
        return new DadosDoProduto(sku, nome, descricao, categoria, marca, modelo, new Dinheiro(preco),
                paraDinheiroOpcional(precoPromocional), pesoEmGramas, garantiaEmMeses, imagem, ativo,
                quantidadeDisponivel, quantidadeReservada, quantidadeMinima, quantidadeMaxima, localizacao, lote,
                new Dinheiro(custoMedioUnitario));
    }

    private static Dinheiro paraDinheiroOpcional(BigDecimal valor) {
        if (valor == null) {
            return null;
        }
        return new Dinheiro(valor);
    }
}
