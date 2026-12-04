package br.edu.umc.g10.loja.dominio.produto;

/** Categoria usada para organizar o catálogo de periféricos. */
public enum Categoria {
    PERIFERICOS("Periféricos"),
    AUDIO("Áudio"),
    MONITORES("Monitores"),
    MOVEIS("Móveis"),
    ARMAZENAMENTO("Armazenamento"),
    VIDEO("Vídeo");

    private final String descricao;

    Categoria(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
