package estudo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import compra.*;
import compra.frete.*;
import Model.*;
import java.util.*;
import java.math.BigDecimal;

class EmbalagemTest {
    private final Produto mouse = new Produto(7, "Mouse", "USB", new BigDecimal("89.90"), 2, null);

    @Test
    @DisplayName("Embalagem padrão é gratuita")
    void padrao() throws Exception {
        // Arrange
        var modalidade = new ModalidadeCheckout.Padrao();
        // Act
        var recibo = modalidade.preparar(List.of(new ItemCarrinho(mouse, 2)), new FreteNormal());
        // Assert
        assertEquals(new Embalagem("Padrão", new BigDecimal("0.00")), recibo.embalagem());
        assertEquals(new BigDecimal("189.80"), recibo.total());
    }

    @Test
    @DisplayName("Presente cobra uma taxa para duas unidades")
    void presente() throws Exception {
        // Arrange
        var modalidade = new ModalidadeCheckout.Presente();
        // Act
        var recibo = modalidade.preparar(List.of(new ItemCarrinho(mouse, 2)), new FreteExpresso());
        // Assert
        assertEquals(new Embalagem("Presente", new BigDecimal("5.00")), recibo.embalagem());
        assertEquals(new BigDecimal("204.80"), recibo.total());
    }
}
