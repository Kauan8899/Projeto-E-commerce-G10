package estudo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import compra.*;
import compra.frete.*;
import Model.*;
import java.util.*;
import java.math.BigDecimal;

class ComprovanteTest {
    private final Produto mouse = new Produto(7, "Mouse", "USB", new BigDecimal("89.90"), 2, null);

    @Test
    @DisplayName("Builder conserva os itens e os valores da compra")
    void congela() throws Exception {
        // Arrange
        var item = new ItemCarrinho(mouse, 2);
        var origem = new ArrayList<>(List.of(item));
        // Act
        var recibo = new Comprovante.Builder(origem)
                .comEmbalagem(new Embalagem("Presente", Tarifas.PRESENTE))
                .comFrete(new SelecaoFrete(true, true, true).montar()).construir();
        origem.clear();
        // Assert
        assertEquals(List.of(item), recibo.itens());
        assertEquals(new BigDecimal("179.80"), recibo.subtotal());
        assertEquals(new BigDecimal("214.80"), recibo.total());
        assertEquals(3, recibo.parcelasFrete().size());
    }

    @Test
    @DisplayName("Builder recusa pedido sem itens")
    void vazio() throws Exception {
        // Arrange
        var builder = new Comprovante.Builder(List.of());
        // Act
        var erro = assertThrows(IllegalArgumentException.class, builder::construir);
        // Assert
        assertEquals("Carrinho vazio.", erro.getMessage());
    }
}
