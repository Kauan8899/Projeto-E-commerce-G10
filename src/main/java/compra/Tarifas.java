package compra;

import java.math.BigDecimal;

/** Valores demonstrativos em reais, cobrados uma vez por pedido. */
public final class Tarifas {
    public static final BigDecimal NORMAL = new BigDecimal("10.00");
    public static final BigDecimal EXPRESSO = new BigDecimal("20.00");
    public static final BigDecimal QUEDAS = new BigDecimal("3.00");
    public static final BigDecimal ROUBOS = new BigDecimal("7.00");
    public static final BigDecimal PADRAO = new BigDecimal("0.00");
    public static final BigDecimal PRESENTE = new BigDecimal("5.00");

    private Tarifas() {}
}
