package compra.frete;

import compra.Tarifas;
import java.util.List;

public final class FreteNormal implements Frete {
    public List<Parcela> parcelas() {
        return List.of(new Parcela("Entrega normal", Tarifas.NORMAL));
    }
}
