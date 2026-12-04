package br.edu.umc.g10.loja.dominio.entrega;

import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;

/**
 * Padrão Decorator — papel <b>ConcreteDecorator</b> (equivale a {@code Chantilly} na Cafeteria da aula).
 * Acrescenta a embalagem para presente ao frete recebido.
 */
public class EmbalagemParaPresente extends FreteDecorator {

    public static final Dinheiro VALOR_ADICIONAL = Dinheiro.de("5.00");

    public EmbalagemParaPresente(Frete frete) {
        super(frete);
    }

    @Override
    public String getDescricao() {
        return freteDecorado.getDescricao() + ", Embalagem para presente";
    }

    @Override
    public Dinheiro custo() {
        return freteDecorado.custo().somar(VALOR_ADICIONAL);
    }
}
