package compra.frete;

import compra.Tarifas;

public final class SeguroContraQuedas extends FreteDecorator {
    public SeguroContraQuedas(Frete base) {
        super(base);
    }

    protected Parcela cobertura() {
        return new Parcela("Seguro contra quedas", Tarifas.QUEDAS);
    }
}
