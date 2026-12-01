package compra.frete;

import compra.Tarifas;
import java.util.List;

public final class FreteExpresso implements Frete {
    public List<Parcela> parcelas() {
        return List.of(new Parcela("Entrega expressa", Tarifas.EXPRESSO));
    }
}
