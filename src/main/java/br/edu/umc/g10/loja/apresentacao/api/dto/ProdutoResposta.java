package br.edu.umc.g10.loja.apresentacao.api.dto;

import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import br.edu.umc.g10.loja.dominio.produto.Categoria;
import br.edu.umc.g10.loja.dominio.produto.Estoque;
import br.edu.umc.g10.loja.dominio.produto.Produto;
import br.edu.umc.g10.loja.dominio.produto.SituacaoDoEstoque;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Produto devolvido pela API. Como a consulta é pública, o estoque aparece resumido: quantas unidades podem ser
 * vendidas e a situação. Custo, lote e localização ficam de fora.
 */
public record ProdutoResposta(String id, String sku, String nome, String descricao, Categoria categoria,
                              String marca, String modelo, BigDecimal preco, BigDecimal precoPromocional,
                              BigDecimal precoDeVenda, boolean emPromocao, int pesoEmGramas, int garantiaEmMeses,
                              String imagem, boolean ativo, Instant dataCadastro, int quantidadeParaVenda,
                              SituacaoDoEstoque situacaoDoEstoque) {

    public static ProdutoResposta de(Produto produto) {
        Estoque estoque = produto.estoque();
        return new ProdutoResposta(produto.id(), produto.sku(), produto.nome(), produto.descricao(),
                produto.categoria(), produto.marca(), produto.modelo(), produto.preco().valor(),
                valorOpcional(produto.precoPromocional()), produto.precoDeVenda().valor(), produto.emPromocao(),
                produto.pesoEmGramas(), produto.garantiaEmMeses(), produto.imagem(), produto.ativo(),
                produto.dataCadastro(), estoque.quantidadeParaVenda(), estoque.situacao());
    }

    private static BigDecimal valorOpcional(Dinheiro dinheiro) {
        if (dinheiro == null) {
            return null;
        }
        return dinheiro.valor();
    }
}
