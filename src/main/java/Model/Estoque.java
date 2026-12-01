package Model;

/** Movimento de saída de uma linha do pedido. O saldo atual continua em produto. */
public record Estoque(int quantidadeVendida, int saldoApos) {
    public int saldoAntes() { return Math.addExact(saldoApos, quantidadeVendida); }
}
