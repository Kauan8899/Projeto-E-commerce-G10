package compra;

import Model.ItemCarrinho;
import compra.frete.Frete;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class Comprovante {
    private final UUID numero = UUID.randomUUID();
    private final Instant emissao = Instant.now();
    private final List<ItemCarrinho> itens;
    private final BigDecimal subtotal;
    private final Embalagem embalagem;
    private final List<Frete.Parcela> parcelasFrete;
    private final BigDecimal total;

    private Comprovante(Builder b) {
        itens = b.itens;
        if (itens.isEmpty()) throw new IllegalArgumentException("Carrinho vazio.");
        subtotal = new SubtotalItens(itens).total();
        embalagem = Objects.requireNonNull(b.embalagem, "Informe a embalagem.");
        parcelasFrete = List.copyOf(Objects.requireNonNull(b.frete, "Informe o frete.").parcelas());
        BigDecimal entrega = parcelasFrete.stream().map(Frete.Parcela::valor).reduce(BigDecimal.ZERO, BigDecimal::add);
        total = subtotal.add(embalagem.valor()).add(entrega);
    }

    public UUID numero() { return numero; }
    public Instant emissao() { return emissao; }
    public List<ItemCarrinho> itens() { return itens; }
    public BigDecimal subtotal() { return subtotal; }
    public Embalagem embalagem() { return embalagem; }
    public List<Frete.Parcela> parcelasFrete() { return parcelasFrete; }
    public BigDecimal total() { return total; }

    public static final class Builder {
        private final List<ItemCarrinho> itens;
        private Embalagem embalagem;
        private Frete frete;

        public Builder(List<ItemCarrinho> itens) { this.itens = List.copyOf(itens); }

        public Builder comEmbalagem(Embalagem embalagem) {
            this.embalagem = embalagem;
            return this;
        }

        public Builder comFrete(Frete frete) {
            this.frete = frete;
            return this;
        }

        public Comprovante construir() { return new Comprovante(this); }
    }
}
