<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="Model.ItemCarrinho,compra.Comprovante,compra.Tarifas,compra.frete.SelecaoFrete,java.text.NumberFormat,java.util.Locale" %>

<!DOCTYPE html>

<html lang="pt-br">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Carrinho | G10 Store</title>

    <style>

        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
            font-family: Arial, sans-serif;
        }

        body {
            background: #f5f6fa;
            color: #1f2937;
        }

        header {
            background: #111827;
            color: white;
            padding: 18px 8%;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .logo {
            font-size: 24px;
            font-weight: bold;
        }

        .logo span {
            color: #3b82f6;
        }

        .voltar {
            color: white;
            text-decoration: none;
            font-weight: bold;
        }

        main {
            width: 84%;
            max-width: 1100px;
            margin: 40px auto;
        }

        h1 {
            margin-bottom: 30px;
        }

        .erro {
            background: #fee2e2;
            color: #991b1b;
            padding: 14px;
            border-radius: 8px;
            margin-bottom: 20px;
        }

        .item {
            background: white;
            padding: 20px;
            margin-bottom: 18px;
            border-radius: 12px;
            box-shadow: 0 3px 12px rgba(0,0,0,0.08);

            display: flex;
            align-items: center;
            gap: 20px;
        }

        .imagem {
            width: 120px;
            height: 100px;
            background: #f3f4f6;
            border-radius: 8px;

            display: flex;
            align-items: center;
            justify-content: center;

            overflow: hidden;
        }

        .imagem img {
            width: 100%;
            height: 100%;
            object-fit: contain;
        }

        .informacoes {
            flex: 1;
        }

        .informacoes h2 {
            font-size: 19px;
            margin-bottom: 8px;
        }

        .preco {
            font-weight: bold;
            margin-bottom: 6px;
        }

        .estoque {
            color: #6b7280;
            font-size: 13px;
        }

        .quantidade {
            display: flex;
            align-items: center;
            gap: 8px;
        }

        .quantidade input {
            width: 70px;
            padding: 9px;
            border: 1px solid #d1d5db;
            border-radius: 6px;
        }

        .atualizar {
            padding: 9px 12px;
            border: none;
            border-radius: 6px;
            background: #2563eb;
            color: white;
            cursor: pointer;
        }

        .remover {
            padding: 9px 12px;
            border: none;
            border-radius: 6px;
            background: #dc2626;
            color: white;
            cursor: pointer;
        }

        .subtotal {
            font-size: 17px;
            font-weight: bold;
            min-width: 130px;
            text-align: right;
        }

        .resumo {
            background: white;
            margin-top: 30px;
            padding: 25px;
            border-radius: 12px;
            box-shadow: 0 3px 12px rgba(0,0,0,0.08);
        }

        .total {
            display: flex;
            justify-content: space-between;
            font-size: 24px;
            font-weight: bold;
            margin-bottom: 20px;
        }

        .finalizar {
            display: block;
            width: 100%;
            padding: 14px;

            border: none;
            border-radius: 8px;

            background: #16a34a;
            color: white;

            font-size: 16px;
            font-weight: bold;

            text-align: center;
            text-decoration: none;

            cursor: pointer;
        }

        .finalizar:hover {
            background: #15803d;
        }

        .vazio {
            background: white;
            padding: 40px;
            text-align: center;
            border-radius: 12px;
        }

        .vazio p {
            color: #6b7280;
            margin-bottom: 20px;
        }

        .continuar {
            display: inline-block;
            padding: 12px 20px;
            background: #2563eb;
            color: white;
            border-radius: 8px;
            text-decoration: none;
        }

        @media(max-width: 700px) {

            .item {
                flex-direction: column;
                align-items: stretch;
            }

            .imagem {
                width: 100%;
                height: 180px;
            }

            .subtotal {
                text-align: left;
            }
        }

    </style>

</head>

<body>

<header>

    <div class="logo">
        G10 <span>Store</span>
    </div>

    <a
            class="voltar"
            href="<%= request.getContextPath() %>/produtos">

        ← Continuar comprando

    </a>

</header>


<main>

    <h1>Meu carrinho</h1>

    <%

        String erro =
                (String) session.getAttribute("erroCarrinho");

        if (erro != null) {

    %>

    <div class="erro">

        <%= seguranca.Html.escapar(erro) %>

    </div>

    <%

            session.removeAttribute("erroCarrinho");

        }

        List<ItemCarrinho> carrinho =
                (List<ItemCarrinho>) request.getAttribute("itens");

        Comprovante resumo = (Comprovante) request.getAttribute("resumo");
        SelecaoFrete entrega = (SelecaoFrete) request.getAttribute("entrega");
        NumberFormat moeda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

        if (carrinho != null && !carrinho.isEmpty()) {

            for (ItemCarrinho item : carrinho) {



    %>


    <div class="item">

        <div class="imagem">

            <%

                if (item.getProduto().getImagem() != null
                        && !item.getProduto().getImagem().isEmpty()) {

            %>

            <img
                    src="<%= request.getContextPath() %>/imagens/produtos/<%= seguranca.Html.escapar(item.getProduto().getImagem()) %>"
                    alt="<%= seguranca.Html.escapar(item.getProduto().getNome()) %>">

            <%

            } else {

            %>

            📦

            <%

                }

            %>

        </div>


        <div class="informacoes">

            <h2>
                <%= seguranca.Html.escapar(item.getProduto().getNome()) %>
            </h2>

            <p class="preco">

                R$
                <%= String.format("%.2f",
                        item.getProduto().getPreco()) %>

            </p>

            <p class="estoque">

                Disponível:
                <%= item.getProduto().getEstoque() %>
                unidade(s)

            </p>

        </div>


        <!-- ALTERAR QUANTIDADE -->

        <form
                class="quantidade"
                action="<%= request.getContextPath() %>/carrinho"
                method="post">
            <input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>">

            <input
                    type="hidden"
                    name="acao"
                    value="atualizar">

            <input
                    type="hidden"
                    name="produtoId"
                    value="<%= item.getProduto().getId() %>">

            <input
                    type="number"
                    name="quantidade"
                    min="1"
                    max="<%= item.getProduto().getEstoque() %>"
                    value="<%= item.getQuantidade() %>"
                    required>

            <button
                    class="atualizar"
                    type="submit">

                Atualizar

            </button>

        </form>


        <!-- REMOVER -->

        <form
                action="<%= request.getContextPath() %>/carrinho"
                method="post">
            <input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>">

            <input
                    type="hidden"
                    name="acao"
                    value="remover">

            <input
                    type="hidden"
                    name="produtoId"
                    value="<%= item.getProduto().getId() %>">

            <button
                    class="remover"
                    type="submit">

                Remover

            </button>

        </form>


        <div class="subtotal">

            R$
            <%= String.format("%.2f",
                    item.getSubtotal()) %>

        </div>

    </div>


    <%

        }

    %>


    <div class="resumo">
        <form method="post" action="<%= request.getContextPath() %>/carrinho" onchange="this.requestSubmit()">
            <input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>">
            <input type="hidden" name="acao" value="entrega">
            <fieldset style="padding:1em;margin-bottom:1em">
                <legend>Entrega e seguros por pedido</legend>
                <label>Frete
                    <select name="tipoFrete">
                        <option value="normal" <%= entrega.expresso() ? "" : "selected" %>>Normal · <%= moeda.format(Tarifas.NORMAL) %></option>
                        <option value="expresso" <%= entrega.expresso() ? "selected" : "" %>>Expresso · <%= moeda.format(Tarifas.EXPRESSO) %></option>
                    </select>
                </label>
                <p><label><input type="checkbox" name="quedas" value="sim" <%= entrega.quedas() ? "checked" : "" %>> Seguro contra quedas · <%= moeda.format(Tarifas.QUEDAS) %></label></p>
                <p><label><input type="checkbox" name="roubos" value="sim" <%= entrega.roubos() ? "checked" : "" %>> Seguro contra roubos · <%= moeda.format(Tarifas.ROUBOS) %></label></p>
                <button type="submit">Atualizar entrega</button>
            </fieldset>
        </form>
        <p>Produtos · <%= moeda.format(resumo.subtotal()) %></p>
        <% for (compra.frete.Frete.Parcela parcela : resumo.parcelasFrete()) { %>
            <p><%= parcela.descricao() %> · <%= moeda.format(parcela.valor()) %></p>
        <% } %>

        <div class="total">

            <span>Total com embalagem padrão</span>

            <span>
                <%= moeda.format(resumo.total()) %>
            </span>

        </div>

        <a
                class="finalizar"
                href="<%= request.getContextPath() %>/checkout">

            Finalizar compra

        </a>

    </div>


    <%

    } else {

    %>


    <div class="vazio">

        <h2>Seu carrinho está vazio</h2>

        <p>
            Adicione algum produto para continuar.
        </p>

        <a
                class="continuar"
                href="<%= request.getContextPath() %>/produtos">

            Ver produtos

        </a>

    </div>


    <%

        }

    %>

</main>

</body>

</html>
