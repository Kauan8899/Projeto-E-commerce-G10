<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloDaPagina" value="Pedido ${pedido.numero}"/>
<%@ include file="comum/topo.jspf" %>

<c:if test="${param.confirmado != null}">
    <div class="aviso aviso-sucesso">Pagamento aprovado! Seu pedido foi confirmado.</div>
</c:if>

<h1>Pedido <c:out value="${pedido.numero}"/></h1>
<p class="subtitulo">Feito em <c:out value="${Formatos.dataEHora(pedido.dataCriacao)}"/> · <c:out value="${pedido.status.descricao}"/></p>

<div class="duas-colunas">
    <div>
        <section class="cartao">
            <h2>Itens</h2>
            <table class="tabela">
                <thead><tr><th>Produto</th><th>SKU</th><th class="numero">Qtd.</th><th class="numero">Unitário</th><th class="numero">Subtotal</th></tr></thead>
                <tbody>
                <c:forEach var="item" items="${pedido.itens}">
                    <tr>
                        <td><c:out value="${item.nomeProduto}"/></td>
                        <td><c:out value="${item.skuProduto}"/></td>
                        <td class="numero"><c:out value="${item.quantidade.valor}"/></td>
                        <td class="numero"><c:out value="${item.precoUnitario.formatado()}"/></td>
                        <td class="numero"><c:out value="${item.subtotal().formatado()}"/></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </section>

        <section class="cartao secao">
            <h2>Entrega</h2>
            <c:set var="endereco" value="${pedido.enderecoEntrega}"/>
            <p><strong><c:out value="${endereco.destinatario}"/></strong></p>
            <p><c:out value="${endereco.resumo()}"/></p>
            <c:if test="${not empty pedido.observacoes}">
                <p class="secao"><strong>Observações:</strong> <c:out value="${pedido.observacoes}"/></p>
            </c:if>
        </section>
    </div>

    <aside class="cartao">
        <h2>Comprovante</h2>
        <c:set var="resumo" value="${pedido}"/>
        <%@ include file="comum/resumo-do-pedido.jspf" %>
        <dl class="dados secao">
            <dt>Forma</dt><dd><c:out value="${pedido.pagamento.forma.descricao}"/></dd>
            <dt>Situação</dt><dd><c:out value="${pedido.pagamento.status.descricao}"/></dd>
            <dt>Transação</dt><dd><c:out value="${pedido.pagamento.codigoTransacao}"/></dd>
            <dt>Chave PIX</dt><dd><c:out value="${pedido.pagamento.chavePix}"/></dd>
            <dt>Pago em</dt><dd><c:out value="${Formatos.dataEHora(pedido.pagamento.dataPagamento)}"/></dd>
        </dl>
        <p class="secao"><a href="<c:url value='/pedidos'/>">Voltar aos meus pedidos</a></p>
    </aside>
</div>

<%@ include file="comum/rodape.jspf" %>
