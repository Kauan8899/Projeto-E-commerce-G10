package br.edu.umc.g10.loja.dominio.produto;

import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import br.edu.umc.g10.loja.dominio.compartilhado.Quantidade;
import br.edu.umc.g10.loja.dominio.compartilhado.Regras;
import java.time.Instant;
import java.util.Locale;

/**
 * Produto do catálogo. Relacionamento 1:1 com {@link Estoque} (embutido).
 *
 * <p>Quatorze atributos de negócio, sem contar o identificador: SKU, nome, descrição, categoria, marca,
 * modelo, preço, preço promocional, peso em gramas, garantia em meses, imagem, ativo, data de cadastro e
 * estoque.</p>
 *
 * @param precoPromocional opcional; quando informado, precisa ser menor que o preço normal
 */
public record Produto(String id, String sku, String nome, String descricao, Categoria categoria, String marca,
                      String modelo, Dinheiro preco, Dinheiro precoPromocional, int pesoEmGramas, int garantiaEmMeses,
                      String imagem, boolean ativo, Instant dataCadastro, Estoque estoque) {

    private static final String FORMATO_DO_SKU = "[A-Z0-9-]{3,30}";
    private static final String FORMATO_DA_IMAGEM = "([a-z0-9_-]+\\.(png|jpg|webp))?";
    private static final int GARANTIA_MAXIMA_EM_MESES = 120;

    public Produto {
        sku = Regras.textoObrigatorio(sku, "o SKU", 30).toUpperCase(Locale.ROOT);
        Regras.exigir(sku.matches(FORMATO_DO_SKU), "O SKU aceita apenas letras, números e hífen.");
        nome = Regras.textoObrigatorio(nome, "o nome do produto", 120);
        descricao = Regras.textoObrigatorio(descricao, "a descrição", 500);
        Regras.obrigatorio(categoria, "a categoria");
        marca = Regras.textoObrigatorio(marca, "a marca", 60);
        modelo = Regras.textoObrigatorio(modelo, "o modelo", 60);
        Regras.exigir(Regras.obrigatorio(preco, "o preço").compareTo(Dinheiro.ZERO) > 0, "O preço deve ser maior que zero.");
        Regras.exigir(precoPromocionalValido(preco, precoPromocional), "O preço promocional deve ser menor que o preço normal.");
        Regras.exigir(pesoEmGramas >= 1, "Informe o peso em gramas.");
        Regras.exigir(garantiaEmMeses >= 0, "A garantia não pode ser negativa.");
        Regras.exigir(garantiaEmMeses <= GARANTIA_MAXIMA_EM_MESES, "A garantia aceita no máximo 120 meses.");
        imagem = Regras.textoOpcional(imagem, "imagem", 100);
        Regras.exigir(imagem.matches(FORMATO_DA_IMAGEM), "A imagem deve ser um arquivo .png, .jpg ou .webp.");
        Regras.obrigatorio(dataCadastro, "a data de cadastro");
        Regras.obrigatorio(estoque, "o estoque");
    }

    /** Preço cobrado do cliente: o promocional quando existir, senão o normal. */
    public Dinheiro precoDeVenda() {
        if (emPromocao()) {
            return precoPromocional;
        }
        return preco;
    }

    public boolean emPromocao() {
        return precoPromocional != null;
    }

    /** O produto pode ser vendido se estiver ativo e houver unidades suficientes no estoque. */
    public boolean disponivelPara(Quantidade quantidade) {
        return ativo && estoque.possui(quantidade);
    }

    public Produto comId(String novoId) {
        return new Produto(novoId, sku, nome, descricao, categoria, marca, modelo, preco, precoPromocional,
                pesoEmGramas, garantiaEmMeses, imagem, ativo, dataCadastro, estoque);
    }

    public Produto comEstoque(Estoque novoEstoque) {
        return new Produto(id, sku, nome, descricao, categoria, marca, modelo, preco, precoPromocional,
                pesoEmGramas, garantiaEmMeses, imagem, ativo, dataCadastro, novoEstoque);
    }

    private static boolean precoPromocionalValido(Dinheiro preco, Dinheiro precoPromocional) {
        return precoPromocional == null || precoPromocional.ehMenorQue(preco);
    }
}
