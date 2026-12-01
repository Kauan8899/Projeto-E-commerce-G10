package Model;

import java.sql.*;

public final class Conexao {
    private Conexao() {}

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL indisponível.", e);
        }
        return DriverManager.getConnection(config("G10_DB_URL"), config("G10_DB_USER"), config("G10_DB_PASSWORD"));
    }

    private static String config(String chave) throws SQLException {
        String valor = System.getenv(chave);
        if (valor == null || valor.isBlank()) throw new SQLException("Configure " + chave);
        return valor;
    }
}
