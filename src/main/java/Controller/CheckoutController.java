package Controller;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.IOException;
import java.util.*;
import Model.ItemCarrinho;
import compra.*;

@WebServlet({"/checkout","/checkout.jsp"})
public class CheckoutController extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        HttpSession sessao = req.getSession();
        synchronized (sessao) {
            List<ItemCarrinho> itens = CarrinhoController.itens(sessao);
            if (itens.isEmpty()) {
                res.sendRedirect(req.getContextPath() + "/carrinho");
                return;
            }
            if (sessao.getAttribute("checkoutId") == null) sessao.setAttribute("checkoutId", UUID.randomUUID().toString());
            req.setAttribute("checkoutId", sessao.getAttribute("checkoutId"));
            req.setAttribute("itens", itens);
            var frete = CarrinhoController.entrega(sessao).montar();
            req.setAttribute("resumo", new ModalidadeCheckout.Padrao().preparar(itens, frete));
            req.setAttribute("presente", new ModalidadeCheckout.Presente().preparar(itens, frete));
        }
        req.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(req, res);
    }
}
