package br.edu.umc.g10.loja.aplicacao;

import br.edu.umc.g10.loja.dominio.carrinho.Carrinho;
import br.edu.umc.g10.loja.dominio.carrinho.ItemDoCarrinho;
import br.edu.umc.g10.loja.dominio.compartilhado.RegraDeNegocioVioladaException;
import br.edu.umc.g10.loja.dominio.entrega.SelecaoDeEntrega;
import br.edu.umc.g10.loja.dominio.pedido.ConstrutorDePedido;
import br.edu.umc.g10.loja.dominio.pedido.Pedido;
import br.edu.umc.g10.loja.dominio.pedido.RepositorioDePedidos;
import br.edu.umc.g10.loja.dominio.produto.RepositorioDeProdutos;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Caso de uso de finalizar a compra. Depende apenas de portas (interfaces) do domínio, nunca do MongoDB
 * diretamente (Inversão de Dependência), o que permite testá-lo com dublês.
 */
@Service
public class ServicoDeCompra {

    private final ServicoDeClientes servicoDeClientes;
    private final RepositorioDeProdutos produtos;
    private final RepositorioDePedidos pedidos;
    private final Clock relogio;

    public ServicoDeCompra(ServicoDeClientes servicoDeClientes, RepositorioDeProdutos produtos,
                           RepositorioDePedidos pedidos, Clock relogio) {
        this.servicoDeClientes = servicoDeClientes;
        this.produtos = produtos;
        this.pedidos = pedidos;
        this.relogio = relogio;
    }

    /** Calcula o pedido sem gravar nada: usado no carrinho e no checkout para mostrar os valores. */
    public Pedido previsualizar(String emailDoCliente, Carrinho carrinho, SelecaoDeEntrega entrega) {
        return montarPedido(emailDoCliente, carrinho, entrega, "");
    }

    /**
     * Recalcula o pedido com os preços e estoques atuais, dá baixa no estoque item a item e grava o pedido.
     * Se qualquer passo falhar, devolve ao estoque o que já tinha sido baixado.
     */
    public Pedido finalizar(String emailDoCliente, Carrinho carrinho, SelecaoDeEntrega entrega, String observacoes) {
        Carrinho carrinhoAtualizado = comDadosAtuais(carrinho);
        Pedido pedido = montarPedido(emailDoCliente, carrinhoAtualizado, entrega, observacoes);
        List<ItemDoCarrinho> itensBaixados = new ArrayList<>();
        try {
            carrinhoAtualizado.itens().forEach(item -> darBaixa(item, pedido.dataCriacao(), itensBaixados));
            return pedidos.salvar(pedido);
        } catch (RuntimeException falha) {
            itensBaixados.forEach(item -> produtos.devolverAoEstoque(item.produto().id(), item.quantidade()));
            throw falha;
        }
    }

    private Pedido montarPedido(String emailDoCliente, Carrinho carrinho, SelecaoDeEntrega entrega, String observacoes) {
        return new ConstrutorDePedido()
                .paraOCliente(servicoDeClientes.buscarPorEmail(emailDoCliente))
                .comItensDo(carrinho)
                .comEntrega(entrega)
                .comObservacoes(observacoes)
                .construir(Instant.now(relogio));
    }

    /** O carrinho guarda o produto do momento em que foi adicionado; aqui ele é trocado pelo produto atual. */
    private Carrinho comDadosAtuais(Carrinho carrinho) {
        Carrinho atualizado = Carrinho.vazio();
        for (ItemDoCarrinho item : carrinho.itens()) {
            String produtoId = item.produto().id();
            atualizado = atualizado.incluir(new ItemDoCarrinho(
                    produtos.buscarPorId(produtoId).orElseThrow(() -> produtoIndisponivel(item)), item.quantidade()));
        }
        return atualizado;
    }

    /** Baixa o estoque de um item e o registra entre os já baixados, para poder devolvê-lo se algo falhar depois. */
    private void darBaixa(ItemDoCarrinho item, Instant momento, List<ItemDoCarrinho> itensBaixados) {
        if (!produtos.darBaixaNoEstoque(item.produto().id(), item.quantidade(), momento)) {
            throw new RegraDeNegocioVioladaException(
                    "O estoque de " + item.produto().nome() + " mudou enquanto você comprava. Atualize o carrinho.");
        }
        itensBaixados.add(item);
    }

    private static RegraDeNegocioVioladaException produtoIndisponivel(ItemDoCarrinho item) {
        return new RegraDeNegocioVioladaException(item.produto().nome() + " não está mais disponível.");
    }
}
