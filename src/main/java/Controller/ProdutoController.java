package Controller;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.IOException;
import Dao.ProdutoDAO;
import java.sql.SQLException;

@WebServlet({"/produtos","/produtos.jsp"})
public class ProdutoController extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            req.setAttribute("produtos", new ProdutoDAO().buscarProdutos(req.getParameter("busca")));
            req.getRequestDispatcher("/WEB-INF/views/produtos.jsp").forward(req, res);
        } catch (SQLException e) { throw new ServletException("Falha na consulta.", e); }
    }
}
