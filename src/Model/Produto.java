package Model;

public class Produto {
    int id;
    String nome;
    String descricao;
    double preco;
    int estoque;
    private String imagem;
    public Produto(String nome, String descricao, double preco, int estoque, String imagem) {
        this.nome=nome;
        this.descricao=descricao;
        this.preco=preco;
        this.estoque=estoque;
        this.imagem=imagem;
    }
    public Produto() {

    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }

    public int getEstoque() {
        return estoque;
    }

    public void setEstoque(int estoque) {
        this.estoque = estoque;
    }

    public String getImagem() {
        return imagem;
    }

    public void setImagem(String imagem) {
        this.imagem = imagem;
    }


}

