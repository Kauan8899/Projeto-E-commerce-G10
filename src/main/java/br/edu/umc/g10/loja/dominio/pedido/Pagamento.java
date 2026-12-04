package br.edu.umc.g10.loja.dominio.pedido;

import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import br.edu.umc.g10.loja.dominio.compartilhado.Regras;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

/** Pagamento do pedido. Relacionamento 1:1 com {@link Pedido}, embutido no documento do pedido. */
public record Pagamento(FormaDePagamento forma, StatusDoPagamento status, Dinheiro valor, String codigoTransacao,
                        String chavePix, Instant dataPagamento) {

    /** Chave PIX fictícia da loja, exibida no comprovante. */
    public static final String CHAVE_PIX_DA_LOJA = "pix@g10store.com.br";

    public Pagamento {
        Regras.obrigatorio(forma, "a forma de pagamento");
        Regras.obrigatorio(status, "a situação do pagamento");
        Regras.obrigatorio(valor, "o valor pago");
        Regras.textoObrigatorio(codigoTransacao, "o código da transação", 40);
        Regras.textoObrigatorio(chavePix, "a chave PIX", 100);
        Regras.obrigatorio(dataPagamento, "a data do pagamento");
    }

    /** Registra um pagamento PIX simulado e aprovado no momento informado. */
    public static Pagamento pixAprovado(Dinheiro valor, Instant momento) {
        String codigo = "PIX-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase(Locale.ROOT);
        return new Pagamento(FormaDePagamento.PIX, StatusDoPagamento.APROVADO, valor, codigo, CHAVE_PIX_DA_LOJA, momento);
    }
}
