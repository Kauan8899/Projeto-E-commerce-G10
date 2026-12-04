<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloDaPagina" value="Criar conta"/>
<%@ include file="comum/topo.jspf" %>

<section class="cartao medio">
    <h1>Criar conta</h1>
    <p class="subtitulo">É preciso ter 18 anos ou mais. A senha deve ter de 8 a 72 caracteres.</p>

    <form class="formulario" action="<c:url value='/cadastro'/>" method="post">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">

        <fieldset>
            <legend>Dados pessoais</legend>
            <div class="grade-formulario">
                <div class="campo">
                    <label for="nome">Nome completo</label>
                    <input id="nome" name="nome" value="<c:out value='${formulario.nome}'/>" maxlength="120" required>
                </div>
                <div class="campo">
                    <label for="cpf">CPF</label>
                    <input id="cpf" name="cpf" value="<c:out value='${formulario.cpf}'/>" placeholder="000.000.000-00" required>
                </div>
                <div class="campo">
                    <label for="dataNascimento">Data de nascimento</label>
                    <input id="dataNascimento" name="dataNascimento" type="date" value="<c:out value='${formulario.dataNascimento}'/>" required>
                </div>
                <div class="campo">
                    <label for="telefone">Telefone</label>
                    <input id="telefone" name="telefone" type="tel" value="<c:out value='${formulario.telefone}'/>" placeholder="(11) 99999-9999" required>
                </div>
                <div class="campo">
                    <label for="email">E-mail</label>
                    <input id="email" name="email" type="email" value="<c:out value='${formulario.email}'/>" autocomplete="email" required>
                </div>
            </div>
            <label class="opcao secao">
                <input type="checkbox" name="aceitaComunicacoes" value="true" <c:if test="${formulario.aceitaComunicacoes}">checked</c:if>>
                Quero receber ofertas por e-mail
            </label>
        </fieldset>

        <fieldset>
            <legend>Senha</legend>
            <div class="grade-formulario">
                <div class="campo">
                    <label for="senha">Senha</label>
                    <input id="senha" name="senha" type="password" minlength="8" maxlength="72" autocomplete="new-password" required>
                </div>
                <div class="campo">
                    <label for="confirmacaoDaSenha">Confirme a senha</label>
                    <input id="confirmacaoDaSenha" name="confirmacaoDaSenha" type="password" minlength="8" maxlength="72" autocomplete="new-password" required>
                </div>
            </div>
        </fieldset>

        <fieldset>
            <legend>Endereço de entrega</legend>
            <div class="grade-formulario">
                <div class="campo">
                    <label for="destinatario">Destinatário</label>
                    <input id="destinatario" name="destinatario" value="<c:out value='${formulario.destinatario}'/>" required>
                </div>
                <div class="campo">
                    <label for="cep">CEP</label>
                    <input id="cep" name="cep" value="<c:out value='${formulario.cep}'/>" placeholder="00000-000" required>
                </div>
                <div class="campo">
                    <label for="logradouro">Logradouro</label>
                    <input id="logradouro" name="logradouro" value="<c:out value='${formulario.logradouro}'/>" required>
                </div>
                <div class="campo">
                    <label for="numero">Número</label>
                    <input id="numero" name="numero" value="<c:out value='${formulario.numero}'/>" required>
                </div>
                <div class="campo">
                    <label for="complemento">Complemento</label>
                    <input id="complemento" name="complemento" value="<c:out value='${formulario.complemento}'/>">
                </div>
                <div class="campo">
                    <label for="bairro">Bairro</label>
                    <input id="bairro" name="bairro" value="<c:out value='${formulario.bairro}'/>" required>
                </div>
                <div class="campo">
                    <label for="cidade">Cidade</label>
                    <input id="cidade" name="cidade" value="<c:out value='${formulario.cidade}'/>" required>
                </div>
                <div class="campo">
                    <label for="uf">UF</label>
                    <input id="uf" name="uf" value="<c:out value='${formulario.uf}'/>" maxlength="2" placeholder="SP" required>
                </div>
                <div class="campo">
                    <label for="pontoDeReferencia">Ponto de referência</label>
                    <input id="pontoDeReferencia" name="pontoDeReferencia" value="<c:out value='${formulario.pontoDeReferencia}'/>">
                </div>
                <div class="campo">
                    <label for="tipoDeEndereco">Tipo</label>
                    <select id="tipoDeEndereco" name="tipoDeEndereco">
                        <c:forEach var="tipo" items="${tiposDeEndereco}">
                            <option value="${tipo}" <c:if test="${formulario.tipoDeEndereco == tipo}">selected</c:if>><c:out value="${tipo.descricao}"/></option>
                        </c:forEach>
                    </select>
                </div>
            </div>
        </fieldset>

        <button type="submit" class="botao botao-largo">Criar conta</button>
    </form>
    <p class="secao">Já tem conta? <a href="<c:url value='/entrar'/>">Entrar</a>.</p>
</section>

<%@ include file="comum/rodape.jspf" %>
