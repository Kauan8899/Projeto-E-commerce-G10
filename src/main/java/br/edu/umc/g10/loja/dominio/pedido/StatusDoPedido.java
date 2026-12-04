package br.edu.umc.g10.loja.dominio.pedido;

/** Etapas do ciclo de vida de um pedido. */
public enum StatusDoPedido {
    CONFIRMADO("Confirmado"),
    EM_SEPARACAO("Em separação"),
    ENVIADO("Enviado"),
    ENTREGUE("Entregue"),
    CANCELADO("Cancelado");

    private final String descricao;

    StatusDoPedido(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
