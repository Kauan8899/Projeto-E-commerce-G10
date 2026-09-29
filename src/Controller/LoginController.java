package Controller;
import Dao.ClienteDAO;

import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.sql.SQLException;
import javax.servlet.annotation.WebServlet;


@WebServlet("/login")
public class LoginController extends HttpServlet {



    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {

        String email = request.getParameter("email");
        String senha = request.getParameter("senha");

        ClienteDAO dao = new ClienteDAO();

        try {

            if (dao.login(email, senha)) {
                response.sendRedirect(request.getContextPath() + "/produtos");
            } else {
                response.getWriter().println("Email ou senha incorretos!");
            }

        } catch (SQLException e) {
            response.getWriter().println("Erro ao acessar o banco de dados.");
        }


    }
}
