package br.edu.umc.g10.loja.dominio.entrega;

import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;

/**
 * Padrão Decorator — papel <b>ConcreteDecorator</b> (equivale a {@code Leite} na Cafeteria da aula).
 * Acrescenta o seguro contra quedas ao frete recebido.
 */
public class SeguroContraQuedas extends FreteDecorator {

    public static final Dinheiro VALOR_ADICIONAL = Dinheiro.de("3.00");

    public SeguroContraQuedas(Frete frete) {
        super(frete);
    }

    @Override
    public String getDescricao() {
        return freteDecorado.getDescricao() + ", Seguro contra quedas";
    }

    @Override
    public Dinheiro custo() {
        return freteDecorado.custo().somar(VALOR_ADICIONAL);
    }
}
