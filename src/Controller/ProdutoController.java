package Controller;

import Dao.ProdutoDAO;
import Model.Produto;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/produtos")
public class ProdutoController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try{
        ProdutoDAO dao = new ProdutoDAO();
        List<Produto> produtos=dao.listarProdutos();
        request.setAttribute("produtos",produtos);
        request.getRequestDispatcher("/produtos.jsp").forward(request, response);
        } catch(Exception e){
            e.printStackTrace();
        }
    }

}