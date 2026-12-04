<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloDaPagina" value="Catálogo"/>
<%@ include file="comum/topo.jspf" %>

<h1>Produtos</h1>
<p class="subtitulo">
    <c:choose>
        <c:when test="${not empty busca}">
            <c:out value="${pagina.totalDeItens}"/> resultado(s) para “<c:out value="${busca}"/>”.
            <a href="<c:url value='/'/>">Limpar busca</a>
        </c:when>
        <c:otherwise>Periféricos, áudio, monitores e mais. Pagamento via PIX com 5% de desconto.</c:otherwise>
    </c:choose>
</p>

<c:choose>
    <c:when test="${empty pagina.itens}">
        <div class="cartao vazio">Nenhum produto encontrado.</div>
    </c:when>
    <c:otherwise>
        <section class="produtos">
            <c:forEach var="produto" items="${pagina.itens}">
                <article class="produto">
                    <div class="produto-imagem">
                        <c:if test="${not empty produto.imagem}">
                            <img src="<c:url value='/imagens/produtos/${produto.imagem}'/>" alt="<c:out value='${produto.nome}'/>">
                        </c:if>
                    </div>
                    <span class="produto-marca"><c:out value="${produto.marca} · ${produto.modelo}"/></span>
                    <h2><c:out value="${produto.nome}"/></h2>
                    <p class="descricao"><c:out value="${produto.descricao}"/></p>
                    <p class="detalhes">
                        <c:out value="${produto.categoria.descricao}"/> · Garantia de <c:out value="${produto.garantiaEmMeses}"/> meses
                    </p>
                    <c:if test="${produto.emPromocao()}">
                        <span class="preco-antigo"><c:out value="${produto.preco.formatado()}"/></span>
                    </c:if>
                    <p class="preco"><c:out value="${produto.precoDeVenda().formatado()}"/></p>
                    <div>
                        <c:if test="${produto.emPromocao()}"><span class="selo selo-promocao">Promoção</span></c:if>
                        <c:choose>
                            <c:when test="${produto.estoque.situacao == 'ESGOTADO'}">
                                <span class="selo selo-esgotado">Esgotado</span>
                            </c:when>
                            <c:when test="${produto.estoque.situacao == 'BAIXO'}">
                                <span class="selo selo-baixo">Últimas <c:out value="${produto.estoque.quantidadeParaVenda()}"/> unidades</span>
                            </c:when>
                            <c:otherwise>
                                <span class="selo selo-normal">Em estoque</span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <form action="<c:url value='/carrinho/adicionar'/>" method="post">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                        <input type="hidden" name="produtoId" value="<c:out value='${produto.id}'/>">
                        <button type="submit" class="botao botao-largo"
                                <c:if test="${produto.estoque.situacao == 'ESGOTADO'}">disabled</c:if>>
                            Adicionar ao carrinho
                        </button>
                    </form>
                </article>
            </c:forEach>
        </section>

        <c:if test="${pagina.totalDePaginas() > 1}">
            <nav class="paginacao" aria-label="Paginação">
                <c:if test="${pagina.numero > 0}">
                    <c:url var="anterior" value="/"><c:param name="busca" value="${busca}"/><c:param name="pagina" value="${pagina.numero - 1}"/></c:url>
                    <a class="botao botao-secundario" href="${anterior}">Anterior</a>
                </c:if>
                <span>Página <c:out value="${pagina.numero + 1}"/> de <c:out value="${pagina.totalDePaginas()}"/></span>
                <c:if test="${pagina.numero + 1 < pagina.totalDePaginas()}">
                    <c:url var="proxima" value="/"><c:param name="busca" value="${busca}"/><c:param name="pagina" value="${pagina.numero + 1}"/></c:url>
                    <a class="botao botao-secundario" href="${proxima}">Próxima</a>
                </c:if>
            </nav>
        </c:if>
    </c:otherwise>
</c:choose>

<%@ include file="comum/rodape.jspf" %>
