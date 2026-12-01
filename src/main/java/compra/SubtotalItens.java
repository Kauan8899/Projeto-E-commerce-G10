package compra;

import Model.ItemCarrinho;
import java.math.BigDecimal;
import java.util.List;

public record SubtotalItens(List<ItemCarrinho> itens) {
    public SubtotalItens { itens = List.copyOf(itens); }

    public BigDecimal total() {
        return itens.stream().map(ItemCarrinho::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
