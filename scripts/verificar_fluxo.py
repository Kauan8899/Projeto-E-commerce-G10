"""Teste de integração para banco de demonstração com Tomcat ativo."""
import http.cookiejar
import json
import os
import secrets
import urllib.error
import urllib.parse
import urllib.request
from html.parser import HTMLParser

# Aponte explicitamente para o Tomcat ligado ao MySQL isolado de demonstração.
if os.getenv("G10_TESTE_ISOLADO") != "sim":
    raise SystemExit("Use uma instância de demonstração e configure G10_TESTE_ISOLADO=sim.")
BASE = os.environ["G10_BASE_URL"].rstrip("/")
TOKEN = os.environ["G10_ADMIN_TOKEN"]
if not TOKEN:
    raise ValueError("Configure o token administrativo do ambiente de teste.")


class Formularios(HTMLParser):
    def __init__(self):
        super().__init__()
        self.campos = {}

    def handle_starttag(self, tag, attrs):
        dados = dict(attrs)
        if tag == "input" and dados.get("type") == "hidden":
            self.campos[dados["name"]] = dados.get("value", "")


class Navegador:
    def __init__(self):
        self.http = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar()))

    def enviar(self, rota, *, metodo="GET", dados=None, headers=None, status=200):
        req = urllib.request.Request(BASE + rota, data=dados, headers=headers or {}, method=metodo)
        try:
            resposta = self.http.open(req, timeout=15)
        except urllib.error.HTTPError as erro:
            resposta = erro
        with resposta:
            corpo = resposta.read().decode()
            if resposta.status != status:
                raise AssertionError(f"{metodo} {rota}: esperado {status}, recebido {resposta.status}")
            return corpo

    def form(self, origem, destino, valores):
        pagina = Formularios()
        pagina.feed(self.enviar(origem))
        campos = {k: v for k, v in pagina.campos.items() if k in ("csrf", "checkoutId")}
        campos.update(valores)
        return self.enviar(destino, metodo="POST", dados=urllib.parse.urlencode(campos).encode())

    def conta(self):
        email = f"teste-{secrets.token_hex(8)}@example.invalid"
        senha = secrets.token_urlsafe(20)
        self.form("/cadastro.jsp", "/cadastro", dict(nome="Teste G10", email=email, senha=senha, confirmarSenha=senha))
        html = self.form("/login.jsp", "/login", dict(email=email, senha=senha))
        assert "Nossos produtos" in html

    def adicionar(self, id_produto):
        html = self.form("/produtos", "/carrinho", dict(produtoId=id_produto))
        assert "Finalizar compra" in html


def api(nav, metodo, identificador="", dados=None, status=200):
    rota = "/api/produtos" + (f"/{identificador}" if identificador else "")
    corpo = nav.enviar(rota, metodo=metodo, dados=None if dados is None else json.dumps(dados).encode(),
                       headers={"Authorization": "Bearer " + TOKEN, "Content-Type": "application/json"}, status=status)
    return json.loads(corpo) if corpo else None


def verificar():
    primeiro, segundo = Navegador(), Navegador()
    assert "Bem-vindo" in primeiro.enviar("/checkout")
    primeiro.enviar("/api/produtos", metodo="POST", status=401)
    primeiro.enviar("/api/produtos", metodo="PATCH", status=405)
    primeiro.enviar("/api/produtos", metodo="OPTIONS", status=204)
    primeiro.enviar("/api/produtos/9999999999999", status=400)
    primeiro.enviar("/api/produtos/999999999", status=404)
    cab = {"Authorization": "Bearer " + TOKEN}
    primeiro.enviar("/api/produtos", metodo="POST", dados=b"{}", headers=cab, status=415)
    cab["Content-Type"] = "application/json"
    primeiro.enviar("/api/produtos", metodo="POST", dados=b"{}", headers=cab, status=400)
    primeiro.enviar("/api/produtos", metodo="POST", dados=b" " * 16385, headers=cab, status=413)
    ids = []
    try:
        for nome in ("Primeiro", "Disputado"):
            p = api(primeiro, "POST", dados=dict(nome=nome, descricao="Produto temporário", preco=12.50, estoque=1), status=201)
            ids.append(p["id"])
        primeiro.conta()
        segundo.conta()
        primeiro.enviar("/carrinho", metodo="POST", dados=b"produtoId=1", status=403)
        for identificador in ids:
            primeiro.adicionar(identificador)
        segundo.adicionar(ids[1])
        antigo = Formularios()
        antigo.feed(segundo.enviar("/checkout"))
        dados_antigos = urllib.parse.urlencode({k: antigo.campos[k] for k in ("csrf", "checkoutId")}).encode()
        carrinho = segundo.form("/carrinho", "/carrinho", dict(acao="entrega", tipoFrete="expresso", quedas="sim", roubos="sim"))
        assert "42,50" in carrinho
        assert "Meu carrinho" in segundo.enviar("/finalizarCompra", metodo="POST", dados=dados_antigos)
        checkout = segundo.enviar("/checkout")
        assert "42,50" in checkout and "47,50" in checkout
        pagina = Formularios()
        pagina.feed(checkout)
        campos = {k: pagina.campos[k] for k in ("csrf", "checkoutId")}
        campos["modalidade"] = "presente"
        dados = urllib.parse.urlencode(campos).encode()
        html = segundo.enviar("/finalizarCompra", metodo="POST", dados=dados)
        assert "Pagamento aprovado!" in html
        recibo = segundo.enviar("/comprovante.jsp")
        assert all(texto in recibo for texto in ("Disputado", "Entrega expressa", "Seguro contra quedas",
                                                  "Seguro contra roubos", "Presente", "47,50"))
        assert "Meu carrinho" in segundo.enviar("/finalizarCompra", metodo="POST", dados=dados)
        assert segundo.enviar("/comprovante.jsp") == recibo
        historico = segundo.enviar("/pedidos")
        assert "PIX simulado" in historico and "Disputado" in historico and "47,50" in historico
        assert "Disputado" not in primeiro.enviar("/pedidos")
        html = primeiro.form("/checkout", "/finalizarCompra", {})
        assert "Preço ou estoque alterado" in html
        assert api(primeiro, "GET", ids[0])["estoque"] == 1
        assert api(primeiro, "GET", ids[1])["estoque"] == 0
        api(primeiro, "PUT", ids[0], dict(nome="Alterado", descricao="Teste", preco=15, estoque=2), 204)
        assert api(primeiro, "GET", ids[0])["nome"] == "Alterado"
        print("OK: cadastro, login, CSRF, API, compra com embalagem, comprovante, histórico por cliente e rollback.")
    finally:
        for identificador in ids:
            api(primeiro, "DELETE", identificador, status=204)


if __name__ == "__main__":
    verificar()
