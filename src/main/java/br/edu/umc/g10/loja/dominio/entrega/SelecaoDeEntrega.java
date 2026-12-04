package br.edu.umc.g10.loja.dominio.entrega;

import br.edu.umc.g10.loja.dominio.compartilhado.Regras;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** Escolha de entrega feita pelo cliente: a modalidade e os adicionais marcados. */
public record SelecaoDeEntrega(ModalidadeDeEntrega modalidade, Set<AdicionalDeEntrega> adicionais) {

    /** Seleção inicial do carrinho: entrega normal, sem adicionais. */
    public static final SelecaoDeEntrega PADRAO = new SelecaoDeEntrega(ModalidadeDeEntrega.NORMAL, Set.of());

    public SelecaoDeEntrega {
        Regras.obrigatorio(modalidade, "a modalidade de entrega");
        EnumSet<AdicionalDeEntrega> copia = EnumSet.noneOf(AdicionalDeEntrega.class);
        copia.addAll(Regras.obrigatorio(adicionais, "os adicionais"));
        adicionais = Collections.unmodifiableSet(copia);
    }

    /** Pede à fábrica da modalidade (Factory Method) o frete já decorado com os adicionais (Decorator). */
    public Frete montarFrete() {
        return modalidade.fabrica().criarFrete(adicionais);
    }

    public int prazoEmDias() {
        return modalidade.getPrazoEmDias();
    }

    public boolean possui(AdicionalDeEntrega adicional) {
        return adicionais.contains(adicional);
    }
}
