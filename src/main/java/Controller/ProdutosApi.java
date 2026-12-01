package Controller;

import Model.Produto;
import Dao.ProdutoDAO;
import com.google.gson.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/api/produtos/*")
public class ProdutosApi extends HttpServlet {
    private final ProdutoDAO catalogo = new ProdutoDAO();
    private final Gson json = new GsonBuilder().setStrictness(Strictness.STRICT).serializeNulls().create();

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        String path = req.getPathInfo();
        boolean colecao = path == null || path.equals("/");
        if (!colecao && !path.matches("/[1-9][0-9]*")) {
            erro(res, 404, "Recurso inexistente.");
            return;
        }
        String metodo = req.getMethod();
        String allow = colecao ? "GET, POST, OPTIONS" : "GET, PUT, DELETE, OPTIONS";
        res.setHeader("Allow", allow);
        if ("OPTIONS".equals(metodo)) { res.setStatus(204); return; }
        if (!Arrays.asList(allow.split(", ")).contains(metodo)) { erro(res, 405, "Método inválido."); return; }
        if (!metodo.equals("GET") && !autorizado(req)) {
            res.setHeader("WWW-Authenticate", "Bearer realm=\"catalogo\"");
            erro(res, 401, "Credencial administrativa necessária.");
            return;
        }
        try {
            int id = colecao ? 0 : Integer.parseInt(path.substring(1));
            switch (metodo) {
                case "GET" -> {
                    if (colecao) {
                        json.toJson(catalogo.buscarProdutos(req.getParameter("busca")), res.getWriter());
                    } else {
                        Produto p = catalogo.buscarPorId(id);
                        if (p == null) erro(res, 404, "Produto inexistente.");
                        else json.toJson(p, res.getWriter());
                    }
                }
                case "DELETE" -> {
                    if (catalogo.excluir(id)) res.setStatus(204);
                    else erro(res, 404, "Produto inexistente.");
                }
                default -> salvar(req, res, id);
            }
        } catch (IllegalArgumentException | JsonParseException | ArithmeticException e) {
            erro(res, 400, "Confira o identificador e os campos do produto.");
        } catch (SQLException e) {
            getServletContext().log("Falha no catálogo", e);
            erro(res, 500, "Falha ao acessar o catálogo.");
        }
    }

    private boolean autorizado(HttpServletRequest req) {
        String token = System.getenv("G10_ADMIN_TOKEN");
        String recebido = req.getHeader("Authorization");
        return token != null && !token.isBlank() && recebido != null && MessageDigest.isEqual(
                ("Bearer " + token).getBytes(StandardCharsets.UTF_8), recebido.getBytes(StandardCharsets.UTF_8));
    }

    private void salvar(HttpServletRequest req, HttpServletResponse res, int id) throws IOException, SQLException {
        String tipo = Objects.toString(req.getContentType(), "").split(";", 2)[0].strip();
        if (!tipo.equalsIgnoreCase("application/json")) { erro(res, 415, "Envie application/json."); return; }
        byte[] bytes = req.getInputStream().readNBytes(16385);
        if (bytes.length > 16384) { erro(res, 413, "Corpo muito grande."); return; }
        JsonObject obj = json.fromJson(new String(bytes, StandardCharsets.UTF_8), JsonObject.class);
        if (obj == null) throw new IllegalArgumentException();
        String nome = texto(obj, "nome", 120);
        String descricao = texto(obj, "descricao", 500);
        BigDecimal preco = numero(obj, "preco");
        int estoque = numero(obj, "estoque").intValueExact();
        String imagem = obj.has("imagem") && !obj.get("imagem").isJsonNull() ? texto(obj, "imagem", 100) : null;
        if (preco.signum() < 0 || preco.stripTrailingZeros().scale() > 2 || preco.compareTo(new BigDecimal("99999999.99")) > 0
                || estoque < 0 || (imagem != null && !imagem.matches("[a-zA-Z0-9_-]+\\.(png|jpg|webp)"))) {
            throw new IllegalArgumentException();
        }
        Produto p = new Produto(id, nome, descricao, preco.setScale(2), estoque, imagem);
        if (id == 0) {
            int novo = catalogo.inserir(p);
            res.setHeader("Location", req.getContextPath() + "/api/produtos/" + novo);
            res.setStatus(201);
            json.toJson(new Produto(novo, nome, descricao, p.preco(), estoque, imagem), res.getWriter());
        } else if (catalogo.atualizar(id, p)) {
            res.setStatus(204);
        } else erro(res, 404, "Produto inexistente.");
    }

    private String texto(JsonObject obj, String campo, int limite) {
        JsonElement e = obj.get(campo);
        if (e == null || !e.isJsonPrimitive() || !e.getAsJsonPrimitive().isString()) throw new IllegalArgumentException();
        String valor = e.getAsString().strip();
        if (valor.isEmpty() || valor.length() > limite) throw new IllegalArgumentException();
        return valor;
    }

    private BigDecimal numero(JsonObject obj, String campo) {
        JsonElement e = obj.get(campo);
        if (e == null || !e.isJsonPrimitive() || !e.getAsJsonPrimitive().isNumber()) throw new IllegalArgumentException();
        return e.getAsBigDecimal();
    }

    private void erro(HttpServletResponse res, int status, String mensagem) throws IOException {
        res.setStatus(status);
        json.toJson(Map.of("erro", mensagem), res.getWriter());
    }
}
