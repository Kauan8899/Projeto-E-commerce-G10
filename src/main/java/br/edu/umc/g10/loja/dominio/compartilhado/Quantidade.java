package br.edu.umc.g10.loja.dominio.compartilhado;

/** Quantidade de unidades de um produto. Sempre positiva (Calistenia: primitivo encapsulado). */
public record Quantidade(int valor) {

    public Quantidade {
        Regras.exigir(valor >= 1, "A quantidade deve ser de pelo menos uma unidade.");
    }

    public Quantidade somar(int unidades) {
        return new Quantidade(valor + unidades);
    }
}
