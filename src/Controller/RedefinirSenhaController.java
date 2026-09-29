package Controller;

import Dao.ClienteDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/redefinirSenha")
public class RedefinirSenhaController extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {

            String email = request.getParameter("email");
            String senha = request.getParameter("senha");
            String confirmarSenha = request.getParameter("confirmarSenha");

            // Verifica se as senhas são iguais
            if (!senha.equals(confirmarSenha)) {

                response.sendRedirect(
                        request.getContextPath()
                                + "/redefinirSenha.jsp?erro=senha"
                );

                return;
            }

            ClienteDAO dao = new ClienteDAO();

            // Verifica se o e-mail existe no banco
            if (!dao.emailExiste(email)) {

                response.sendRedirect(
                        request.getContextPath()
                                + "/redefinirSenha.jsp?erro=email"
                );

                return;
            }

            // Altera a senha no banco
            dao.alterarSenha(email, senha);

            // Volta para o login
            response.sendRedirect(
                    request.getContextPath()
                            + "/login.jsp?senhaAlterada=sucesso"
            );

        } catch (Exception e) {

            e.printStackTrace();

            response.sendRedirect(
                    request.getContextPath()
                            + "/redefinirSenha.jsp?erro=true"
            );
        }
    }
}