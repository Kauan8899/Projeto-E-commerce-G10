package br.edu.umc.g10.loja.dominio.produto;

import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import br.edu.umc.g10.loja.dominio.compartilhado.Quantidade;
import br.edu.umc.g10.loja.dominio.compartilhado.Regras;
import java.time.Instant;

/**
 * Estoque de um produto. Relacionamento 1:1 com {@link Produto}: fica embutido no documento do produto,
 * o que permite dar baixa de forma atômica no MongoDB.
 *
 * <p>Dez atributos de negócio: quantidade disponível, quantidade reservada, quantidade mínima,
 * quantidade máxima, localização, lote, custo médio unitário, situação, data da última entrada e
 * data da última saída. A situação é sempre recalculada, nunca informada.</p>
 */
public record Estoque(int quantidadeDisponivel, int quantidadeReservada, int quantidadeMinima, int quantidadeMaxima,
                      String localizacao, String lote, Dinheiro custoMedioUnitario, SituacaoDoEstoque situacao,
                      Instant dataUltimaEntrada, Instant dataUltimaSaida) {

    public Estoque {
        Regras.exigir(quantidadeDisponivel >= 0, "A quantidade disponível não pode ser negativa.");
        Regras.exigir(quantidadeReservada >= 0, "A quantidade reservada não pode ser negativa.");
        Regras.exigir(quantidadeReservada <= quantidadeDisponivel, "A reserva não pode passar da quantidade disponível.");
        Regras.exigir(quantidadeMinima >= 0, "A quantidade mínima não pode ser negativa.");
        Regras.exigir(quantidadeMaxima >= 1, "A quantidade máxima deve ser de pelo menos uma unidade.");
        Regras.exigir(quantidadeMinima < quantidadeMaxima, "A quantidade mínima deve ser menor que a máxima.");
        Regras.exigir(quantidadeDisponivel <= quantidadeMaxima, "A quantidade disponível passa da capacidade máxima.");
        localizacao = Regras.textoObrigatorio(localizacao, "a localização no depósito", 40);
        lote = Regras.textoObrigatorio(lote, "o lote", 40);
        Regras.obrigatorio(custoMedioUnitario, "o custo médio unitário");
        Regras.obrigatorio(dataUltimaEntrada, "a data da última entrada");
        situacao = SituacaoDoEstoque.calcular(quantidadeDisponivel - quantidadeReservada, quantidadeMinima);
    }

    /** Unidades que podem ser vendidas: o disponível menos o que já está reservado. */
    public int quantidadeParaVenda() {
        return quantidadeDisponivel - quantidadeReservada;
    }

    public boolean possui(Quantidade quantidade) {
        return quantidade.valor() <= quantidadeParaVenda();
    }

    /** Registra a saída das unidades vendidas e devolve o novo estado do estoque. */
    public Estoque darBaixa(Quantidade quantidade, Instant momentoDaSaida) {
        Regras.exigir(possui(quantidade), "Estoque insuficiente.");
        return new Estoque(quantidadeDisponivel - quantidade.valor(), quantidadeReservada, quantidadeMinima,
                quantidadeMaxima, localizacao, lote, custoMedioUnitario, situacao, dataUltimaEntrada, momentoDaSaida);
    }

    /** Devolve unidades de uma compra que não foi concluída. */
    public Estoque devolver(Quantidade quantidade) {
        return new Estoque(quantidadeDisponivel + quantidade.valor(), quantidadeReservada, quantidadeMinima,
                quantidadeMaxima, localizacao, lote, custoMedioUnitario, situacao, dataUltimaEntrada, dataUltimaSaida);
    }
}
