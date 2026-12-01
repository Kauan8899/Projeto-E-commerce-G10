package Model;

import java.math.BigDecimal;

public record Produto(int id, String nome, String descricao, BigDecimal preco, int estoque, String imagem) {
    // As JSPs originais usam os acessores JavaBean.
    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public BigDecimal getPreco() { return preco; }
    public int getEstoque() { return estoque; }
    public String getImagem() { return imagem; }
}
