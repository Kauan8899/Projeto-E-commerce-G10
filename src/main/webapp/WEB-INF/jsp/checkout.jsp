<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloDaPagina" value="Checkout"/>
<%@ include file="comum/topo.jspf" %>

<h1>Checkout</h1>
<p class="subtitulo">Confira tudo antes de confirmar. O pagamento via PIX é simulado.</p>

<div class="duas-colunas">
    <div>
        <section class="cartao">
            <h2>Endereço de entrega</h2>
            <c:set var="endereco" value="${previa.enderecoEntrega}"/>
            <p><strong><c:out value="${endereco.destinatario}"/></strong> · <c:out value="${endereco.tipo.descricao}"/></p>
            <p><c:out value="${endereco.resumo()}"/></p>
            <c:if test="${not empty endereco.pontoDeReferencia}">
                <p class="descricao-frete">Referência: <c:out value="${endereco.pontoDeReferencia}"/></p>
            </c:if>
        </section>

        <section class="cartao secao">
            <h2>Itens</h2>
            <table class="tabela">
                <thead><tr><th>Produto</th><th class="numero">Qtd.</th><th class="numero">Unitário</th><th class="numero">Subtotal</th></tr></thead>
                <tbody>
                <c:forEach var="item" items="${previa.itens}">
                    <tr>
                        <td><c:out value="${item.nomeProduto}"/></td>
                        <td class="numero"><c:out value="${item.quantidade.valor}"/></td>
                        <td class="numero"><c:out value="${item.precoUnitario.formatado()}"/></td>
                        <td class="numero"><c:out value="${item.subtotal().formatado()}"/></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </section>
    </div>

    <aside class="cartao">
        <h2>Pagamento via PIX</h2>
        <c:set var="resumo" value="${previa}"/>
        <%@ include file="comum/resumo-do-pedido.jspf" %>
        <p class="secao descricao-frete">Chave PIX da loja: <strong><c:out value="${chavePix}"/></strong></p>
        <form class="formulario secao" action="<c:url value='/checkout'/>" method="post">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
            <div class="campo">
                <label for="observacoes">Observações (opcional)</label>
                <textarea id="observacoes" name="observacoes" rows="3" maxlength="500"></textarea>
            </div>
            <button type="submit" class="botao botao-largo">Confirmar pagamento e finalizar</button>
        </form>
        <p class="secao"><a href="<c:url value='/carrinho'/>">Voltar ao carrinho</a></p>
    </aside>
</div>

<%@ include file="comum/rodape.jspf" %>
