package Dao;

import Model.Cliente;
import Model.Conexao;
import seguranca.Senhas;
import java.sql.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class ClienteDAO {
    public void cadastrar(Cliente cliente, String senha) throws SQLException {
        try (Connection c = Conexao.getConnection();
             PreparedStatement s = c.prepareStatement("INSERT INTO cliente(nome,email,senha_hash) VALUES(?,?,?)")) {
            s.setString(1, cliente.nome());
            s.setString(2, cliente.email());
            s.setString(3, Senhas.criar(senha));
            s.executeUpdate();
        }
    }

    public boolean login(String email, String senha) throws SQLException {
        try (Connection c = Conexao.getConnection();
             PreparedStatement s = c.prepareStatement("SELECT senha_hash,senha FROM cliente WHERE email=?")) {
            s.setString(1, email);
            try (ResultSet r = s.executeQuery()) {
                if (!r.next()) return false;
                String hash = r.getString(1);
                if (hash != null) return Senhas.conferir(senha, hash);
                String antiga = r.getString(2);
                if (antiga == null || !MessageDigest.isEqual(antiga.getBytes(StandardCharsets.UTF_8),
                        senha.getBytes(StandardCharsets.UTF_8))) return false;
                try (PreparedStatement u = c.prepareStatement(
                        "UPDATE cliente SET senha_hash=?,senha=NULL WHERE email=? AND senha_hash IS NULL AND BINARY senha=?")) {
                    u.setString(1, Senhas.criar(senha));
                    u.setString(2, email);
                    u.setString(3, antiga);
                    return u.executeUpdate() == 1;
                }
            }
        }
    }

    public boolean alterarSenha(String email, String atual, String nova) throws SQLException {
        try (Connection c = Conexao.getConnection();
             PreparedStatement s = c.prepareStatement("SELECT senha_hash FROM cliente WHERE email=?")) {
            s.setString(1, email);
            try (ResultSet r = s.executeQuery()) {
                if (!r.next()) return false;
                String hash = r.getString(1);
                if (!Senhas.conferir(atual, hash)) return false;
                try (PreparedStatement u = c.prepareStatement("UPDATE cliente SET senha_hash=? WHERE email=? AND BINARY senha_hash=?")) {
                    u.setString(1, Senhas.criar(nova));
                    u.setString(2, email);
                    u.setString(3, hash);
                    return u.executeUpdate() == 1;
                }
            }
        }
    }
}
