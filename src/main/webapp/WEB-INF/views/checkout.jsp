<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="Model.ItemCarrinho,compra.Comprovante,java.text.NumberFormat,java.util.Locale" %>

<!DOCTYPE html>
<html lang="pt-br">

<head>

    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Pagamento | G10 Store</title>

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
            width: 90%;
            max-width: 1000px;
            margin: 40px auto;
        }

        h1 {
            margin-bottom: 8px;
        }

        .subtitulo {
            color: #6b7280;
            margin-bottom: 30px;
        }

        .checkout {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 25px;
        }

        .card {
            background: white;
            padding: 30px;
            border-radius: 14px;
            box-shadow: 0 3px 12px rgba(0,0,0,0.08);
        }

        .card h2 {
            margin-bottom: 20px;
        }

        .produto {
            padding: 12px 0;
            border-bottom: 1px solid #e5e7eb;
        }

        .produto-nome {
            font-weight: bold;
            margin-bottom: 5px;
        }

        .produto-info {
            color: #6b7280;
            font-size: 14px;
        }

        .total {
            display: flex;
            justify-content: space-between;
            margin-top: 25px;
            font-size: 22px;
            font-weight: bold;
        }

        .pix {
            text-align: center;
        }

        .pix-logo {
            font-size: 22px;
            font-weight: bold;
            margin-bottom: 20px;
        }

        .qr {
            width: 220px;
            height: 220px;
            margin: 0 auto 20px;
            padding: 12px;
            background: white;
            border: 2px solid #111827;
            display: grid;
            grid-template-columns: repeat(11, 1fr);
            grid-template-rows: repeat(11, 1fr);
            gap: 2px;
        }

        .qr div {
            background: #111827;
        }

        .qr .branco {
            background: white;
        }

        .simulacao {
            background: #fef3c7;
            color: #92400e;
            padding: 12px;
            border-radius: 8px;
            font-size: 13px;
            margin-bottom: 20px;
        }

        .valor-pix {
            font-size: 26px;
            font-weight: bold;
            margin: 15px 0;
        }

        .instrucao {
            color: #6b7280;
            font-size: 14px;
            margin-bottom: 20px;
        }

        .pagar {
            width: 100%;
            border: none;
            padding: 14px;
            border-radius: 8px;
            background: #16a34a;
            color: white;
            font-size: 16px;
            font-weight: bold;
            cursor: pointer;
        }

        .pagar:hover {
            background: #15803d;
        }

        .vazio {
            background: white;
            padding: 40px;
            border-radius: 12px;
            text-align: center;
        }

        .vazio a {
            display: inline-block;
            margin-top: 20px;
            padding: 12px 20px;
            background: #2563eb;
            color: white;
            border-radius: 8px;
            text-decoration: none;
        }

        @media(max-width: 750px) {

            .checkout {
                grid-template-columns: 1fr;
            }
        }

    </style>

</head>

<body>

<header>

    <div class="logo">
        G10 <span>Store</span>
    </div>

    <a class="voltar"
       href="<%= request.getContextPath() %>/carrinho">
        ← Voltar ao carrinho
    </a>

</header>

