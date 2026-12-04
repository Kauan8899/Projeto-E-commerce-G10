package br.edu.umc.g10.loja.dominio.produto;

/** Situação do estoque, calculada a partir da quantidade disponível e da quantidade mínima. */
public enum SituacaoDoEstoque {
    NORMAL("Em estoque"),
    BAIXO("Últimas unidades"),
    ESGOTADO("Esgotado");

    private final String descricao;

    SituacaoDoEstoque(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    /** Esgotado sem unidades para venda; baixo quando chega na quantidade mínima; normal acima dela. */
    public static SituacaoDoEstoque calcular(int quantidadeParaVenda, int quantidadeMinima) {
        if (quantidadeParaVenda == 0) {
            return ESGOTADO;
        }
        if (quantidadeParaVenda <= quantidadeMinima) {
            return BAIXO;
        }
        return NORMAL;
    }
}
