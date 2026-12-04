package br.edu.umc.g10.loja.aplicacao;

import br.edu.umc.g10.loja.dominio.carrinho.AdicionarAoCarrinho;
import br.edu.umc.g10.loja.dominio.carrinho.AlterarQuantidadeNoCarrinho;
import br.edu.umc.g10.loja.dominio.carrinho.Carrinho;
import br.edu.umc.g10.loja.dominio.carrinho.ComandoDoCarrinho;
import br.edu.umc.g10.loja.dominio.carrinho.RemoverDoCarrinho;
import br.edu.umc.g10.loja.dominio.produto.Produto;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Padrão Command — papel <b>Invoker</b>: recebe a intenção do usuário, cria o comando correspondente com o
 * produto atualizado do catálogo e o executa sobre o carrinho.
 */
@Service
public class ServicoDeCarrinho {

    private final ServicoDeCatalogo catalogo;

    public ServicoDeCarrinho(ServicoDeCatalogo catalogo) {
        this.catalogo = catalogo;
    }

    public Carrinho adicionar(Carrinho carrinho, String produtoId) {
        return executar(new AdicionarAoCarrinho(catalogo.buscarPorId(produtoId)), carrinho);
    }

    public Carrinho alterarQuantidade(Carrinho carrinho, String produtoId, int novaQuantidade) {
        return executar(new AlterarQuantidadeNoCarrinho(catalogo.buscarPorId(produtoId), novaQuantidade), carrinho);
    }

    public Carrinho remover(Carrinho carrinho, String produtoId) {
        return executar(new RemoverDoCarrinho(produtoId), carrinho);
    }

    /** Monta um carrinho novo com as quantidades pedidas (usado pela API de pedidos). */
    public Carrinho montar(List<ItemSolicitado> itensSolicitados) {
        Carrinho carrinho = Carrinho.vazio();
        for (ItemSolicitado solicitado : itensSolicitados) {
            Produto produto = catalogo.buscarPorId(solicitado.produtoId());
            carrinho = executar(new AdicionarAoCarrinho(produto), carrinho);
            carrinho = executar(new AlterarQuantidadeNoCarrinho(produto, solicitado.quantidade()), carrinho);
        }
        return carrinho;
    }

    private static Carrinho executar(ComandoDoCarrinho comando, Carrinho carrinho) {
        return comando.executarEm(carrinho);
    }
}
