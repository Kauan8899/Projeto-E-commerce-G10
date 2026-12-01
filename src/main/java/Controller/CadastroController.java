package Controller;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.IOException;
import Dao.ClienteDAO;
import Model.Cliente;
import java.sql.*;
import java.util.Locale;

@WebServlet("/cadastro")
public class CadastroController extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        String nome = req.getParameter("nome");
        String email = req.getParameter("email");
        String senha = req.getParameter("senha");
        if (nome == null || nome.isBlank() || nome.strip().length() > 100 || email == null
                || email.length() > 254 || !email.strip().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")
                || !senhaValida(senha, req.getParameter("confirmarSenha"))) {
            res.sendRedirect(req.getContextPath() + "/cadastro.jsp?erro=dados");
            return;
        }
        try {
            new ClienteDAO().cadastrar(new Cliente(nome.strip(), email.strip().toLowerCase(Locale.ROOT)), senha);
            res.sendRedirect(req.getContextPath() + "/login.jsp?cadastro=sucesso");
        } catch (SQLIntegrityConstraintViolationException e) {
            res.sendRedirect(req.getContextPath() + "/cadastro.jsp?erro=email");
        } catch (SQLException e) { throw new ServletException("Falha no cadastro.", e); }
    }

    static boolean senhaValida(String senha, String confirmacao) {
        return senha != null && senha.length() >= 8 && senha.length() <= 256 && senha.equals(confirmacao);
    }
}
