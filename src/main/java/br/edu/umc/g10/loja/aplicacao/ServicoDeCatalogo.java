package br.edu.umc.g10.loja.aplicacao;

import br.edu.umc.g10.loja.dominio.compartilhado.DadoDuplicadoException;
import br.edu.umc.g10.loja.dominio.compartilhado.Pagina;
import br.edu.umc.g10.loja.dominio.compartilhado.RecursoNaoEncontradoException;
import br.edu.umc.g10.loja.dominio.compartilhado.Regras;
import br.edu.umc.g10.loja.dominio.produto.Estoque;
import br.edu.umc.g10.loja.dominio.produto.Produto;
import br.edu.umc.g10.loja.dominio.produto.RepositorioDeProdutos;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import org.springframework.stereotype.Service;

/** Casos de uso do catálogo: busca paginada e manutenção de produtos pelo administrador. */
@Service
public class ServicoDeCatalogo {

    public static final int TAMANHO_MAXIMO_DA_PAGINA = 100;

    private final RepositorioDeProdutos produtos;
    private final Clock relogio;

    public ServicoDeCatalogo(RepositorioDeProdutos produtos, Clock relogio) {
        this.produtos = produtos;
        this.relogio = relogio;
    }

    public Pagina<Produto> buscar(String termo, int numeroDaPagina, int tamanhoDaPagina) {
        Regras.exigir(tamanhoDaPagina <= TAMANHO_MAXIMO_DA_PAGINA, "O tamanho da página aceita no máximo 100 itens.");
        return produtos.buscar(Objects.toString(termo, "").strip(), numeroDaPagina, tamanhoDaPagina);
    }

    public Produto buscarPorId(String id) {
        return produtos.buscarPorId(id).orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado."));
    }

    public Produto cadastrar(DadosDoProduto dados) {
        Instant agora = Instant.now(relogio);
        Produto produto = dados.paraProduto(null, agora, agora, null);
        recusarSkuRepetido(produto.sku());
        return produtos.salvar(produto);
    }

    /** Substitui os dados editáveis; mantém a data de cadastro e registra nova entrada se o estoque aumentou. */
    public Produto atualizar(String id, DadosDoProduto dados) {
        Produto atual = buscarPorId(id);
        Estoque estoqueAtual = atual.estoque();
        Instant ultimaEntrada = estoqueAtual.dataUltimaEntrada();
        if (dados.quantidadeDisponivel() > estoqueAtual.quantidadeDisponivel()) {
            ultimaEntrada = Instant.now(relogio);
        }
        Produto atualizado = dados.paraProduto(id, atual.dataCadastro(), ultimaEntrada, estoqueAtual.dataUltimaSaida());
        if (!atualizado.sku().equals(atual.sku())) {
            recusarSkuRepetido(atualizado.sku());
        }
        return produtos.salvar(atualizado);
    }

    public void excluir(String id) {
        if (!produtos.excluir(id)) {
            throw new RecursoNaoEncontradoException("Produto não encontrado.");
        }
    }

    private void recusarSkuRepetido(String sku) {
        if (produtos.existeComSku(sku)) {
            throw new DadoDuplicadoException("Já existe um produto com o SKU " + sku + ".");
        }
    }
}
