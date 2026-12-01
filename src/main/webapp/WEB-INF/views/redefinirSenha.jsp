<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html lang="pt-br">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Redefinir Senha | G10 Store</title>

    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
            font-family: Arial, sans-serif;
        }

        body {
            min-height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
            background: #f3f4f6;
        }

        .container {
            width: 100%;
            max-width: 430px;
            padding: 40px;
            background: white;
            border-radius: 16px;
            box-shadow: 0 10px 35px rgba(0, 0, 0, 0.12);
        }

        .logo {
            text-align: center;
            font-size: 25px;
            font-weight: bold;
            color: #111827;
            margin-bottom: 25px;
        }

        .logo span {
            color: #2563eb;
        }

        h1 {
            text-align: center;
            margin-bottom: 8px;
            color: #1f2937;
        }

        .subtitulo {
            text-align: center;
            margin-bottom: 30px;
            color: #6b7280;
            font-size: 14px;
        }

        .campo {
            margin-bottom: 18px;
        }

        .campo label {
            display: block;
            margin-bottom: 7px;
            font-weight: bold;
            color: #374151;
            font-size: 14px;
        }

        .campo input {
            width: 100%;
            padding: 13px;
            border: 1px solid #d1d5db;
            border-radius: 8px;
            font-size: 15px;
            outline: none;
        }

        .campo input:focus {
            border-color: #2563eb;
        }

        button {
            width: 100%;
            padding: 13px;
            border: none;
            border-radius: 8px;
            background: #2563eb;
            color: white;
            font-size: 16px;
            font-weight: bold;
            cursor: pointer;
            transition: 0.2s;
        }

        button:hover {
            background: #1d4ed8;
        }

        .voltar {
            text-align: center;
            margin-top: 25px;
            font-size: 14px;
        }

        .voltar a {
            color: #2563eb;
            text-decoration: none;
            font-weight: bold;
        }

        .voltar a:hover {
            text-decoration: underline;
        }

        .erro {
            padding: 10px;
            margin-bottom: 20px;
            border-radius: 8px;
            background: #fee2e2;
            color: #991b1b;
            text-align: center;
            font-size: 14px;
        }
    </style>

</head>

<body>

<div class="container">

    <div class="logo">
        G10 <span>Store</span>
    </div>

    <h1>Redefinir senha</h1>

    <p class="subtitulo">
        Confirme a senha atual e escolha uma nova senha de pelo menos 8 caracteres.
    </p>

    <%
        String erro = request.getParameter("erro");

        if ("email".equals(erro)) {
    %>

    <div class="erro">
        E-mail não encontrado.
    </div>

    <%
    } else if ("senha".equals(erro)) {
    %>

    <div class="erro">
        As senhas não são iguais.
    </div>

    <%
    } else if (erro != null) {
    %>

    <div class="erro">
        Não foi possível alterar a senha.
    </div>

    <%
        }
    %>

    <form action="<%= request.getContextPath() %>/redefinirSenha" method="post">
            <input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>">

        <div class="campo">

            <label for="atual">Senha atual</label>

            <input
                    type="password"
                    id="atual"
                    name="atual"
                    placeholder="Digite a senha atual"
                    required>

        </div>

        <div class="campo">

            <label for="senha">Nova senha</label>

            <input
                    type="password"
                    id="senha"
                    name="senha"
                    placeholder="Digite sua nova senha"
                    minlength="8" maxlength="256"
                    required>

        </div>

        <div class="campo">

            <label for="confirmarSenha">Confirmar nova senha</label>

            <input
                    type="password"
                    id="confirmarSenha"
                    name="confirmarSenha"
                    placeholder="Digite novamente a nova senha"
                    minlength="8" maxlength="256"
                    required>

        </div>

        <button type="submit">
            Alterar senha
        </button>

    </form>

    <div class="voltar">

        <a href="<%= request.getContextPath() %>/produtos">
            Voltar para a loja
        </a>

    </div>

</div>

</body>

</html>
