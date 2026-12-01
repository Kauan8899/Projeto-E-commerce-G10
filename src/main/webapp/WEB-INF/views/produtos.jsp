<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="Model.Produto" %>

<!DOCTYPE html>
<html lang="pt-br">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Produtos | E-commerce G10</title>

    <style>

        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
            font-family: Arial, sans-serif;
        }

        body {
            background-color: #f5f6fa;
            color: #222;
        }

        header {
            background-color: #111827;
            color: white;
            padding: 18px 8%;
            display: flex;
            justify-content: space-between;
            align-items: center;
            gap: 30px;
        }

        .logo {
            font-size: 24px;
            font-weight: bold;
            white-space: nowrap;
        }

        .logo span {
            color: #3b82f6;
        }

        .pesquisa {
            flex: 1;
            max-width: 600px;
            display: flex;
        }

        .pesquisa input {
            width: 100%;
            padding: 12px 15px;
            border: none;
            border-radius: 8px 0 0 8px;
            outline: none;
            font-size: 15px;
        }

        .pesquisa button {
            padding: 0 20px;
            border: none;
            background-color: #3b82f6;
            color: white;
            cursor: pointer;
            border-radius: 0 8px 8px 0;
            font-weight: bold;
        }

        .pesquisa button:hover {
            background-color: #2563eb;
        }

        .carrinho {
            text-decoration: none;
            color: white;
            font-size: 16px;
            white-space: nowrap;
        }

        main {
            width: 84%;
            max-width: 1300px;
            margin: 40px auto;
        }

        .titulo-area {
            margin-bottom: 30px;
        }

        .titulo-area h1 {
            font-size: 30px;
            margin-bottom: 8px;
        }

        .titulo-area p {
            color: #6b7280;
        }

        .produtos {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(230px, 1fr));
            gap: 25px;
        }

        .produto {
            background-color: white;
            border-radius: 12px;
            padding: 18px;
            box-shadow: 0 3px 12px rgba(0, 0, 0, 0.08);
            transition: 0.2s;
        }

        .produto:hover {
            transform: translateY(-5px);
            box-shadow: 0 8px 20px rgba(0, 0, 0, 0.12);
        }

        .produto-imagem {
            width: 100%;
            height: 180px;
            background-color: #f1f3f5;
            border-radius: 10px;
            display: flex;
            justify-content: center;
            align-items: center;
            margin-bottom: 18px;
            overflow: hidden;
        }

        .produto-imagem img {
            width: 100%;
            height: 100%;
            object-fit: contain;
        }

        .produto h2 {
            font-size: 19px;
            margin-bottom: 8px;
        }

        .descricao {
            color: #6b7280;
            font-size: 14px;
            min-height: 40px;
            margin-bottom: 15px;
        }

        .preco {
            color: #111827;
            font-size: 24px;
            font-weight: bold;
            margin-bottom: 6px;
        }

        .estoque {
            font-size: 13px;
            color: #16a34a;
            margin-bottom: 15px;
        }

        .sem-estoque {
            font-size: 13px;
            color: #dc2626;
            margin-bottom: 15px;
        }

        .botao-carrinho {
            width: 100%;
            padding: 12px;
            background-color: #2563eb;
            color: white;
            border: none;
            border-radius: 8px;
            font-size: 15px;
            font-weight: bold;
            cursor: pointer;
            transition: 0.2s;
        }

        .botao-carrinho:hover {
            background-color: #1d4ed8;
        }

        .botao-carrinho:disabled {
            background-color: #9ca3af;
            cursor: not-allowed;
        }

        .nenhum-produto {
            background-color: white;
            padding: 30px;
            border-radius: 12px;
            color: #6b7280;
        }

        .limpar-pesquisa {
            display: inline-block;
            margin-top: 12px;
            color: #2563eb;
            text-decoration: none;
            font-size: 14px;
        }

        .limpar-pesquisa:hover {
            text-decoration: underline;
        }

        footer {
            margin-top: 60px;
            padding: 25px;
            background-color: #111827;
            color: #9ca3af;
            text-align: center;
        }

        @media (max-width: 700px) {

            header {
                flex-direction: column;
                padding: 20px;
            }

            .pesquisa {
                width: 100%;
            }

            main {
                width: 92%;
            }
        }

    </style>

