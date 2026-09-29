package Controller;

import Dao.ProdutoDAO;
import Model.ItemCarrinho;
import Model.Produto;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/finalizarCompra")
public class FinalizarCompraController extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {

            HttpSession session = request.getSession();

            List<ItemCarrinho> carrinho =
                    (List<ItemCarrinho>) session.getAttribute("carrinho");

            if (carrinho == null || carrinho.isEmpty()) {

                response.sendRedirect(
                        request.getContextPath() + "/produtos"
                );

                return;
            }

            ProdutoDAO dao = new ProdutoDAO();


            // PRIMEIRO: CONFERE TODO O ESTOQUE

            for (ItemCarrinho item : carrinho) {

                Produto produtoAtual =
                        dao.buscarPorId(
                                item.getProduto().getId()
                        );

                if (produtoAtual == null ||
                        produtoAtual.getEstoque() < item.getQuantidade()) {

                    session.setAttribute(
                            "erroCarrinho",
                            "Estoque insuficiente para o produto: "
                                    + item.getProduto().getNome()
                    );

                    response.sendRedirect(
                            request.getContextPath() + "/carrinho"
                    );

                    return;
                }
            }


            /*
             * Guarda uma cópia do carrinho.
             * Vamos usar isso depois para gerar
             * o comprovante em PDF.
             */

            List<ItemCarrinho> ultimaCompra =
                    new ArrayList<>(carrinho);

            double totalCompra = 0;

            for (ItemCarrinho item : carrinho) {

                totalCompra += item.getSubtotal();

                dao.diminuirEstoque(
                        item.getProduto().getId(),
                        item.getQuantidade()
                );
            }


            // Guarda os dados da compra para o comprovante
            session.setAttribute(
                    "ultimaCompra",
                    ultimaCompra
            );

            session.setAttribute(
                    "totalUltimaCompra",
                    totalCompra
            );


            // Limpa o carrinho depois da compra
            session.removeAttribute("carrinho");


            // Vai para a tela de sucesso
            response.sendRedirect(
                    request.getContextPath()
                            + "/compraSucesso.jsp"
            );

        } catch (Exception e) {

            e.printStackTrace();

            response.sendRedirect(
                    request.getContextPath() + "/carrinho"
            );
        }
    }
}