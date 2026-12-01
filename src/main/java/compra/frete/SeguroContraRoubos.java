package compra.frete;

import compra.Tarifas;

public final class SeguroContraRoubos extends FreteDecorator {
    public SeguroContraRoubos(Frete base) {
        super(base);
    }

    protected Parcela cobertura() {
        return new Parcela("Seguro contra roubos", Tarifas.ROUBOS);
    }
}