</head>

<body>

<header>

    <div class="logo">
        G10 <span>Store</span>
    </div>

    <!-- PESQUISA -->
    <form
            class="pesquisa"
            action="<%= request.getContextPath() %>/produtos"
            method="get">

        <input
                type="text"
                name="busca"
                placeholder="Pesquisar produtos..."
                value="<%= seguranca.Html.escapar(request.getParameter("busca")) %>">

        <button type="submit">
            Buscar
        </button>

    </form>

    <a
            class="carrinho"
            href="<%= request.getContextPath() %>/carrinho">

        🛒 Carrinho

    </a>

<a href="<%=request.getContextPath()%>/pedidos">Meus pedidos</a>
<a href="<%=request.getContextPath()%>/redefinirSenha.jsp">Alterar senha</a>
<form action="<%=request.getContextPath()%>/sair" method="post">
            <input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>"><button>Sair</button></form>
</header>

<main>

    <div class="titulo-area">

        <h1>Nossos produtos</h1>

        <%
            String busca = request.getParameter("busca");

            if (busca != null && !busca.trim().isEmpty()) {
        %>

        <p>
            Resultado da pesquisa por:
            <strong><%= seguranca.Html.escapar(busca) %></strong>
        </p>

        <a
                class="limpar-pesquisa"
                href="<%= request.getContextPath() %>/produtos">

            Mostrar todos os produtos

        </a>

        <%
        } else {
        %>

        <p>
            Encontre os melhores produtos da G10 Store.
        </p>

        <%
            }
        %>

    </div>

    <section class="produtos">

        <%

            List<Produto> produtos =
                    (List<Produto>) request.getAttribute("produtos");

            if (produtos != null && !produtos.isEmpty()) {

                for (Produto produto : produtos) {

        %>

        <div class="produto">

            <div class="produto-imagem">

                <%
                    if (produto.getImagem() != null
                            && !produto.getImagem().isEmpty()) {
                %>

                <img
                        src="<%= request.getContextPath() %>/imagens/produtos/<%= seguranca.Html.escapar(produto.getImagem()) %>"
                        alt="<%= seguranca.Html.escapar(produto.getNome()) %>">

                <%
                } else {
                %>

                <span>📦</span>

                <%
                    }
                %>

            </div>

            <h2>
                <%= seguranca.Html.escapar(produto.getNome()) %>
            </h2>

            <p class="descricao">
                <%= seguranca.Html.escapar(produto.getDescricao()) %>
            </p>

            <p class="preco">

                R$
                <%= String.format("%.2f", produto.getPreco()) %>

            </p>

            <%
                if (produto.getEstoque() > 0) {
            %>

            <p class="estoque">

                ● Em estoque -
                <%= produto.getEstoque() %>
                unidade(s)

            </p>

            <form
                    action="<%= request.getContextPath() %>/carrinho"
                    method="post">
            <input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>">

                <input
                        type="hidden"
                        name="produtoId"
                        value="<%= produto.getId() %>">

                <button
                        type="submit"
                        class="botao-carrinho">

                    Adicionar ao carrinho

                </button>

            </form>

            <%
            } else {
            %>

            <p class="sem-estoque">
                ● Produto esgotado
            </p>

            <button
                    class="botao-carrinho"
                    disabled>

                Produto esgotado

            </button>

            <%
                }
            %>

        </div>

        <%

            }

        } else {

        %>

        <div class="nenhum-produto">

            <%
                if (busca != null && !busca.trim().isEmpty()) {
            %>

            Nenhum produto encontrado para
            "<strong><%= seguranca.Html.escapar(busca) %></strong>".

            <%
            } else {
            %>

            Nenhum produto cadastrado.

            <%
                }
            %>

        </div>

        <%

            }

        %>

    </section>

</main>

<footer>

    <p>
        © 2026 G10 Store - Projeto de E-commerce
    </p>

</footer>

</body>

</html>
