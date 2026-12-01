package estudo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import compra.*;
import compra.frete.*;
import Model.*;
import java.util.*;
import java.math.BigDecimal;

class ComandoCarrinhoTest {
    private final Produto mouse = new Produto(7, "Mouse", "USB", new BigDecimal("89.90"), 2, null);

    @Test
    @DisplayName("Adicionar inicia a linha com uma unidade")
    void adicionar() throws Exception {
        // Arrange
        var comando = new ComandoCarrinho.Adicionar(mouse);
        // Act
        var novo = comando.executar(List.of());
        // Assert
        assertEquals(List.of(new ItemCarrinho(mouse, 1)), novo);
    }

    @Test
    @DisplayName("Adicionar o mesmo produto agrupa as unidades")
    void agrupar() throws Exception {
        // Arrange
        var inicial = List.of(new ItemCarrinho(mouse, 1));
        // Act
        var novo = new ComandoCarrinho.Adicionar(mouse).executar(inicial);
        // Assert
        assertEquals(List.of(new ItemCarrinho(mouse, 2)), novo);
    }

    @Test
    @DisplayName("Adicionar além do estoque é rejeitado")
    void limite() throws Exception {
        // Arrange
        var cheio = List.of(new ItemCarrinho(mouse, 2));
        // Act
        var erro = assertThrows(IllegalArgumentException.class, () -> new ComandoCarrinho.Adicionar(mouse).executar(cheio));
        // Assert
        assertEquals("Estoque insuficiente.", erro.getMessage());
    }

    @Test
    @DisplayName("Atualizar a quantidade para zero remove a linha")
    void atualizar() throws Exception {
        // Arrange
        var inicial = List.of(new ItemCarrinho(mouse, 1));
        // Act
        var novo = new ComandoCarrinho.Atualizar(mouse, 0).executar(inicial);
        // Assert
        assertTrue(novo.isEmpty());
    }

    @Test
    @DisplayName("Falha na atualização preserva o estado anterior")
    void falha() throws Exception {
        // Arrange
        var inicial = List.of(new ItemCarrinho(mouse, 1));
        // Act
        var erro = assertThrows(IllegalArgumentException.class, () -> new ComandoCarrinho.Atualizar(mouse, 3).executar(inicial));
        // Assert
        assertEquals("Quantidade acima do estoque.", erro.getMessage());
        assertEquals(1, inicial.get(0).quantidade());
    }

    @Test
    @DisplayName("Remover ID ausente mantém as outras linhas")
    void remover() throws Exception {
        // Arrange
        var inicial = List.of(new ItemCarrinho(mouse, 1));
        // Act
        var novo = new ComandoCarrinho.Remover(99).executar(inicial);
        // Assert
        assertEquals(inicial, novo);
    }

    @Test
    @DisplayName("Linha do carrinho exige quantidade positiva")
    void quantidade() throws Exception {
        // Arrange
        int quantidade = 0;
        // Act
        var erro = assertThrows(IllegalArgumentException.class, () -> new ItemCarrinho(mouse, quantidade));
        // Assert
        assertEquals("Quantidade deve ser positiva.", erro.getMessage());
    }
}
