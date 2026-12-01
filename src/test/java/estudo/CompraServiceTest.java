package estudo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import Model.*;
import compra.*;
import compra.frete.SelecaoFrete;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.mockito.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.*;
import static org.mockito.Mockito.*;

class CompraServiceTest {
    @Mock private RegistroPedidos pedidos;
    @InjectMocks private CompraService servico;
    private AutoCloseable mocks;
    private final String email = "ana@example.invalid";
    private final UUID chave = UUID.randomUUID();
    private final List<ItemCarrinho> itens = List.of(new ItemCarrinho(
            new Produto(1, "Mouse", "USB", new BigDecimal("12.50"), 1, null), 1));

    @BeforeEach
    void iniciar() { mocks = MockitoAnnotations.openMocks(this); }

    @AfterEach
    void encerrar() throws Exception { mocks.close(); }

    @Test
    @DisplayName("Serviço registra exatamente o recibo devolvido ao cliente")
    void confirmar() throws Exception {
        // Arrange
        var entrega = new SelecaoFrete(true, true, true);
        // Act
        var recibo = servico.confirmar(email, chave, itens, new ModalidadeCheckout.Presente(), entrega);
        // Assert
        verify(pedidos).registrar(email, chave, recibo);
        assertEquals(new BigDecimal("47.50"), recibo.total());
    }

    @Test
    @DisplayName("Pedido vazio falha antes de chamar a persistência")
    void vazio() throws Exception {
        // Arrange
        List<ItemCarrinho> vazio = List.of();
        // Act
        var erro = assertThrows(IllegalArgumentException.class, () -> servico.confirmar(
                email, chave, vazio, new ModalidadeCheckout.Padrao(), SelecaoFrete.INICIAL));
        // Assert
        assertEquals("Carrinho vazio.", erro.getMessage());
        verifyNoInteractions(pedidos);
    }

    @Test
    @DisplayName("O serviço propaga falha de gravação sem confirmar a compra")
    void falha() throws Exception {
        // Arrange
        SQLException falha = new SQLException("Falha de gravação");
        doThrow(falha).when(pedidos).registrar(eq(email), eq(chave), any());
        // Act
        var erro = assertThrows(SQLException.class, () -> servico.confirmar(
                email, chave, itens, new ModalidadeCheckout.Padrao(), SelecaoFrete.INICIAL));
        // Assert
        assertSame(falha, erro);
        verify(pedidos).registrar(eq(email), eq(chave), any());
    }
}
