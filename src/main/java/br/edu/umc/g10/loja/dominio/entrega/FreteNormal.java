package br.edu.umc.g10.loja.dominio.entrega;

import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;

/**
 * Padrão Decorator — papel <b>ConcreteComponent</b> (equivale a {@code Cafe} na Cafeteria da aula).
 * É o frete básico ao qual os adicionais são acrescentados.
 */
public class FreteNormal implements Frete {

    public static final Dinheiro PRECO_BASE = Dinheiro.de("10.00");

    private final String descricao;
    private final Dinheiro precoBase;

    public FreteNormal() {
        descricao = "Entrega normal";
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
