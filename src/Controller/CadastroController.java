package Controller;

import Dao.ClienteDAO;
import Model.Cliente;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/cadastro")
public class CadastroController extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {

            String nome = request.getParameter("nome");
            String email = request.getParameter("email");
            String senha = request.getParameter("senha");
            String confirmarSenha = request.getParameter("confirmarSenha");

            // Verifica se as senhas são iguais
            if (!senha.equals(confirmarSenha)) {

                response.sendRedirect(
                        request.getContextPath() + "/cadastro.jsp?erro=senha"
                );

                return;
            }

            ClienteDAO dao = new ClienteDAO();

            // Verifica se o e-mail já está cadastrado
            if (dao.emailExiste(email)) {

                response.sendRedirect(
                        request.getContextPath() + "/cadastro.jsp?erro=email"
                );

                return;
            }

            // Cria o cliente
            Cliente cliente = new Cliente();

            cliente.setNome(nome);
            cliente.setEmail(email);
            cliente.setSenha(senha);

            // Salva no banco
            dao.Cadastrar(cliente);

            // Volta para o login
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp?cadastro=sucesso"
            );

        } catch (Exception e) {

            e.printStackTrace();

            response.sendRedirect(
                    request.getContextPath() + "/cadastro.jsp?erro=true"
            );
        }
    }
}