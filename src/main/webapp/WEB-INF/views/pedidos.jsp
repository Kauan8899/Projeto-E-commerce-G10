<%@ page contentType="text/html;charset=UTF-8" import="Model.Pedido,seguranca.Html,java.util.List,java.util.Locale,java.text.NumberFormat,java.time.ZoneId,java.time.format.DateTimeFormatter" %>
<%
    List<Pedido> pedidos = (List<Pedido>) request.getAttribute("pedidos");
    NumberFormat moeda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));
    DateTimeFormatter data = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.of("America/Sao_Paulo"));
%>
<!doctype html><html lang="pt-BR"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Meus pedidos | G10 Store</title>
<style>body{font:16px system-ui;max-width:54rem;margin:2rem auto;padding:0 1rem;color:#18242f}article{border-top:1px solid #bbb;padding:1rem 0}h2{font-size:1.1rem}</style></head><body>
<a href="<%=request.getContextPath()%>/produtos">Voltar ao catálogo</a><h1>Meus pedidos</h1>
<% if (pedidos.isEmpty()) { %><p>Você ainda não tem pedidos registrados.</p><% } %>
<% for (Pedido pedido : pedidos) { %>
<article><h2>Pedido <%=pedido.numero()%></h2><p><%=data.format(pedido.emissao())%> · <%=Html.escapar(pedido.pagamento().forma())%></p>
<ul><% for (Pedido.Item item : pedido.itens()) { %>
<li><%=item.estoque().quantidadeVendida()%> × <%=Html.escapar(item.nome())%> · <%=moeda.format(item.precoUnitario())%> por unidade</li>
<% } %></ul>
<p>Produtos · <%=moeda.format(pedido.subtotal())%><br>
Embalagem <%=Html.escapar(pedido.embalagem())%> · <%=moeda.format(pedido.taxaEmbalagem())%><br>
<%=Html.escapar(pedido.descricaoEntrega())%> · <%=moeda.format(pedido.valorEntrega())%></p>
<strong>Total pago · <%=moeda.format(pedido.pagamento().valor())%></strong></article>
<% } %></body></html>
