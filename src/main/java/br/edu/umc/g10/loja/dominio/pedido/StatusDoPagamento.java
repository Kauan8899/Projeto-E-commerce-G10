package br.edu.umc.g10.loja.dominio.pedido;

/** Situação do pagamento. No PIX simulado o pagamento é aprovado na confirmação do pedido. */
public enum StatusDoPagamento {
    APROVADO("Aprovado"),
    ESTORNADO("Estornado");

    private final String descricao;

    StatusDoPagamento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
