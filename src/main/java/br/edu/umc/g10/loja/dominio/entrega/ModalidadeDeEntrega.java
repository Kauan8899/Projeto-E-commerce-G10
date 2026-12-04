package br.edu.umc.g10.loja.dominio.entrega;

/**
 * Modalidades oferecidas ao cliente. Cada uma conhece a sua {@link FabricaDeFrete} e o prazo de entrega,
 * de modo que controllers e serviços escolhem a fábrica sem nenhum {@code if} ou {@code switch}.
 */
public enum ModalidadeDeEntrega {
    NORMAL("Normal", 7, new FabricaDeFreteNormal()),
    EXPRESSA("Expressa", 2, new FabricaDeFreteExpresso());

    private final String descricao;
    private final int prazoEmDias;
    private final FabricaDeFrete fabrica;

    ModalidadeDeEntrega(String descricao, int prazoEmDias, FabricaDeFrete fabrica) {
        this.descricao = descricao;
        this.prazoEmDias = prazoEmDias;
        this.fabrica = fabrica;
    }

    public String getDescricao() {
        return descricao;
    }

    public int getPrazoEmDias() {
        return prazoEmDias;
    }

    public FabricaDeFrete fabrica() {
        return fabrica;
    }
}