<main>

    <%

        List<ItemCarrinho> carrinho =
                (List<ItemCarrinho>) request.getAttribute("itens");

        Comprovante resumo = (Comprovante) request.getAttribute("resumo");
        Comprovante presente = (Comprovante) request.getAttribute("presente");
        NumberFormat moeda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

        if (carrinho != null && !carrinho.isEmpty()) {

            

    %>

    <h1>Finalizar compra</h1>

    <p class="subtitulo">
        Confira seu pedido e simule o pagamento.
    </p>

    <div class="checkout">

        <!-- RESUMO DO PEDIDO -->

        <div class="card">

            <h2>Resumo do pedido</h2>

            <%

                for (ItemCarrinho item : carrinho) {

            %>

            <div class="produto">

                <div class="produto-nome">
                    <%= seguranca.Html.escapar(item.getProduto().getNome()) %>
                </div>

                <div class="produto-info">

                    <%= item.getQuantidade() %> x
                    R$ <%= String.format("%.2f",
                        item.getProduto().getPreco()) %>

                    =

                    R$ <%= String.format("%.2f",
                        item.getSubtotal()) %>

                </div>

            </div>

            <%

                }

            %>

            <p>Produtos · <%= moeda.format(resumo.subtotal()) %></p>
            <% for (compra.frete.Frete.Parcela parcela : resumo.parcelasFrete()) { %>
                <p><%= parcela.descricao() %> · <%= moeda.format(parcela.valor()) %></p>
            <% } %>
            <p>Embalagem · <span id="taxa"><%= moeda.format(resumo.embalagem().valor()) %></span></p>
            <div class="total">

                <span>Total</span>

                <span>
                    <output id="totalPedido"><%= moeda.format(resumo.total()) %></output>
                </span>

            </div>

        </div>


        <!-- PAGAMENTO PIX -->

        <div class="card pix">

            <div class="pix-logo">
                Pagamento via PIX
            </div>

            <div class="simulacao">
                Ambiente acadêmico — pagamento apenas simulado.
            </div>


            <!-- QR CODE VISUAL FICTÍCIO -->

            <div class="qr">

                <div></div><div></div><div></div>
                <div class="branco"></div><div></div>
                <div class="branco"></div><div></div>
                <div></div><div class="branco"></div>
                <div></div><div></div>

                <div></div><div class="branco"></div><div></div>
                <div></div><div></div>
                <div class="branco"></div><div class="branco"></div>
                <div></div><div></div>
                <div class="branco"></div><div></div>

                <div></div><div></div><div></div>
                <div class="branco"></div><div></div>
                <div></div><div></div>
                <div class="branco"></div><div></div>
                <div></div><div></div>

                <div class="branco"></div><div></div><div class="branco"></div>
                <div></div><div></div>
                <div class="branco"></div><div></div>
                <div></div><div class="branco"></div>
                <div></div><div class="branco"></div>

                <div></div><div></div><div class="branco"></div>
                <div></div><div class="branco"></div>
                <div></div><div></div>
                <div></div><div></div>
                <div class="branco"></div><div></div>

                <div class="branco"></div><div></div><div></div>
                <div class="branco"></div><div></div>
                <div></div><div class="branco"></div>
                <div></div><div></div>
                <div></div><div class="branco"></div>

                <div></div><div class="branco"></div><div></div>
                <div></div><div></div>
                <div class="branco"></div><div></div>
                <div class="branco"></div><div></div>
                <div></div><div></div>

                <div></div><div></div><div class="branco"></div>
                <div></div><div></div>
                <div></div><div class="branco"></div>
                <div></div><div class="branco"></div>
                <div></div><div></div>

                <div class="branco"></div><div></div><div></div>
                <div class="branco"></div><div></div>
                <div class="branco"></div><div></div>
                <div></div><div></div>
                <div class="branco"></div><div></div>

                <div></div><div class="branco"></div><div></div>
                <div></div><div class="branco"></div>
                <div></div><div></div>
                <div class="branco"></div><div></div>
                <div></div><div></div>

                <div></div><div></div><div></div>
                <div class="branco"></div><div></div>
                <div></div><div class="branco"></div>
                <div></div><div></div>
                <div class="branco"></div><div></div>

            </div>


            <p class="instrucao">
                QR Code demonstrativo. Nenhuma transação financeira será realizada.
            </p>

            


            <form
                    action="<%= request.getContextPath() %>/finalizarCompra"
                    method="post">
            <input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>">

                <input type="hidden" name="checkoutId" value="<%=request.getAttribute("checkoutId")%>">
                <label for="modalidade">Escolha a embalagem e confira o total</label>
                <select id="modalidade" name="modalidade" onchange="atualizarResumo()">
                  <% for (Comprovante opcao : List.of(resumo, presente)) { %>
                    <option value="<%= opcao == presente ? "presente" : "padrao" %>"
                            data-total="<%= moeda.format(opcao.total()) %>" data-taxa="<%= moeda.format(opcao.embalagem().valor()) %>">
                        <%= opcao.embalagem().descricao() %> · total <%= moeda.format(opcao.total()) %>
                    </option>
                  <% } %>
                </select>
                <script>
                    function atualizarResumo() {
                        const opcao = document.getElementById('modalidade').selectedOptions[0];
                        document.getElementById('totalPedido').textContent = opcao.dataset.total;
                        document.getElementById('taxa').textContent = opcao.dataset.taxa;
                    }
                    window.addEventListener('pageshow', atualizarResumo);
                </script>
                <button
                        class="pagar"
                        type="submit">

                    Simular pagamento aprovado

                </button>

            </form>

        </div>

    </div>

    <%

    } else {

    %>

    <div class="vazio">

        <h2>Seu carrinho está vazio</h2>

        <p>
            Não existem produtos para finalizar.
        </p>

        <a href="<%= request.getContextPath() %>/produtos">
            Voltar aos produtos
        </a>

    </div>

    <%

        }

    %>

</main>

</body>
</html>
