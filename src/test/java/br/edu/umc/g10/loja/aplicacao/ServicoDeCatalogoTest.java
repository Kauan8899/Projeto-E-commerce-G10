package br.edu.umc.g10.loja.aplicacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.umc.g10.loja.DadosDeTeste;
import br.edu.umc.g10.loja.dominio.compartilhado.DadoDuplicadoException;
import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import br.edu.umc.g10.loja.dominio.compartilhado.Pagina;
import br.edu.umc.g10.loja.dominio.compartilhado.RecursoNaoEncontradoException;
import br.edu.umc.g10.loja.dominio.pedido.Pedido;
import br.edu.umc.g10.loja.dominio.produto.Categoria;
import br.edu.umc.g10.loja.dominio.produto.Produto;
import br.edu.umc.g10.loja.dominio.produto.RepositorioDeProdutos;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ServicoDeCatalogoTest {

    private static final Instant AGORA = Instant.parse("2026-12-10T12:00:00Z");

    private final RepositorioDeProdutos produtos = mock(RepositorioDeProdutos.class);
    private final ServicoDeCatalogo servico = new ServicoDeCatalogo(produtos,
            Clock.fixed(AGORA, Pedido.FUSO_HORARIO_DA_LOJA));
    private final Produto existente = DadosDeTeste.produto();

    @BeforeEach
    void prepararDubles() {
        when(produtos.salvar(any())).thenAnswer(chamada -> chamada.getArgument(0));
        when(produtos.buscarPorId("produto-1")).thenReturn(Optional.of(existente));
    }

    @Test
    void buscaComTermoSemEspacosETermoNuloViraVazio() {
        Pagina<Produto> pagina = new Pagina<>(List.of(existente), 0, 20, 1);
        when(produtos.buscar("mouse", 0, 20)).thenReturn(pagina);
        when(produtos.buscar("", 1, 5)).thenReturn(new Pagina<>(List.of(), 1, 5, 0));

        assertThat(servico.buscar("  mouse ", 0, 20)).isEqualTo(pagina);
        assertThat(servico.buscar(null, 1, 5).itens()).isEmpty();
        assertThatThrownBy(() -> servico.buscar("", 0, 101)).hasMessage("O tamanho da página aceita no máximo 100 itens.");
    }

    @Test
    void buscaPorIdOuInformaQueNaoEncontrou() {
        assertThat(servico.buscarPorId("produto-1")).isEqualTo(existente);
        assertThatThrownBy(() -> servico.buscarPorId("x")).isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessage("Produto não encontrado.");
    }

    @Test
    void cadastraComDatasDoMomentoERecusaSkuRepetido() {
        Produto cadastrado = servico.cadastrar(dados("NOVO-1", 10));

        assertThat(cadastrado.dataCadastro()).isEqualTo(AGORA);
        assertThat(cadastrado.estoque().dataUltimaEntrada()).isEqualTo(AGORA);
        assertThat(cadastrado.estoque().dataUltimaSaida()).isNull();

        when(produtos.existeComSku("NOVO-1")).thenReturn(true);
        assertThatThrownBy(() -> servico.cadastrar(dados("NOVO-1", 10))).isInstanceOf(DadoDuplicadoException.class)
                .hasMessage("Já existe um produto com o SKU NOVO-1.");
    }

    @Test
    void atualizarMantemACadastroERegistraEntradaQuandoOEstoqueAumenta() {
        Produto comMaisEstoque = servico.atualizar("produto-1", dados(existente.sku(), 20));
        Produto comMesmoEstoque = servico.atualizar("produto-1", dados(existente.sku(), 10));

        assertThat(comMaisEstoque.id()).isEqualTo("produto-1");
        assertThat(comMaisEstoque.dataCadastro()).isEqualTo(existente.dataCadastro());
        assertThat(comMaisEstoque.estoque().dataUltimaEntrada()).isEqualTo(AGORA);
        assertThat(comMesmoEstoque.estoque().dataUltimaEntrada()).isEqualTo(existente.estoque().dataUltimaEntrada());
        verify(produtos, never()).existeComSku(anyString());
    }

    @Test
    void atualizarComOutroSkuConfereSeEleJaExiste() {
        assertThat(servico.atualizar("produto-1", dados("OUTRO-1", 10)).sku()).isEqualTo("OUTRO-1");

        when(produtos.existeComSku("OUTRO-2")).thenReturn(true);
        assertThatThrownBy(() -> servico.atualizar("produto-1", dados("OUTRO-2", 10)))
                .isInstanceOf(DadoDuplicadoException.class);
    }

    @Test
    void excluiOuInformaQueNaoEncontrou() {
        when(produtos.excluir("produto-1")).thenReturn(true);

        servico.excluir("produto-1");

        verify(produtos).excluir("produto-1");
        assertThatThrownBy(() -> servico.excluir("x")).isInstanceOf(RecursoNaoEncontradoException.class);
    }

    private static DadosDoProduto dados(String sku, int quantidadeDisponivel) {
        return new DadosDoProduto(sku, "Mouse gamer", "Mouse óptico", Categoria.PERIFERICOS, "Vortex", "VX-200",
                Dinheiro.de("89.90"), null, 85, 12, "mouse.png", true, quantidadeDisponivel, 0, 2, 50, "Corredor A",
                "LOTE-1", Dinheiro.de("40.00"));
    }
}
