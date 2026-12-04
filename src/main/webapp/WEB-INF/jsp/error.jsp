<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloDaPagina" value="Erro"/>
<%@ include file="comum/topo.jspf" %>

<section class="cartao estreito vazio">
    <h1><c:out value="${empty status ? 'Ops!' : status}"/></h1>
    <p class="secao">
        <c:choose>
            <c:when test="${not empty mensagem}"><c:out value="${mensagem}"/></c:when>
            <c:when test="${status == 403}">Você não tem permissão para fazer isso, ou o formulário expirou. Recarregue a página e tente de novo.</c:when>
            <c:when test="${status == 404}">A página que você procura não existe.</c:when>
            <c:otherwise>Algo deu errado do nosso lado. Tente novamente em instantes.</c:otherwise>
        </c:choose>
    </p>
    <p class="secao"><a class="botao" href="<c:url value='/'/>">Voltar ao catálogo</a></p>
</section>

<%@ include file="comum/rodape.jspf" %>
