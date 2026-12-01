package estudo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import compra.*;
import compra.frete.*;
import Model.*;
import java.util.*;
import java.math.BigDecimal;

class FreteTest {

    @Test
    @DisplayName("Entrega normal")
    void freteNormalSemSeguro() throws Exception {
        // Arrange
        SelecaoFrete selecao = new SelecaoFrete(false, false, false);
        // Act
        Frete frete = selecao.montar();
        // Assert
        assertEquals(new BigDecimal("10.00"), frete.valor());
        assertEquals(List.of("Entrega normal"),
                frete.parcelas().stream().map(Frete.Parcela::descricao).toList());
    }

    @Test
    @DisplayName("Entrega normal + Seguro contra quedas")
    void freteNormalComQuedas() throws Exception {
        // Arrange
        SelecaoFrete selecao = new SelecaoFrete(false, true, false);
        // Act
        Frete frete = selecao.montar();
        // Assert
        assertEquals(new BigDecimal("13.00"), frete.valor());
        assertEquals(List.of("Entrega normal", "Seguro contra quedas"),
                frete.parcelas().stream().map(Frete.Parcela::descricao).toList());
    }

    @Test
    @DisplayName("Entrega normal + Seguro contra roubos")
    void freteNormalComRoubos() throws Exception {
        // Arrange
        SelecaoFrete selecao = new SelecaoFrete(false, false, true);
        // Act
        Frete frete = selecao.montar();
        // Assert
        assertEquals(new BigDecimal("17.00"), frete.valor());
        assertEquals(List.of("Entrega normal", "Seguro contra roubos"),
                frete.parcelas().stream().map(Frete.Parcela::descricao).toList());
    }

    @Test
    @DisplayName("Entrega normal + Seguro contra quedas + Seguro contra roubos")
    void freteNormalComAmbos() throws Exception {
        // Arrange
        SelecaoFrete selecao = new SelecaoFrete(false, true, true);
        // Act
        Frete frete = selecao.montar();
        // Assert
        assertEquals(new BigDecimal("20.00"), frete.valor());
        assertEquals(List.of("Entrega normal", "Seguro contra quedas", "Seguro contra roubos"),
                frete.parcelas().stream().map(Frete.Parcela::descricao).toList());
    }

    @Test
    @DisplayName("Entrega expressa")
    void freteExpressoSemSeguro() throws Exception {
        // Arrange
        SelecaoFrete selecao = new SelecaoFrete(true, false, false);
        // Act
        Frete frete = selecao.montar();
        // Assert
        assertEquals(new BigDecimal("20.00"), frete.valor());
        assertEquals(List.of("Entrega expressa"),
                frete.parcelas().stream().map(Frete.Parcela::descricao).toList());
    }

    @Test
    @DisplayName("Entrega expressa + Seguro contra quedas")
    void freteExpressoComQuedas() throws Exception {
        // Arrange
        SelecaoFrete selecao = new SelecaoFrete(true, true, false);
        // Act
        Frete frete = selecao.montar();
        // Assert
        assertEquals(new BigDecimal("23.00"), frete.valor());
        assertEquals(List.of("Entrega expressa", "Seguro contra quedas"),
                frete.parcelas().stream().map(Frete.Parcela::descricao).toList());
    }

    @Test
    @DisplayName("Entrega expressa + Seguro contra roubos")
    void freteExpressoComRoubos() throws Exception {
        // Arrange
        SelecaoFrete selecao = new SelecaoFrete(true, false, true);
        // Act
        Frete frete = selecao.montar();
        // Assert
        assertEquals(new BigDecimal("27.00"), frete.valor());
        assertEquals(List.of("Entrega expressa", "Seguro contra roubos"),
                frete.parcelas().stream().map(Frete.Parcela::descricao).toList());
    }

    @Test
    @DisplayName("Entrega expressa + Seguro contra quedas + Seguro contra roubos")
    void freteExpressoComAmbos() throws Exception {
        // Arrange
        SelecaoFrete selecao = new SelecaoFrete(true, true, true);
        // Act
        Frete frete = selecao.montar();
        // Assert
        assertEquals(new BigDecimal("30.00"), frete.valor());
        assertEquals(List.of("Entrega expressa", "Seguro contra quedas", "Seguro contra roubos"),
                frete.parcelas().stream().map(Frete.Parcela::descricao).toList());
    }

    @Test
    @DisplayName("Seguro preserva uma base fornecida pelo chamador")
    void delega() throws Exception {
        // Arrange
        Frete base = () -> List.of(new Frete.Parcela("Teste", new BigDecimal("0.37")));
        // Act
        Frete frete = new SeguroContraQuedas(new SeguroContraRoubos(base));
        // Assert
        assertEquals(new BigDecimal("10.37"), frete.valor());
    }
}
