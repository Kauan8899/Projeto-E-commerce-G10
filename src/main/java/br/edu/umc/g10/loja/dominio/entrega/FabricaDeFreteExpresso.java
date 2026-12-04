package br.edu.umc.g10.loja.dominio.entrega;

/** Padrão Factory Method — papel <b>ConcreteCreator</b>: fabrica fretes que partem da entrega expressa. */
public class FabricaDeFreteExpresso extends FabricaDeFrete {

    @Override
    protected Frete criarFreteBase() {
        return new FreteExpresso();
    }
}
