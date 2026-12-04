<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloDaPagina" value="Entrar"/>
<%@ include file="comum/topo.jspf" %>

<section class="cartao estreito">
    <h1>Entrar</h1>
    <p class="subtitulo">Use o e-mail e a senha da sua conta.</p>

    <c:if test="${param.erro != null}">
        <div class="aviso aviso-erro" role="alert">E-mail ou senha incorretos.</div>
    </c:if>
    <c:if test="${param.saiu != null}">
        <div class="aviso aviso-info">Você saiu da sua conta.</div>
    </c:if>
    <c:if test="${param.cadastrado != null}">
        <div class="aviso aviso-sucesso">Conta criada! Agora é só entrar.</div>
    </c:if>

    <form class="formulario" action="<c:url value='/entrar'/>" method="post">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
        <div class="campo">
            <label for="email">E-mail</label>
            <input id="email" name="email" type="email" autocomplete="username" required autofocus>
        </div>
        <div class="campo">
            <label for="senha">Senha</label>
            <input id="senha" name="senha" type="password" autocomplete="current-password" required>
        </div>
        <button type="submit" class="botao botao-largo">Entrar</button>
    </form>
    <p class="secao">Ainda não tem conta? <a href="<c:url value='/cadastro'/>">Crie a sua</a>.</p>
</section>

<%@ include file="comum/rodape.jspf" %>
