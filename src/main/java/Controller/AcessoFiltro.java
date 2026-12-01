package Controller;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.IOException;
import java.util.Set;
import java.util.UUID;

@WebFilter("/*")
public class AcessoFiltro implements Filter {
    private static final Set<String> PUBLICAS = Set.of("/", "", "/login", "/cadastro", "/login.jsp", "/cadastro.jsp");

    public void doFilter(ServletRequest entrada, ServletResponse saida, FilterChain cadeia)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) entrada;
        HttpServletResponse res = (HttpServletResponse) saida;
        req.setCharacterEncoding("UTF-8");
        res.setHeader("X-Content-Type-Options", "nosniff");
        res.setHeader("X-Frame-Options", "DENY");
        res.setHeader("Cache-Control", "no-store");
        String path = req.getServletPath();
        if (path.equals("/api/produtos") || path.startsWith("/imagens/")) {
            cadeia.doFilter(req, res);
            return;
        }
        HttpSession sessao = req.getSession();
        if (!PUBLICAS.contains(path) && sessao.getAttribute("email") == null) {
            res.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }
        synchronized (sessao) {
            if (sessao.getAttribute("csrf") == null) sessao.setAttribute("csrf", UUID.randomUUID().toString());
        }
        if ("POST".equals(req.getMethod()) && !sessao.getAttribute("csrf").equals(req.getParameter("csrf"))) {
            res.sendError(403, "Formulário expirado. Reabra a página.");
            return;
        }
        cadeia.doFilter(req, res);
    }
}
