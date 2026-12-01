<%@ page contentType="text/html;charset=UTF-8" import="compra.Comprovante,Model.ItemCarrinho,seguranca.Html,java.text.NumberFormat,java.util.Locale" %>
<% Comprovante recibo = (Comprovante)session.getAttribute("recibo");
   NumberFormat moeda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")); %>
<!doctype html><html lang="pt-BR"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Comprovante | G10 Store</title><style>
body{font:16px system-ui;max-width:48rem;margin:3rem auto;padding:0 1rem;color:#18242f}
table{width:100%;border-collapse:collapse}td,th{text-align:left;padding:.65rem;border-bottom:1px solid #ccc}
@media print{nav{display:none}}</style></head><body>
<h1>G10 Store · Comprovante</h1><p>Pagamento PIX simulado · Uso acadêmico</p>
<p>Pedido <%=recibo.numero()%><br>Emitido em <%=java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(java.time.ZoneId.of("America/Sao_Paulo")).format(recibo.emissao())%> (Brasília)</p>
<table><thead><tr><th>Produto</th><th>Qtd.</th><th>Subtotal</th></tr></thead><tbody>
<% for (ItemCarrinho item : recibo.itens()) { %>
<tr><td><%=Html.escapar(item.produto().nome())%></td><td><%=item.quantidade()%></td><td><%=moeda.format(item.getSubtotal())%></td></tr>
<% } %></tbody></table>
<p>Produtos · <%=moeda.format(recibo.subtotal())%><br>Embalagem <%=recibo.embalagem().descricao()%> · <%=moeda.format(recibo.embalagem().valor())%></p>
<% for (compra.frete.Frete.Parcela parcela : recibo.parcelasFrete()) { %>
<p><%=parcela.descricao()%> · <%=moeda.format(parcela.valor())%></p>
<% } %>
<h2>Total · <%=moeda.format(recibo.total())%></h2>
<nav><button onclick="window.print()">Imprimir / Salvar em PDF</button> <a href="<%=request.getContextPath()%>/produtos">Voltar à loja</a></nav></body></html>
