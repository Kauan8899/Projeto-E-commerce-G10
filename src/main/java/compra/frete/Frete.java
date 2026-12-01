package compra.frete;

import java.math.BigDecimal;
import java.util.List;

public interface Frete {
    record Parcela(String descricao, BigDecimal valor) {}

    List<Parcela> parcelas();

    default BigDecimal valor() {
        return parcelas().stream().map(Parcela::valor).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
