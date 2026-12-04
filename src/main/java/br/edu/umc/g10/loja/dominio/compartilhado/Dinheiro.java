package br.edu.umc.g10.loja.dominio.compartilhado;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Valor monetário em reais. Usa {@link BigDecimal} com duas casas decimais para evitar os erros de
 * arredondamento do {@code double}. Nunca é negativo (Calistenia: primitivo encapsulado com regras próprias).
 */
public record Dinheiro(BigDecimal valor) implements Comparable<Dinheiro> {

    public static final Dinheiro ZERO = new Dinheiro(BigDecimal.ZERO);
    private static final Locale BRASIL = Locale.forLanguageTag("pt-BR");
    private static final BigDecimal CEM = BigDecimal.valueOf(100);

    public Dinheiro {
        Regras.obrigatorio(valor, "um valor em dinheiro");
        Regras.exigir(valor.signum() >= 0, "Valores em dinheiro não podem ser negativos.");
        valor = valor.setScale(2, RoundingMode.HALF_EVEN);
    }

    /** Cria um valor a partir de um texto como {@code "89.90"}. */
    public static Dinheiro de(String valor) {
        return new Dinheiro(new BigDecimal(valor));
    }

    public Dinheiro somar(Dinheiro outro) {
        return new Dinheiro(valor.add(outro.valor));
    }

    public Dinheiro subtrair(Dinheiro outro) {
        return new Dinheiro(valor.subtract(outro.valor));
    }

    public Dinheiro multiplicar(int quantidade) {
        return new Dinheiro(valor.multiply(BigDecimal.valueOf(quantidade)));
    }

    /** Calcula uma porcentagem deste valor, por exemplo 5% de desconto. */
    public Dinheiro percentual(int porcentagem) {
        return new Dinheiro(valor.multiply(BigDecimal.valueOf(porcentagem)).divide(CEM, 2, RoundingMode.HALF_EVEN));
    }

    public boolean ehMenorQue(Dinheiro outro) {
        return compareTo(outro) < 0;
    }

    /** Valor no formato brasileiro, por exemplo {@code R$ 1.234,50}. */
    public String formatado() {
        return NumberFormat.getCurrencyInstance(BRASIL).format(valor).replace(' ', ' ');
    }

    @Override
    public int compareTo(Dinheiro outro) {
        return valor.compareTo(outro.valor);
    }

    @Override
    public String toString() {
        return formatado();
    }
}
