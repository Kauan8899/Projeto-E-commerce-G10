package Controller;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.IOException;
import Dao.ClienteDAO;
import java.sql.SQLException;

@WebServlet("/redefinirSenha")
public class RedefinirSenhaController extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        String email = (String) req.getSession().getAttribute("email");
        String nova = req.getParameter("senha");
        String atual = req.getParameter("atual");
        try {
            if (atual == null || atual.length() > 256 || !CadastroController.senhaValida(nova, req.getParameter("confirmarSenha"))
                    || !new ClienteDAO().alterarSenha(email, atual, nova)) {
                res.sendRedirect(req.getContextPath() + "/redefinirSenha.jsp?erro=dados");
                return;
            }
            req.getSession().invalidate();
            res.sendRedirect(req.getContextPath() + "/login.jsp?senhaAlterada=sucesso");
        } catch (SQLException e) { throw new ServletException("Falha na alteração.", e); }
    }
}
