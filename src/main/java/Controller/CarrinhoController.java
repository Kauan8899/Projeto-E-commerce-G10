package Controller;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.IOException;
import Dao.ProdutoDAO;
import Model.*;
import compra.ComandoCarrinho;
import compra.ModalidadeCheckout;
import compra.frete.SelecaoFrete;
import java.util.List;
import java.util.Objects;
import java.sql.SQLException;

@WebServlet({"/carrinho","/carrinho.jsp"})
public class CarrinhoController extends HttpServlet {
    @SuppressWarnings("unchecked")
    static List<ItemCarrinho> itens(HttpSession sessao) {
        List<ItemCarrinho> itens = (List<ItemCarrinho>) sessao.getAttribute("carrinho");
        return itens == null ? List.of() : itens;
    }

    static SelecaoFrete entrega(HttpSession sessao) {
        SelecaoFrete selecao = (SelecaoFrete) sessao.getAttribute("entrega");
        return selecao == null ? SelecaoFrete.INICIAL : selecao;
    }

    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession sessao = req.getSession();
        synchronized (sessao) {
            List<ItemCarrinho> itens = itens(sessao);
            SelecaoFrete selecao = entrega(sessao);
            req.setAttribute("itens", itens);
            req.setAttribute("entrega", selecao);
            if (!itens.isEmpty()) req.setAttribute("resumo", new ModalidadeCheckout.Padrao().preparar(itens, selecao.montar()));
        }
        req.getRequestDispatcher("/WEB-INF/views/carrinho.jsp").forward(req, res);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession sessao = req.getSession();
        synchronized (sessao) {
            try {
                if ("entrega".equals(req.getParameter("acao"))) {
                    if (itens(sessao).isEmpty()) throw new IllegalArgumentException("Carrinho vazio.");
                    String tipo = Objects.toString(req.getParameter("tipoFrete"), "");
                    if (!tipo.equals("normal") && !tipo.equals("expresso"))
                        throw new IllegalArgumentException("Selecione uma entrega válida.");
                    sessao.setAttribute("entrega", new SelecaoFrete(tipo.equals("expresso"),
                            "sim".equals(req.getParameter("quedas")), "sim".equals(req.getParameter("roubos"))));
                } else {
                    int id = Integer.parseInt(req.getParameter("produtoId"));
                    List<ItemCarrinho> novos = comando(req, id).executar(itens(sessao));
                    sessao.setAttribute("carrinho", novos);
                    if (novos.isEmpty()) sessao.removeAttribute("entrega");
                }
                sessao.removeAttribute("checkoutId");
            } catch (NumberFormatException e) {
                sessao.setAttribute("erroCarrinho", "Informe um número inteiro válido.");
            } catch (IllegalArgumentException e) {
                sessao.setAttribute("erroCarrinho", e.getMessage());
            } catch (SQLException e) { throw new ServletException("Falha ao consultar estoque.", e); }
        }
        res.sendRedirect(req.getContextPath() + "/carrinho");
    }

    private ComandoCarrinho comando(HttpServletRequest req, int id) throws SQLException {
        String acao = Objects.toString(req.getParameter("acao"), "adicionar");
        if (acao.equals("remover")) return new ComandoCarrinho.Remover(id);
        Produto p = new ProdutoDAO().buscarPorId(id);
        if (p == null) throw new IllegalArgumentException("Produto indisponível.");
        return switch (acao) {
            case "adicionar" -> new ComandoCarrinho.Adicionar(p);
            case "atualizar" -> new ComandoCarrinho.Atualizar(p, Integer.parseInt(req.getParameter("quantidade")));
            default -> throw new IllegalArgumentException("Ação desconhecida.");
        };
    }
}
