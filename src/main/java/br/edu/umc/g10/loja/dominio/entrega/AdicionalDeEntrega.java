package br.edu.umc.g10.loja.dominio.entrega;

import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import java.util.function.UnaryOperator;

/**
 * Adicionais que o cliente pode marcar no carrinho. Cada adicional sabe qual decorator concreto
 * aplicar ({@link #decorar}); a lista de opções da tela é montada a partir deste enum.
 */
public enum AdicionalDeEntrega {
    SEGURO_CONTRA_QUEDAS("Seguro contra quedas", SeguroContraQuedas.VALOR_ADICIONAL, SeguroContraQuedas::new),
    SEGURO_CONTRA_ROUBOS("Seguro contra roubos", SeguroContraRoubos.VALOR_ADICIONAL, SeguroContraRoubos::new),
    EMBALAGEM_PARA_PRESENTE("Embalagem para presente", EmbalagemParaPresente.VALOR_ADICIONAL, EmbalagemParaPresente::new);

    private final String descricao;
    private final Dinheiro valorAdicional;
    private final UnaryOperator<Frete> decorador;

    AdicionalDeEntrega(String descricao, Dinheiro valorAdicional, UnaryOperator<Frete> decorador) {
        this.descricao = descricao;
        this.valorAdicional = valorAdicional;
        this.decorador = decorador;
    }

    public String getDescricao() {
        return descricao;
    }

    public Dinheiro getValorAdicional() {
        return valorAdicional;
    }

    /** Envolve o frete recebido com o decorator correspondente a este adicional. */
    public Frete decorar(Frete frete) {
        return decorador.apply(frete);
    }
}
