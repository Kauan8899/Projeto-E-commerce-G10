package Controller;

import Dao.PedidoDAO;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/pedidos")
public final class PedidosController extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        String email = (String) req.getSession().getAttribute("email");
        try {
            req.setAttribute("pedidos", new PedidoDAO().listarDoCliente(email));
            req.getRequestDispatcher("/WEB-INF/views/pedidos.jsp").forward(req, res);
        } catch (SQLException e) {
            throw new ServletException("Falha ao consultar pedidos.", e);
        }
    }
}
