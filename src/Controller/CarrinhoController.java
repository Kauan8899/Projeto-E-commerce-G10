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

@WebServlet("/carrinho")
public class CarrinhoController extends HttpServlet {

    // ABRIR O CARRINHO
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher("/carrinho.jsp")
                .forward(request, response);
    }


    // ADICIONAR / ALTERAR / REMOVER
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {

            HttpSession session = request.getSession();

            List<ItemCarrinho> carrinho =
                    (List<ItemCarrinho>) session.getAttribute("carrinho");

            if (carrinho == null) {
                carrinho = new ArrayList<>();
            }

            String acao = request.getParameter("acao");

            // ==========================================
            // ADICIONAR PRODUTO
            // ==========================================

            if (acao == null || acao.equals("adicionar")) {

                int produtoId =
                        Integer.parseInt(request.getParameter("produtoId"));

                ProdutoDAO dao = new ProdutoDAO();

                Produto produto = dao.buscarPorId(produtoId);

                if (produto != null && produto.getEstoque() > 0) {

                    boolean produtoJaExiste = false;

                    for (ItemCarrinho item : carrinho) {

                        if (item.getProduto().getId() == produtoId) {

                            produtoJaExiste = true;

                            // Só aumenta se ainda houver estoque
                            if (item.getQuantidade() < produto.getEstoque()) {

                                item.setQuantidade(
                                        item.getQuantidade() + 1
                                );

                            } else {

                                session.setAttribute(
                                        "erroCarrinho",
                                        "Quantidade máxima disponível em estoque."
                                );
                            }

                            break;
                        }
                    }

                    // Se ainda não estava no carrinho
                    if (!produtoJaExiste) {

                        carrinho.add(
                                new ItemCarrinho(produto, 1)
                        );
                    }

                } else {

                    session.setAttribute(
                            "erroCarrinho",
                            "Produto sem estoque."
                    );
                }
            }


            // ==========================================
            // ATUALIZAR QUANTIDADE
            // ==========================================

            else if (acao.equals("atualizar")) {

                int produtoId =
                        Integer.parseInt(request.getParameter("produtoId"));

                int quantidade =
                        Integer.parseInt(request.getParameter("quantidade"));

                ProdutoDAO dao = new ProdutoDAO();

                Produto produtoBanco =
                        dao.buscarPorId(produtoId);

                if (produtoBanco != null) {

                    for (ItemCarrinho item : carrinho) {

                        if (item.getProduto().getId() == produtoId) {

                            if (quantidade <= 0) {

                                carrinho.remove(item);

                            } else if (quantidade <= produtoBanco.getEstoque()) {

                                item.setQuantidade(quantidade);

                                // Atualiza também os dados do produto
                                item.setProduto(produtoBanco);

                            } else {

                                session.setAttribute(
                                        "erroCarrinho",
                                        "Só existem "
                                                + produtoBanco.getEstoque()
                                                + " unidade(s) disponíveis."
                                );
                            }

                            break;
                        }
                    }
                }
            }


            // ==========================================
            // REMOVER PRODUTO
            // ==========================================

            else if (acao.equals("remover")) {

                int produtoId =
                        Integer.parseInt(request.getParameter("produtoId"));

                carrinho.removeIf(
                        item -> item.getProduto().getId() == produtoId
                );
            }


            // Salva o carrinho na sessão
            session.setAttribute("carrinho", carrinho);

            response.sendRedirect(
                    request.getContextPath() + "/carrinho"
            );

        } catch (Exception e) {

            e.printStackTrace();

            response.sendRedirect(
                    request.getContextPath() + "/produtos"
            );
        }
    }
}