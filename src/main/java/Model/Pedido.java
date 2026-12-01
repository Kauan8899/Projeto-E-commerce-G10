package Model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record Pedido(UUID numero, UUID checkoutId, Cliente cliente, Instant emissao, BigDecimal subtotal,
                     String embalagem, BigDecimal taxaEmbalagem, String descricaoEntrega, BigDecimal valorEntrega,
                     BigDecimal total, Pagamento pagamento, List<Item> itens) {
    public Pedido { itens = List.copyOf(itens); }

    public record Pagamento(String forma, BigDecimal valor) {}
    public record Item(Integer produtoId, String nome, BigDecimal precoUnitario, Estoque estoque) {}
}
