<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html lang="pt-br">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Cadastro | G10 Store</title>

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

        .cadastro-container {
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
            color: #1f2937;
            margin-bottom: 8px;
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

        .login {
            text-align: center;
            margin-top: 25px;
            font-size: 14px;
            color: #6b7280;
        }

        .login a {
            color: #2563eb;
            text-decoration: none;
            font-weight: bold;
        }

        .login a:hover {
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

<div class="cadastro-container">

    <div class="logo">
        G10 <span>Store</span>
    </div>

    <h1>Criar conta</h1>

    <p class="subtitulo">
        Preencha seus dados para realizar o cadastro
    </p>

    <% if (request.getParameter("erro") != null) { %>

    <div class="erro">
        Confira nome, e-mail e confirmação da senha (8 a 256 caracteres). Use um e-mail disponível.
    </div>

    <% } %>

    <form action="<%= request.getContextPath() %>/cadastro" method="post">
            <input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>">

        <div class="campo">

            <label for="nome">Nome</label>

            <input
                    type="text"
                    id="nome"
                    name="nome"
                    placeholder="Digite seu nome"
                    required>

        </div>

        <div class="campo">

            <label for="email">E-mail</label>

            <input
                    type="email"
                    id="email"
                    name="email"
                    placeholder="Digite seu e-mail"
                    required>

        </div>

        <div class="campo">

            <label for="senha">Senha</label>

            <input
                    type="password"
                    id="senha"
                    name="senha"
                    placeholder="Crie uma senha"
                    minlength="8" maxlength="256"
                    required>

        </div>

        <div class="campo">

            <label for="confirmarSenha">
                Confirmar senha
            </label>

            <input
                    type="password"
                    id="confirmarSenha"
                    name="confirmarSenha"
                    placeholder="Digite a senha novamente"
                    minlength="8" maxlength="256"
                    required>

        </div>

        <button type="submit">
            Criar conta
        </button>

    </form>

    <div class="login">

        Já possui uma conta?

        <a href="<%= request.getContextPath() %>/login.jsp">
            Entrar
        </a>

    </div>

</div>

</body>

</html>
