<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloDaPagina" value="Carrinho"/>
<%@ include file="comum/topo.jspf" %>

<h1>Carrinho</h1>
<p class="subtitulo">Escolha a entrega e os adicionais: o frete é recalculado a cada escolha.</p>

<c:choose>
    <c:when test="${carrinho.estaVazio()}">
        <div class="cartao vazio">
            <p>Seu carrinho está vazio.</p>
            <p class="secao"><a class="botao" href="<c:url value='/'/>">Ver produtos</a></p>
        </div>
    </c:when>
    <c:otherwise>
        <div class="duas-colunas">
            <div>
                <section class="cartao">
                    <table class="tabela">
                        <thead>
                        <tr><th>Produto</th><th class="numero">Preço</th><th>Quantidade</th><th class="numero">Subtotal</th><th></th></tr>
                        </thead>
                        <tbody>
                        <c:forEach var="item" items="${carrinho.itens}">
                            <tr>
                                <td><strong><c:out value="${item.produto.nome}"/></strong><br>
                                    <small class="produto-marca"><c:out value="${item.produto.marca} · ${item.produto.sku}"/></small></td>
                                <td class="numero"><c:out value="${item.produto.precoDeVenda().formatado()}"/></td>
                                <td>
                                    <form class="quantidade" action="<c:url value='/carrinho/alterar'/>" method="post">
                                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                        <input type="hidden" name="produtoId" value="<c:out value='${item.produto.id}'/>">
                                        <input type="number" name="quantidade" min="0" value="${item.quantidade.valor}" aria-label="Quantidade">
                                        <button type="submit" class="botao botao-secundario">Atualizar</button>
                                    </form>
                                </td>
                                <td class="numero"><c:out value="${item.subtotal().formatado()}"/></td>
                                <td>
                                    <form action="<c:url value='/carrinho/remover'/>" method="post">
                                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                        <input type="hidden" name="produtoId" value="<c:out value='${item.produto.id}'/>">
                                        <button type="submit" class="botao-perigo">Remover</button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </section>

                <section class="cartao secao">
                    <h2>Entrega</h2>
                    <form class="formulario" action="<c:url value='/carrinho/entrega'/>" method="post">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                        <fieldset>
                            <legend>Modalidade</legend>
                            <c:forEach var="modalidade" items="${modalidades}">
                                <label class="opcao">
                                    <input type="radio" name="modalidade" value="${modalidade}" <c:if test="${entrega.modalidade == modalidade}">checked</c:if>>
                                    <c:out value="${modalidade.descricao}"/> (<c:out value="${modalidade.prazoEmDias}"/> dias)
                                </label>
                            </c:forEach>
                        </fieldset>
                        <fieldset>
                            <legend>Adicionais</legend>
                            <c:forEach var="adicional" items="${adicionais}">
                                <label class="opcao">
                                    <input type="checkbox" name="adicionais" value="${adicional}" <c:if test="${entrega.possui(adicional)}">checked</c:if>>
                                    <c:out value="${adicional.descricao}"/> (+ <c:out value="${adicional.valorAdicional.formatado()}"/>)
                                </label>
                            </c:forEach>
                        </fieldset>
                        <button type="submit" class="botao botao-secundario">Recalcular frete</button>
                    </form>
                </section>
            </div>

            <aside class="cartao">
                <h2>Resumo</h2>
                <c:set var="resumo" value="${previa}"/>
                <%@ include file="comum/resumo-do-pedido.jspf" %>
                <p class="secao"><a class="botao botao-largo" href="<c:url value='/checkout'/>">Ir para o checkout</a></p>
            </aside>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="comum/rodape.jspf" %>
