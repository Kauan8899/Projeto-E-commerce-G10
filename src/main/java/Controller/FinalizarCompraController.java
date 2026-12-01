package Controller;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.IOException;
import Dao.PedidoDAO;
import java.util.UUID;
import compra.*;
import java.sql.SQLException;

@WebServlet("/finalizarCompra")
public class FinalizarCompraController extends HttpServlet {
    private final CompraService compras = new CompraService(new PedidoDAO());

    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession sessao = req.getSession();
        synchronized (sessao) {
            String chave = req.getParameter("checkoutId");
            if (chave == null || !chave.equals(sessao.getAttribute("checkoutId"))) {
                res.sendRedirect(req.getContextPath() + "/carrinho");
                return;
            }
            ModalidadeCheckout modalidade = "presente".equals(req.getParameter("modalidade"))
                    ? new ModalidadeCheckout.Presente() : new ModalidadeCheckout.Padrao();
            Comprovante recibo;
            try {
                recibo = compras.confirmar((String) sessao.getAttribute("email"), UUID.fromString(chave),
                        CarrinhoController.itens(sessao), modalidade, CarrinhoController.entrega(sessao));
            } catch (IllegalStateException e) {
                sessao.setAttribute("erroCarrinho", e.getMessage());
                res.sendRedirect(req.getContextPath() + "/carrinho");
                return;
            } catch (SQLException e) { throw new ServletException("Falha na compra.", e); }
            sessao.setAttribute("recibo", recibo);
            sessao.removeAttribute("checkoutId");
            sessao.removeAttribute("carrinho");
            sessao.removeAttribute("entrega");
        }
        res.sendRedirect(req.getContextPath() + "/compraSucesso.jsp");
    }
}
