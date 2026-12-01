package compra.frete;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class FreteDecorator implements Frete {
    private final Frete base;

    protected FreteDecorator(Frete base) {
        this.base = Objects.requireNonNull(base);
    }

    protected abstract Parcela cobertura();

    public final List<Parcela> parcelas() {
        List<Parcela> parcelas = new ArrayList<>(base.parcelas());
        parcelas.add(cobertura());
        return List.copyOf(parcelas);
    }
}
