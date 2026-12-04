package br.edu.umc.g10.loja.dominio.entrega;

import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import br.edu.umc.g10.loja.dominio.compartilhado.Regras;

/**
 * Padrão Decorator — papel <b>Decorator</b> (equivale a {@code CondimentoDecorator} na Cafeteria da aula).
 *
 * <p>Implementa a mesma interface {@link Frete} e guarda uma referência ao frete que está sendo decorado.
 * Por padrão apenas repassa as chamadas; cada decorator concreto acrescenta a sua descrição e o seu custo.
 * Como um decorator também é um {@code Frete}, ele pode envolver outro decorator, formando uma cadeia
 * montada em tempo de execução, sem "explosão" de subclasses.</p>
 */
public abstract class FreteDecorator implements Frete {

    protected final Frete freteDecorado;

    protected FreteDecorator(Frete freteDecorado) {
        this.freteDecorado = Regras.obrigatorio(freteDecorado, "o frete a ser decorado");
    }

    @Override
    public String getDescricao() {
        return freteDecorado.getDescricao();
    }

    @Override
    public Dinheiro custo() {
        return freteDecorado.custo();
    }
}
