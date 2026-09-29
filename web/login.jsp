<%--
  Created by IntelliJ IDEA.
  User: Kauan
  Date: 20/09/2026
  Time: 22:28
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html lang="pt-br">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Login | G10 Store</title>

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

        .login-container {
            width: 100%;
            max-width: 400px;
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

        .login-container h1 {
            text-align: center;
            margin-bottom: 8px;
            color: #1f2937;
        }

        .login-container .subtitulo {
            text-align: center;
            margin-bottom: 30px;
            color: #6b7280;
            font-size: 14px;
        }

        .campo {
            margin-bottom: 20px;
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

        .esqueci-senha {
            text-align: right;
            margin-top: -10px;
            margin-bottom: 20px;
        }

        .esqueci-senha a {
            color: #2563eb;
            text-decoration: none;
            font-size: 13px;
        }

        .esqueci-senha a:hover {
            text-decoration: underline;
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

        .cadastro {
            text-align: center;
            margin-top: 25px;
            font-size: 14px;
            color: #6b7280;
        }

        .cadastro a {
            color: #2563eb;
            text-decoration: none;
            font-weight: bold;
        }

        .cadastro a:hover {
            text-decoration: underline;
        }

        .mensagem {
            padding: 10px;
            margin-bottom: 20px;
            border-radius: 8px;
            background: #dcfce7;
            color: #166534;
            font-size: 14px;
            text-align: center;
        }

        .erro {
            padding: 10px;
            margin-bottom: 20px;
            border-radius: 8px;
            background: #fee2e2;
            color: #991b1b;
            font-size: 14px;
            text-align: center;
        }
    </style>
</head>

<body>

<div class="login-container">

    <div class="logo">
        G10 <span>Store</span>
    </div>

    <h1>Bem-vindo</h1>

    <p class="subtitulo">
        Entre na sua conta para continuar
    </p>

    <% if (request.getParameter("cadastro") != null) { %>
    <div class="mensagem">
        Cadastro realizado com sucesso! Faça seu login.
    </div>
    <% } %>

    <% if (request.getParameter("senhaAlterada") != null) { %>
    <div class="mensagem">
        Senha alterada com sucesso! Faça seu login.
    </div>
    <% } %>

    <form action="<%= request.getContextPath() %>/login" method="post">

        <div class="campo">

            <label for="email">
                E-mail
            </label>

            <input
                    type="email"
                    id="email"
                    name="email"
                    placeholder="Digite seu e-mail"
                    required>

        </div>

        <div class="campo">

            <label for="senha">
                Senha
            </label>

            <input
                    type="password"
                    id="senha"
                    name="senha"
                    placeholder="Digite sua senha"
                    required>

        </div>

        <div class="esqueci-senha">

            <a href="<%= request.getContextPath() %>/redefinirSenha.jsp">
                Esqueci minha senha
            </a>

        </div>

        <button type="submit">
            Entrar
        </button>

    </form>

    <div class="cadastro">

        Não possui uma conta?

        <a href="<%= request.getContextPath() %>/cadastro.jsp">
            Cadastre-se
        </a>

    </div>

</div>

</body>

</html>