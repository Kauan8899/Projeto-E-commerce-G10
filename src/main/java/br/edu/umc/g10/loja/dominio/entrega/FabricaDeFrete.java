package br.edu.umc.g10.loja.dominio.entrega;

import java.util.EnumSet;
import java.util.Set;

/**
 * Padrão Factory Method — papel <b>Creator</b>.
 *
 * <p>Define o algoritmo de montagem do frete ({@link #criarFrete}) e deixa para as subclasses a decisão de
 * qual frete básico instanciar ({@link #criarFreteBase}, o <i>factory method</i>). Assim, quem pede um frete
 * nunca escreve {@code new FreteNormal()} nem {@code new FreteExpresso()}: depende apenas desta abstração.
 * Uma nova modalidade (por exemplo, retirada na loja) exige só uma nova subclasse (Aberto/Fechado).</p>
 */
public abstract class FabricaDeFrete {

    /** Factory method: cada fábrica concreta decide qual {@link Frete} básico criar. */
    protected abstract Frete criarFreteBase();

    /**
     * Cria o frete básico e o decora com cada adicional escolhido (Decorator), sempre na mesma ordem,
     * para que a descrição exibida ao cliente seja previsível.
     */
    public final Frete criarFrete(Set<AdicionalDeEntrega> adicionais) {
        Frete frete = criarFreteBase();
        for (AdicionalDeEntrega adicional : emOrdem(adicionais)) {
            frete = adicional.decorar(frete);
        }
        return frete;
    }

    private static Set<AdicionalDeEntrega> emOrdem(Set<AdicionalDeEntrega> adicionais) {
        EnumSet<AdicionalDeEntrega> ordenados = EnumSet.noneOf(AdicionalDeEntrega.class);
        ordenados.addAll(adicionais);
        return ordenados;
    }
}
