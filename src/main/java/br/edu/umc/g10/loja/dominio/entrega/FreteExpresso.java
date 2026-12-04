package br.edu.umc.g10.loja.dominio.entrega;

import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;

/**
 * Padrão Decorator — papel <b>ConcreteComponent</b> (equivale a {@code Cha} no desafio 3 da aula:
 * uma segunda base que aceita os mesmos adicionais).
 */
public class FreteExpresso implements Frete {

    public static final Dinheiro PRECO_BASE = Dinheiro.de("20.00");

    private final String descricao;
    private final Dinheiro precoBase;

    public FreteExpresso() {
        descricao = "Entrega expressa";
        precoBase = PRECO_BASE;
    }

    @Override
    public String getDescricao() {
        return descricao;
    }

    @Override
    public Dinheiro custo() {
        return precoBase;
    }
}
