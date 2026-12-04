package br.edu.umc.g10.loja.apresentacao.web;

import br.edu.umc.g10.loja.dominio.carrinho.Carrinho;
import br.edu.umc.g10.loja.dominio.entrega.SelecaoDeEntrega;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

/**
 * Estado da compra em andamento de um visitante, guardado na sessão HTTP: o carrinho e a entrega escolhida.
 * Como {@link Carrinho} e {@link SelecaoDeEntrega} são imutáveis, cada alteração troca o objeto inteiro.
 */
@Component
@SessionScope
public class SessaoDeCompra {

    private Carrinho carrinho = Carrinho.vazio();
    private SelecaoDeEntrega entrega = SelecaoDeEntrega.PADRAO;

    public Carrinho carrinho() {
        return carrinho;
    }

    public SelecaoDeEntrega entrega() {
        return entrega;
    }

    public void guardarCarrinho(Carrinho carrinhoAtualizado) {
        this.carrinho = carrinhoAtualizado;
    }

    public void escolherEntrega(SelecaoDeEntrega entregaEscolhida) {
        this.entrega = entregaEscolhida;
    }

    /** Depois de finalizar o pedido, o próximo carrinho começa vazio e com a entrega padrão. */
    public void encerrarCompra() {
        this.carrinho = Carrinho.vazio();
        this.entrega = SelecaoDeEntrega.PADRAO;
    }
}
