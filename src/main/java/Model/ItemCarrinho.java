package Model;

import java.math.BigDecimal;
import java.util.Objects;

public record ItemCarrinho(Produto produto, int quantidade) {
    public ItemCarrinho {
        Objects.requireNonNull(produto);
        if (quantidade < 1) throw new IllegalArgumentException("Quantidade deve ser positiva.");
    }

    public Produto getProduto() { return produto; }
    public int getQuantidade() { return quantidade; }
    public BigDecimal getSubtotal() { return produto.preco().multiply(BigDecimal.valueOf(quantidade)); }
}
