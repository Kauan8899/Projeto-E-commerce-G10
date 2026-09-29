<%--
  Created by IntelliJ IDEA.
  User: Kauan
  Date: 27/09/2026
  Time: 16:04
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html lang="pt-br">

<head>

    <meta charset="UTF-8">

    <title>Compra concluída | G10 Store</title>

    <style>

        * {
            box-sizing: border-box;
            font-family: Arial, sans-serif;
        }

        body {
            margin: 0;
            min-height: 100vh;
            background: #f5f6fa;

            display: flex;
            justify-content: center;
            align-items: center;
        }

        .sucesso {
            width: 90%;
            max-width: 500px;

            background: white;

            padding: 45px;

            border-radius: 16px;

            text-align: center;

            box-shadow: 0 10px 35px rgba(0,0,0,0.12);
        }

        .icone {
            font-size: 60px;
            margin-bottom: 20px;
        }

        h1 {
            color: #16a34a;
            margin-bottom: 10px;
        }

        p {
            color: #6b7280;
            margin-bottom: 30px;
        }

        a {
            display: block;

            padding: 13px;

            margin-top: 10px;

            border-radius: 8px;

            text-decoration: none;

            font-weight: bold;
        }

        .produtos {
            background: #2563eb;
            color: white;
        }

        .nota {
            background: #111827;
            color: white;
        }

    </style>

</head>

<body>

<div class="sucesso">

    <div class="icone">
        ✅
    </div>

    <h1>Pagamento aprovado!</h1>

    <p>
        Sua compra foi concluída com sucesso.
        O estoque dos produtos foi atualizado.
    </p>

    <a
            class="nota"
            href="<%= request.getContextPath() %>/comprovante">

        📄 Gerar comprovante em PDF

    </a>

    <a
            class="produtos"
            href="<%= request.getContextPath() %>/produtos">

        Continuar comprando

    </a>

</div>

</body>

</html>
