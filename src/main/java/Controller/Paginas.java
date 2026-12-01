package Controller;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.IOException;

@WebServlet({"/login.jsp","/cadastro.jsp","/compraSucesso.jsp","/comprovante.jsp","/redefinirSenha.jsp"})
public class Paginas extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String pagina = req.getServletPath();
        if ((pagina.equals("/comprovante.jsp") || pagina.equals("/compraSucesso.jsp"))
                && req.getSession().getAttribute("recibo") == null) {
            res.sendRedirect(req.getContextPath() + "/produtos");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views" + pagina).forward(req, res);
    }
}
