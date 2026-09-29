package Model;

import java.sql.Connection;
import java.sql.DriverManager;

public class Conexao {
    private static final String URL = "jdbc:mysql://127.0.0.1:3307/ecommerce";

    public static final String USER = "root";
    private static final String PASSWORD = "";
    public static Connection getConnection(){
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL,USER,PASSWORD);
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        return null;
    }
}