package Dao;

import Model.*;
import java.sql.*;
import java.util.*;

public class ProdutoDAO {
    private Produto ler(ResultSet r) throws SQLException {
        return new Produto(r.getInt("id"), r.getString("nome"), r.getString("descricao"),
                r.getBigDecimal("preco"), r.getInt("estoque"), r.getString("imagem"));
    }

    public List<Produto> buscarProdutos(String busca) throws SQLException {
        try (Connection c = Conexao.getConnection();
             PreparedStatement s = c.prepareStatement("SELECT * FROM produto WHERE nome LIKE ? ORDER BY id")) {
            s.setString(1, "%" + Objects.toString(busca, "") + "%");
            try (ResultSet r = s.executeQuery()) {
                List<Produto> produtos = new ArrayList<>();
                while (r.next()) produtos.add(ler(r));
                return produtos;
            }
        }
    }

    public Produto buscarPorId(int id) throws SQLException {
        try (Connection c = Conexao.getConnection();
             PreparedStatement s = c.prepareStatement("SELECT * FROM produto WHERE id=?")) {
            s.setInt(1, id);
            try (ResultSet r = s.executeQuery()) { return r.next() ? ler(r) : null; }
        }
    }

    private void preencher(PreparedStatement s, Produto p) throws SQLException {
        s.setString(1, p.nome());
        s.setString(2, p.descricao());
        s.setBigDecimal(3, p.preco());
        s.setInt(4, p.estoque());
        s.setString(5, p.imagem());
    }

    public int inserir(Produto p) throws SQLException {
        try (Connection c = Conexao.getConnection(); PreparedStatement s = c.prepareStatement(
                "INSERT INTO produto(nome,descricao,preco,estoque,imagem) VALUES(?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            preencher(s, p);
            s.executeUpdate();
            try (ResultSet r = s.getGeneratedKeys()) {
                if (!r.next()) throw new SQLException("ID indisponível.");
                return r.getInt(1);
            }
        }
    }

    public boolean atualizar(int id, Produto p) throws SQLException {
        try (Connection c = Conexao.getConnection(); PreparedStatement s = c.prepareStatement(
                "UPDATE produto SET nome=?,descricao=?,preco=?,estoque=?,imagem=? WHERE id=?")) {
            preencher(s, p);
            s.setInt(6, id);
            return s.executeUpdate() == 1;
        }
    }

    public boolean excluir(int id) throws SQLException {
        try (Connection c = Conexao.getConnection(); PreparedStatement s = c.prepareStatement("DELETE FROM produto WHERE id=?")) {
            s.setInt(1, id);
            return s.executeUpdate() == 1;
        }
    }

}
