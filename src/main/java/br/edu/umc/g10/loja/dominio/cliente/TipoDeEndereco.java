package br.edu.umc.g10.loja.dominio.cliente;

/** Indica se o endereço de entrega é residencial ou comercial. */
public enum TipoDeEndereco {
    RESIDENCIAL("Residencial"),
    COMERCIAL("Comercial");

    private final String descricao;

    TipoDeEndereco(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
