package br.edu.umc.g10.loja.dominio.pedido;

/** Formas de pagamento aceitas. O projeto simula apenas o PIX, que dá direito a desconto. */
public enum FormaDePagamento {
    PIX("PIX (simulado)");

    private final String descricao;

    FormaDePagamento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
