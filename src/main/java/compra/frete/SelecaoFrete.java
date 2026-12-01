package compra.frete;

public record SelecaoFrete(boolean expresso, boolean quedas, boolean roubos) {
    public static final SelecaoFrete INICIAL = new SelecaoFrete(false, false, false);

    public Frete montar() {
        Frete frete = expresso ? new FreteExpresso() : new FreteNormal();
        if (quedas) frete = new SeguroContraQuedas(frete);
        if (roubos) frete = new SeguroContraRoubos(frete);
        return frete;
    }
}
