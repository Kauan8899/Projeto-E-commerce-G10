package Dao;

import Model.Cliente;
import Model.Conexao;
import Model.Estoque;
import Model.ItemCarrinho;
import Model.Pedido;
import compra.Comprovante;
import compra.RegistroPedidos;
import compra.frete.Frete;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public final class PedidoDAO implements RegistroPedidos {
    @FunctionalInterface
    public interface FonteConexao { Connection abrir() throws SQLException; }

    private final FonteConexao conexoes;

    public PedidoDAO() { this(Conexao::getConnection); }
    public PedidoDAO(FonteConexao conexoes) { this.conexoes = conexoes; }

    @Override
    public void registrar(String email, UUID checkoutId, Comprovante recibo) throws SQLException {
        try (Connection c = conexoes.abrir()) {
            c.setAutoCommit(false);
            try {
                inserirPedido(c, email, checkoutId, recibo);
                gravarItens(c, recibo);
                try (PreparedStatement s = c.prepareStatement(
                        "INSERT INTO pagamento(pedido_numero,forma,valor) VALUES(?,'PIX simulado',?)")) {
                    s.setString(1, recibo.numero().toString());
                    s.setBigDecimal(2, recibo.total());
                    s.executeUpdate();
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private void inserirPedido(Connection c, String email, UUID chave, Comprovante recibo) throws SQLException {
        String sql = """
                INSERT INTO pedido(numero,checkout_id,cliente_id,emissao,subtotal,embalagem,taxa_embalagem,
                                   descricao_entrega,valor_entrega,total)
                SELECT ?,?,id,?,?,?,?,?,?,? FROM cliente WHERE email=?
                """;
        try (PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, recibo.numero().toString());
            s.setString(2, chave.toString());
            s.setTimestamp(3, Timestamp.from(recibo.emissao()));
            s.setBigDecimal(4, recibo.subtotal());
            s.setString(5, recibo.embalagem().descricao());
            s.setBigDecimal(6, recibo.embalagem().valor());
            s.setString(7, recibo.parcelasFrete().stream().map(Frete.Parcela::descricao).collect(Collectors.joining(" + ")));
            s.setBigDecimal(8, recibo.parcelasFrete().stream().map(Frete.Parcela::valor).reduce(BigDecimal.ZERO, BigDecimal::add));
            s.setBigDecimal(9, recibo.total());
            s.setString(10, email);
            if (s.executeUpdate() != 1) throw new IllegalStateException("Cliente indisponível para a compra.");
        }
    }

    private void gravarItens(Connection c, Comprovante recibo) throws SQLException {
        // Ordem de bloqueio estável mesmo quando os carrinhos têm ordens diferentes.
        List<ItemCarrinho> itens = recibo.itens().stream()
                .sorted(Comparator.comparingInt(i -> i.produto().id())).toList();
        String inserir = """
                INSERT INTO pedido_item(pedido_numero,linha,produto_id,nome_produto,quantidade,preco_unitario,estoque_apos)
                SELECT ?,?,id,?,?,?,estoque FROM produto WHERE id=?
                """;
        try (PreparedStatement baixa = c.prepareStatement(
                "UPDATE produto SET estoque=estoque-? WHERE id=? AND estoque>=? AND preco=?");
             PreparedStatement linha = c.prepareStatement(inserir)) {
            int sequencia = 0;
            for (ItemCarrinho item : itens) {
                baixa.setInt(1, item.quantidade());
                baixa.setInt(2, item.produto().id());
                baixa.setInt(3, item.quantidade());
                baixa.setBigDecimal(4, item.produto().preco());
                if (baixa.executeUpdate() != 1)
                    throw new IllegalStateException("Preço ou estoque alterado. Atualize o carrinho.");
                linha.setString(1, recibo.numero().toString());
                linha.setInt(2, ++sequencia);
                linha.setString(3, item.produto().nome());
                linha.setInt(4, item.quantidade());
                linha.setBigDecimal(5, item.produto().preco());
                linha.setInt(6, item.produto().id());
                linha.executeUpdate();
            }
        }
    }

    public List<Pedido> listarDoCliente(String email) throws SQLException {
        String sql = """
                SELECT p.*, c.nome, c.email, pg.forma, pg.valor, i.produto_id, i.nome_produto,
                       i.preco_unitario, i.quantidade, i.estoque_apos
                FROM pedido p JOIN cliente c ON c.id=p.cliente_id
                JOIN pagamento pg ON pg.pedido_numero=p.numero
                JOIN pedido_item i ON i.pedido_numero=p.numero
                WHERE c.email=? ORDER BY p.emissao DESC,p.numero,i.linha
                """;
        try (Connection c = conexoes.abrir(); PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, email);
            try (ResultSet r = s.executeQuery()) {
                List<Pedido> pedidos = new ArrayList<>();
                boolean temLinha = r.next();
                while (temLinha) {
                    UUID numero = UUID.fromString(r.getString("numero"));
                    UUID chave = UUID.fromString(r.getString("checkout_id"));
                    Cliente cliente = new Cliente(r.getString("nome"), r.getString("email"));
                    var emissao = r.getTimestamp("emissao").toInstant();
                    var subtotal = r.getBigDecimal("subtotal");
                    String embalagem = r.getString("embalagem");
                    var taxa = r.getBigDecimal("taxa_embalagem");
                    String entrega = r.getString("descricao_entrega");
                    var frete = r.getBigDecimal("valor_entrega");
                    var total = r.getBigDecimal("total");
                    var pagamento = new Pedido.Pagamento(r.getString("forma"), r.getBigDecimal("valor"));
                    List<Pedido.Item> itens = new ArrayList<>();
                    do {
                        itens.add(new Pedido.Item(r.getObject("produto_id", Integer.class), r.getString("nome_produto"),
                                r.getBigDecimal("preco_unitario"), new Estoque(r.getInt("quantidade"), r.getInt("estoque_apos"))));
                        temLinha = r.next();
                    } while (temLinha && numero.toString().equals(r.getString("numero")));
                    pedidos.add(new Pedido(numero, chave, cliente, emissao, subtotal, embalagem, taxa,
                            entrega, frete, total, pagamento, itens));
                }
                return pedidos;
            }
        }
    }
}
