package br.edu.umc.g10.loja.aplicacao;

import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import br.edu.umc.g10.loja.dominio.produto.Categoria;
import br.edu.umc.g10.loja.dominio.produto.Estoque;
import br.edu.umc.g10.loja.dominio.produto.Produto;
import java.time.Instant;

/**
 * Dados editáveis de um produto e do seu estoque, informados pelo administrador. As datas de cadastro e de
 * movimentação do estoque não fazem parte: quem as define é o {@link ServicoDeCatalogo}.
 */
public record DadosDoProduto(String sku, String nome, String descricao, Categoria categoria, String marca,
                             String modelo, Dinheiro preco, Dinheiro precoPromocional, int pesoEmGramas,
                             int garantiaEmMeses, String imagem, boolean ativo, int quantidadeDisponivel,
                             int quantidadeReservada, int quantidadeMinima, int quantidadeMaxima, String localizacao,
                             String lote, Dinheiro custoMedioUnitario) {

    Produto paraProduto(String id, Instant dataCadastro, Instant dataUltimaEntrada, Instant dataUltimaSaida) {
        Estoque estoque = new Estoque(quantidadeDisponivel, quantidadeReservada, quantidadeMinima, quantidadeMaxima,
                localizacao, lote, custoMedioUnitario, null, dataUltimaEntrada, dataUltimaSaida);
        return new Produto(id, sku, nome, descricao, categoria, marca, modelo, preco, precoPromocional, pesoEmGramas,
                garantiaEmMeses, imagem, ativo, dataCadastro, estoque);
    }
}
