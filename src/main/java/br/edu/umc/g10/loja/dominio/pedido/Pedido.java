package br.edu.umc.g10.loja.dominio.pedido;

import br.edu.umc.g10.loja.dominio.cliente.Endereco;
import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import br.edu.umc.g10.loja.dominio.compartilhado.Regras;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

/**
 * Pedido confirmado. Relacionamentos: n:1 com o cliente (referência {@code clienteId}), 1:n com
 * {@link ItemDoPedido} e 1:1 com {@link Pagamento}. É criado pelo {@link ConstrutorDePedido} (Builder).
 *
 * <p>Quatorze atributos de negócio, sem contar identificadores: número, status, data de criação, data de
 * atualização, subtotal, valor do desconto, valor do frete, descrição da entrega, prazo de entrega em dias,
 * total, observações, endereço de entrega, itens e pagamento.</p>
 */
public record Pedido(String id, String numero, String clienteId, StatusDoPedido status, Instant dataCriacao,
                     Instant dataAtualizacao, Dinheiro subtotal, Dinheiro valorDesconto, Dinheiro valorFrete,
                     String descricaoEntrega, int prazoEntregaEmDias, Dinheiro total, String observacoes,
                     Endereco enderecoEntrega, List<ItemDoPedido> itens, Pagamento pagamento) {

    public static final ZoneId FUSO_HORARIO_DA_LOJA = ZoneId.of("America/Sao_Paulo");

    public Pedido {
        Regras.textoObrigatorio(numero, "o número do pedido", 40);
        Regras.obrigatorio(clienteId, "o cliente do pedido");
        Regras.obrigatorio(status, "o status do pedido");
        Regras.obrigatorio(dataCriacao, "a data de criação");
        Regras.obrigatorio(dataAtualizacao, "a data de atualização");
        Regras.obrigatorio(subtotal, "o subtotal");
        Regras.obrigatorio(valorDesconto, "o valor do desconto");
        Regras.obrigatorio(valorFrete, "o valor do frete");
        Regras.textoObrigatorio(descricaoEntrega, "a descrição da entrega", 200);
        Regras.exigir(prazoEntregaEmDias >= 1, "O prazo de entrega deve ser de pelo menos um dia.");
        Regras.obrigatorio(total, "o total");
        observacoes = Regras.textoOpcional(observacoes, "observações", 300);
        Regras.obrigatorio(enderecoEntrega, "o endereço de entrega");
        itens = List.copyOf(Regras.obrigatorio(itens, "os itens"));
        Regras.exigir(!itens.isEmpty(), "O pedido precisa de pelo menos um item.");
        Regras.obrigatorio(pagamento, "o pagamento");
    }

    public Pedido comId(String novoId) {
        return new Pedido(novoId, numero, clienteId, status, dataCriacao, dataAtualizacao, subtotal, valorDesconto,
                valorFrete, descricaoEntrega, prazoEntregaEmDias, total, observacoes, enderecoEntrega, itens, pagamento);
    }

    /** Data em que o pedido deve chegar, contada a partir da criação no fuso horário da loja. */
    public LocalDate dataPrevistaDeEntrega() {
        return dataCriacao.atZone(FUSO_HORARIO_DA_LOJA).toLocalDate().plusDays(prazoEntregaEmDias);
    }

    public int quantidadeDeUnidades() {
        return itens.stream().mapToInt(item -> item.quantidade().valor()).sum();
    }
}
