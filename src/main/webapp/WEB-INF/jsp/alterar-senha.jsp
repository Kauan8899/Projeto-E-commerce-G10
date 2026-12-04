<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloDaPagina" value="Alterar senha"/>
<%@ include file="comum/topo.jspf" %>

<section class="cartao estreito">
    <h1>Alterar senha</h1>
    <p class="subtitulo">A nova senha deve ter de 8 a 72 caracteres.</p>
    <c:if test="${param.alterada != null}">
        <div class="aviso aviso-sucesso">Senha alterada com sucesso.</div>
    </c:if>

    <form class="formulario" action="<c:url value='/conta/senha'/>" method="post">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
        <div class="campo">
            <label for="senhaAtual">Senha atual</label>
            <input id="senhaAtual" name="senhaAtual" type="password" autocomplete="current-password" required>
        </div>
        <div class="campo">
            <label for="novaSenha">Nova senha</label>
            <input id="novaSenha" name="novaSenha" type="password" minlength="8" maxlength="72" autocomplete="new-password" required>
        </div>
        <div class="campo">
            <label for="confirmacao">Confirme a nova senha</label>
            <input id="confirmacao" name="confirmacao" type="password" minlength="8" maxlength="72" autocomplete="new-password" required>
        </div>
        <button type="submit" class="botao botao-largo">Salvar nova senha</button>
    </form>
</section>

<%@ include file="comum/rodape.jspf" %>
