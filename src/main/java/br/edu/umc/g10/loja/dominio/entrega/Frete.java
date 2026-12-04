package br.edu.umc.g10.loja.dominio.entrega;

import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;

/**
 * Padrão Decorator — papel <b>Component</b> (equivale a {@code Bebida} no exemplo da Cafeteria da aula).
 *
 * <p>Interface comum ao frete básico e aos adicionais que podem ser "embrulhados" em volta dele.
 * Quem usa um {@code Frete} não sabe se está falando com o frete básico ou com um frete decorado.</p>
 */
public interface Frete {

    /** Descrição acumulada, por exemplo {@code "Entrega expressa, Seguro contra quedas"}. */
    String getDescricao();

    /** Custo acumulado do frete com todos os adicionais. */
    Dinheiro custo();
}
