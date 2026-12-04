package br.edu.umc.g10.loja.aplicacao;

/** Produto e quantidade pedidos de uma vez, usados para montar um carrinho a partir da API REST. */
public record ItemSolicitado(String produtoId, int quantidade) {
}
