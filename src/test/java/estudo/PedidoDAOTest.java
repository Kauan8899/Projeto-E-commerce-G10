package estudo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import Model.*;
import Dao.PedidoDAO;
import compra.*;
import compra.frete.FreteNormal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.h2.tools.RunScript;
import java.math.BigDecimal;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import static org.mockito.Mockito.*;

class PedidoDAOTest {
    private final String email = "ana@example.invalid";
    private Connection base;
    private PedidoDAO dao;

    @BeforeEach
    void prepararBancoIsolado() throws Exception {
        String url = "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL";
        base = DriverManager.getConnection(url);
        dao = new PedidoDAO(() -> DriverManager.getConnection(url));
        sql("CREATE TABLE cliente(id INT PRIMARY KEY, nome VARCHAR(100), email VARCHAR(254) UNIQUE)");
        sql("CREATE TABLE produto(id INT PRIMARY KEY, estoque INT, preco DECIMAL(10,2))");
        try (var script = Files.newBufferedReader(Path.of("sql/03-pedidos.sql"))) {
            RunScript.execute(base, script);
        }
        sql("INSERT INTO cliente VALUES(1,'Ana','ana@example.invalid'),(2,'Bia','outra@example.invalid')");
        sql("INSERT INTO produto VALUES(1,3,10.00),(2,3,10.00)");
    }

    @AfterEach
    void fecharBanco() throws SQLException { base.close(); }

    private void sql(String comando) throws SQLException {
        try (Statement s = base.createStatement()) { s.execute(comando); }
    }

    private int inteiro(String consulta) throws SQLException {
        try (Statement s = base.createStatement(); ResultSet r = s.executeQuery(consulta)) {
            r.next();
            return r.getInt(1);
        }
    }

    private Comprovante recibo(int... ids) {
        var itens = Arrays.stream(ids).mapToObj(id -> new ItemCarrinho(
                new Produto(id, "Produto " + id, "USB", new BigDecimal("10.00"), 3, null), 1)).toList();
        return new ModalidadeCheckout.Padrao().preparar(itens, new FreteNormal());
    }

    @Test
    @DisplayName("Cliente tem vários pedidos, com itens, pagamento e movimento de estoque")
    void historico() throws Exception {
        // Arrange
        var dois = recibo(1, 2);
        var outro = recibo(1);
        // Act
        dao.registrar(email, UUID.randomUUID(), dois);
        dao.registrar(email, UUID.randomUUID(), outro);
        var pedidos = dao.listarDoCliente(email);
        // Assert
        assertEquals(2, pedidos.size());
        var pedido = pedidos.stream().filter(p -> p.numero().equals(dois.numero())).findFirst().orElseThrow();
        assertEquals(email, pedido.cliente().email());
        assertEquals(2, pedido.itens().size());
        assertEquals(3, pedido.itens().get(0).estoque().saldoAntes());
        assertEquals(2, pedido.itens().get(0).estoque().saldoApos());
        assertEquals(dois.total(), pedido.pagamento().valor());
        assertTrue(dao.listarDoCliente("outra@example.invalid").isEmpty());
    }

    @Test
    @DisplayName("Conflito na segunda linha reverte pedido e primeira baixa")
    void rollback() throws Exception {
        // Arrange
        var compra = recibo(1, 2);
        sql("UPDATE produto SET estoque=0 WHERE id=2");
        // Act
        assertThrows(IllegalStateException.class, () -> dao.registrar(email, UUID.randomUUID(), compra));
        // Assert
        assertEquals(3, inteiro("SELECT estoque FROM produto WHERE id=1"));
        assertEquals(0, inteiro("SELECT COUNT(*) FROM pedido"));
        assertEquals(0, inteiro("SELECT COUNT(*) FROM pedido_item"));
        assertEquals(0, inteiro("SELECT COUNT(*) FROM pagamento"));
    }

    @Test
    @DisplayName("Chave repetida impede um segundo débito")
    void repeticao() throws Exception {
        // Arrange
        UUID chave = UUID.randomUUID();
        dao.registrar(email, chave, recibo(1));
        // Act
        assertThrows(SQLException.class, () -> dao.registrar(email, chave, recibo(1)));
        // Assert
        assertEquals(2, inteiro("SELECT estoque FROM produto WHERE id=1"));
        assertEquals(1, inteiro("SELECT COUNT(*) FROM pagamento"));
    }

    @Test
    @DisplayName("Banco impede dois pagamentos por pedido")
    void pagamentoUnico() throws Exception {
        // Arrange
        var compra = recibo(1);
        dao.registrar(email, UUID.randomUUID(), compra);
        // Act
        assertThrows(SQLException.class, () -> sql("INSERT INTO pagamento SELECT * FROM pagamento"));
        // Assert
        assertEquals(1, inteiro("SELECT COUNT(*) FROM pagamento"));
    }

    @Test
    @DisplayName("Histórico conserva nome e valor após remoção do catálogo")
    void produtoExcluido() throws Exception {
        // Arrange
        dao.registrar(email, UUID.randomUUID(), recibo(1));
        // Act
        sql("DELETE FROM produto WHERE id=1");
        var item = dao.listarDoCliente(email).get(0).itens().get(0);
        // Assert
        assertNull(item.produtoId());
        assertEquals("Produto 1", item.nome());
        assertEquals(new BigDecimal("10.00"), item.precoUnitario());
    }

    @Test
    @DisplayName("Falha ao abrir JDBC é repassada ao chamador")
    void indisponivel() throws Exception {
        // Arrange
        var fonte = mock(PedidoDAO.FonteConexao.class);
        var falha = new SQLException("Indisponível");
        when(fonte.abrir()).thenThrow(falha);
        var indisponivel = new PedidoDAO(fonte);
        // Act
        var erro = assertThrows(SQLException.class, () -> indisponivel.listarDoCliente(email));
        // Assert
        assertSame(falha, erro);
        verify(fonte).abrir();
    }
}
