package br.edu.umc.g10.loja.dominio.entrega;

import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;

/**
 * Padrão Decorator — papel <b>ConcreteDecorator</b> (equivale a {@code Chocolate} na Cafeteria da aula).
 * Acrescenta o seguro contra roubos ao frete recebido.
 */
public class SeguroContraRoubos extends FreteDecorator {

    public static final Dinheiro VALOR_ADICIONAL = Dinheiro.de("7.00");

    public SeguroContraRoubos(Frete frete) {
        super(frete);
    }

    @Override
    public String getDescricao() {
        return freteDecorado.getDescricao() + ", Seguro contra roubos";
    }

    @Override
    public Dinheiro custo() {
        return freteDecorado.custo().somar(VALOR_ADICIONAL);
    }
}
