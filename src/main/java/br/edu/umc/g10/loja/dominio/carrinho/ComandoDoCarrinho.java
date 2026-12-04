package br.edu.umc.g10.loja.dominio.carrinho;

/**
 * Padrão Command: cada ação do usuário no carrinho (adicionar, alterar quantidade, remover) é um objeto
 * com os seus próprios dados. Quem executa não precisa saber qual ação é; basta chamar {@link #executarEm}.
 */
public interface ComandoDoCarrinho {

    /** Aplica a ação e devolve o novo estado do carrinho, sem alterar o carrinho recebido. */
    Carrinho executarEm(Carrinho carrinho);
}
