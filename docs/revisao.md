# Revisão da primeira versão

O ZIP continha sete Servlets, dois DAOs, quatro classes de modelo, Main de teste manual, oito JSPs, dez imagens de produtos, dois descritores web em caminhos diferentes, documentação Swagger e dois diagramas PDF. A pasta out repetia fontes de apresentação e classes compiladas. A configuração do IntelliJ apontava para arquivos do computador do grupo. A documentação e a implementação divergiam sobre rotas e comprovante.

| Área | Evidência no original | Alteração na entrega |
|---|---|---|
| MVC e DAO | Controllers encaminhavam para JSPs; DAOs já usavam parâmetros JDBC | Estrutura mantida, JSPs sob WEB-INF, recursos JDBC fechados por try-with-resources |
| Catálogo | ProdutoDAO tinha busca por nome; ProdutoController sempre listava tudo | Pesquisa conectada ao formulário; JSON público e escrita administrativa |
| Carrinho | Lista em sessão e um Servlet com três blocos de ação | Comandos reais, linhas imutáveis e troca da lista por operação |
| Checkout | Conferência e baixas em conexões distintas; resultado de UPDATE ignorado | Transação única, atualização condicionada ao estoque e ao preço exibido, rollback em falha |
| Comprovante | Página em construção, total em double | Recibo com itens, modalidade de entrega, seguros, embalagem e número; impressão pelo navegador; dinheiro em BigDecimal |
| Autenticação | Login redirecionava sem marcar a sessão; senha comparada em SQL e escrita no console | Sessão renovada no login, filtro, logout e hash por conta |
| Redefinição | Apenas o e-mail permitia alterar a senha | Alteração autenticada com senha atual. Recuperação por e-mail exigiria envio de token de uso único |
| HTML | Busca e dados de produto interpolados diretamente nas JSPs | Escape de texto e atributos; proteção CSRF nos formulários |
| Credenciais | Conexão e Main de demonstração continham valores fixos | Configuração por ambiente; Main e histórico do ZIP excluídos da distribuição |
| Documentação | OpenAPI descrevia navegação HTML e os diagramas registravam o fluxo anterior | Contrato da API separado das rotas web; diagramas e roteiro de demonstração atualizados |
| Engenharia | Sem suíte automatizada ou build reprodutível no ZIP | Maven WAR, casos unitários, roteiro HTTP, Docker e workflow |

O código original não trazia a interface de frete, decoradores, fábrica por sobrescrita, construtor incremental de comprovante ou objetos de comando. Esses comportamentos estão localizados em `compra`. A sessão segue sendo a unidade de trabalho do carrinho, como no original. O pedido, suas linhas, o pagamento e a baixa agora são gravados juntos. A chave de checkout também é única no banco. O histórico pode ser consultado depois de uma nova autenticação.
