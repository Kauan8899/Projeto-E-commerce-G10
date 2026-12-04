<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloDaPagina" value="Meus pedidos"/>
<%@ include file="comum/topo.jspf" %>

<h1>Meus pedidos</h1>
<p class="subtitulo">Do mais recente para o mais antigo.</p>

<c:choose>
    <c:when test="${empty pedidos}">
        <div class="cartao vazio">Você ainda não fez nenhum pedido.</div>
    </c:when>
    <c:otherwise>
        <section class="cartao">
            <table class="tabela">
                <thead>
                <tr><th>Número</th><th>Data</th><th>Status</th><th>Entrega</th><th class="numero">Total</th><th></th></tr>
                </thead>
                <tbody>
                <c:forEach var="pedido" items="${pedidos}">
                    <tr>
                        <td><strong><c:out value="${pedido.numero}"/></strong></td>
                        <td><c:out value="${Formatos.dataEHora(pedido.dataCriacao)}"/></td>
                        <td><c:out value="${pedido.status.descricao}"/></td>
                        <td>Previsão <c:out value="${Formatos.data(pedido.dataPrevistaDeEntrega())}"/></td>
                        <td class="numero"><c:out value="${pedido.total.formatado()}"/></td>
                        <td><a href="<c:url value='/pedidos/${pedido.id}'/>">Ver comprovante</a></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </section>
    </c:otherwise>
</c:choose>

<%@ include file="comum/rodape.jspf" %>
