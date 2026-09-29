import Model.Cliente;
import Dao.ClienteDAO;
import Model.Conexao;
import java.sql.SQLException;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) throws SQLException{
        Conexao.getConnection();
        Cliente cliente = new Cliente();
        ClienteDAO dao = new ClienteDAO();

        boolean resultado=(dao.login("Kauanlindao@gmail.com","123456"));
        if(resultado==true){
            System.out.println("Login Sucesso");
        }else{
            System.out.println("Login ou Senha invalidos");
        }
        
    }
}