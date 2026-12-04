package br.edu.umc.g10.loja.dominio.pedido;

import br.edu.umc.g10.loja.dominio.carrinho.Carrinho;
import br.edu.umc.g10.loja.dominio.cliente.Cliente;
import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import br.edu.umc.g10.loja.dominio.compartilhado.Regras;
import br.edu.umc.g10.loja.dominio.entrega.Frete;
import br.edu.umc.g10.loja.dominio.entrega.SelecaoDeEntrega;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Padrão Builder: monta o {@link Pedido} em etapas legíveis ({@code paraOCliente}, {@code comItensDo},
 * {@code comEntrega}, {@code comObservacoes}) e concentra os cálculos de subtotal, desconto, frete e total
 * em {@link #construir}. O frete vem da {@link SelecaoDeEntrega}, que usa o Factory Method e o Decorator.
 */
public final class ConstrutorDePedido {

    public static final int PERCENTUAL_DE_DESCONTO_NO_PIX = 5;
    private static final DateTimeFormatter FORMATO_DA_DATA_NO_NUMERO = DateTimeFormatter.ofPattern("yyyyMMdd");

    private Cliente cliente;
    private Carrinho carrinho = Carrinho.vazio();
    private SelecaoDeEntrega entrega = SelecaoDeEntrega.PADRAO;
    private String observacoes = "";

    public ConstrutorDePedido paraOCliente(Cliente cliente) {
        this.cliente = cliente;
        return this;
    }

    public ConstrutorDePedido comItensDo(Carrinho carrinho) {
        this.carrinho = carrinho;
        return this;
    }

    public ConstrutorDePedido comEntrega(SelecaoDeEntrega entrega) {
        this.entrega = entrega;
        return this;
    }

    public ConstrutorDePedido comObservacoes(String observacoes) {
        this.observacoes = observacoes;
        return this;
    }

    /** Calcula os valores e cria o pedido confirmado, com o pagamento PIX aprovado. */
    public Pedido construir(Instant momento) {
        Regras.obrigatorio(cliente, "o cliente do pedido");
        Regras.exigir(!carrinho.estaVazio(), "O carrinho está vazio.");
        Frete frete = entrega.montarFrete();
        Dinheiro subtotal = carrinho.subtotal();
        Dinheiro desconto = subtotal.percentual(PERCENTUAL_DE_DESCONTO_NO_PIX);
        Dinheiro total = subtotal.subtrair(desconto).somar(frete.custo());
        List<ItemDoPedido> itens = carrinho.itens().stream().map(ItemDoPedido::de).toList();
        return new Pedido(null, gerarNumero(momento), cliente.id(), StatusDoPedido.CONFIRMADO, momento, momento,
                subtotal, desconto, frete.custo(), frete.getDescricao(), entrega.prazoEmDias(), total, observacoes,
                cliente.endereco(), itens, Pagamento.pixAprovado(total, momento));
    }

    /** Número legível para o cliente, por exemplo {@code G10-20261203-7F3A9C21}. */
    private static String gerarNumero(Instant momento) {
        String data = FORMATO_DA_DATA_NO_NUMERO.format(momento.atZone(Pedido.FUSO_HORARIO_DA_LOJA));
        String sufixo = UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        return "G10-" + data + "-" + sufixo;
    }
}
