package Dao;

import Model.Conexao;
import Model.Produto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {

    // LISTAR TODOS OS PRODUTOS
    public List<Produto> listarProdutos() throws SQLException {

        List<Produto> produtos = new ArrayList<>();

        String sql = "SELECT * FROM produto";

        Connection conn = Conexao.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery();

        while (rs.next()) {

            Produto produto = new Produto();

            produto.setId(rs.getInt("id"));
            produto.setNome(rs.getString("nome"));
            produto.setDescricao(rs.getString("descricao"));
            produto.setPreco(rs.getDouble("preco"));
            produto.setEstoque(rs.getInt("estoque"));
            produto.setImagem(rs.getString("imagem"));

            produtos.add(produto);
        }

        rs.close();
        stmt.close();
        conn.close();

        return produtos;
    }


    // PESQUISAR PRODUTO PELO NOME
    public List<Produto> buscarProdutos(String busca) throws SQLException {

        List<Produto> produtos = new ArrayList<>();

        String sql = "SELECT * FROM produto WHERE nome LIKE ?";

        Connection conn = Conexao.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);

        stmt.setString(1, "%" + busca + "%");

        ResultSet rs = stmt.executeQuery();

        while (rs.next()) {

            Produto produto = new Produto();

            produto.setId(rs.getInt("id"));
            produto.setNome(rs.getString("nome"));
            produto.setDescricao(rs.getString("descricao"));
            produto.setPreco(rs.getDouble("preco"));
            produto.setEstoque(rs.getInt("estoque"));
            produto.setImagem(rs.getString("imagem"));

            produtos.add(produto);
        }

        rs.close();
        stmt.close();
        conn.close();

        return produtos;
    }


    // BUSCAR UM PRODUTO ESPECÍFICO PELO ID
    public Produto buscarPorId(int id) throws SQLException {

        String sql = "SELECT * FROM produto WHERE id = ?";

        Connection conn = Conexao.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);

        stmt.setInt(1, id);

        ResultSet rs = stmt.executeQuery();

        Produto produto = null;

        if (rs.next()) {

            produto = new Produto();

            produto.setId(rs.getInt("id"));
            produto.setNome(rs.getString("nome"));
            produto.setDescricao(rs.getString("descricao"));
            produto.setPreco(rs.getDouble("preco"));
            produto.setEstoque(rs.getInt("estoque"));
            produto.setImagem(rs.getString("imagem"));
        }

        rs.close();
        stmt.close();
        conn.close();

        return produto;
    }


    // DIMINUI O ESTOQUE DEPOIS DA COMPRA
    public void diminuirEstoque(int produtoId, int quantidade)
            throws SQLException {

        String sql =
                "UPDATE produto " +
                        "SET estoque = estoque - ? " +
                        "WHERE id = ? AND estoque >= ?";

        Connection conn = Conexao.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);

        stmt.setInt(1, quantidade);
        stmt.setInt(2, produtoId);
        stmt.setInt(3, quantidade);

        stmt.executeUpdate();

        stmt.close();
        conn.close();
    }
}