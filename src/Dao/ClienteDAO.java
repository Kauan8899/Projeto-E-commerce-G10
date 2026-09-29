package Dao;
import Model.Cliente;
import Model.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ClienteDAO {
    public ClienteDAO() {

    }
    public void Cadastrar(Cliente cliente) throws SQLException {
        Connection conn = Conexao.getConnection();
        String sql="INSERT INTO cliente (nome,email,senha) VALUES (?,?,?)";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, cliente.getNome());
        stmt.setString(2, cliente.getEmail());
        stmt.setString(3, cliente.getSenha());
        stmt.executeUpdate();
        stmt.close();
        conn.close();

    }
    public boolean login(String email,String senha) throws SQLException {
        Connection conn = Conexao.getConnection();
        String sql="SELECT * FROM cliente WHERE email=? and senha=?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, email);
        stmt.setString(2, senha);
        System.out.println(email+" "+senha);
        ResultSet rs = stmt.executeQuery();
        boolean resultado = rs.next();

        if(rs.next()){
            resultado = true;
        }
        rs.close();
        stmt.close();
        conn.close();

        return resultado;
    }
    public boolean emailExiste(String email) throws SQLException{
        Connection conn = Conexao.getConnection();
        String sql= "SELECT * FROM cliente WHERE email=?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, email);
        ResultSet rs = stmt.executeQuery();
        boolean resultado = false;

        if (rs.next()) {
            resultado = true;
        }
        rs.close();
        stmt.close();
        conn.close();
        return resultado;
    }
    public void alterarSenha(String email,String senha) throws SQLException{
        if(emailExiste(email)==true){
            Connection conn = Conexao.getConnection();
            String sql= "UPDATE cliente SET senha=? WHERE email=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, senha);
            stmt.setString(2, email);
            System.out.println(email+" "+senha);
            System.out.println("Alterando Senha");
            stmt.executeUpdate();
            stmt.close();
            conn.close();
        }
    }
}
