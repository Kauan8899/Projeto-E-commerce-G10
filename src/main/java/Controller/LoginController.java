package Controller;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.IOException;
import Dao.ClienteDAO;
import java.sql.SQLException;
import java.util.Locale;

@WebServlet("/login")
public class LoginController extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        String email = req.getParameter("email");
        String senha = req.getParameter("senha");
        try {
            if (email != null && senha != null && senha.length() <= 256 &&
                    new ClienteDAO().login(email.strip().toLowerCase(Locale.ROOT), senha)) {
                req.getSession().invalidate();
                req.getSession(true).setAttribute("email", email.strip().toLowerCase(Locale.ROOT));
                res.sendRedirect(req.getContextPath() + "/produtos");
                return;
            }
            res.sendRedirect(req.getContextPath() + "/login.jsp?erro=1");
        } catch (SQLException e) { throw new ServletException("Falha no login.", e); }
    }
}
