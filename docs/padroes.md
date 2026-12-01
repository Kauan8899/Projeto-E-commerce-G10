# Onde os padrões entram na compra

Todos os caminhos Java partem de `src/main/java`. Comece com dois mouses de R$ 89,90 no carrinho. O subtotal é R$ 179,80. Com entrega expressa, os dois seguros e embalagem para presente, o total é R$ 214,80.

| Padrão | Arquivos | O que observar |
|---|---|---|
| MVC | Controller/ProdutoController.java, Model/Produto.java, WEB-INF/views/produtos.jsp | O Servlet recebe busca, o DAO consulta produtos e a JSP desenha a lista do atributo de requisição. |
| DAO | Dao/ClienteDAO.java, Dao/ProdutoDAO.java e Dao/PedidoDAO.java | CompraService pede a gravação do pedido uma vez. O SQL parametrizado, a conexão, o commit e o rollback ficam no DAO. |
| Command | compra/ComandoCarrinho.java e Controller/CarrinhoController.java | Adicionar, Atualizar e Remover guardam os parâmetros de uma intenção. O Servlet escolhe um objeto e invoca executar(itens). Cada comando devolve o novo estado. |
| Decorator | compra/frete/Frete.java, FreteDecorator.java, SeguroContraQuedas.java e SeguroContraRoubos.java | Cada seguro implementa Frete por herança, pede as parcelas ao frete recebido e acrescenta uma cobertura. Um seguro pode envolver outro. |
| Factory Method | compra/ModalidadeCheckout.java | O método preparar chama criarEmbalagem. As subclasses Padrao e Presente criam a embalagem com a descrição e a taxa correspondentes. |
| Builder | compra/Comprovante.java | O Builder inicia com os itens, recebe a embalagem e o frete e encerra em construir(). O comprovante guarda uma cópia dos itens e os valores apurados naquele instante. |

### Ligação com os exemplos do professor

Nas aulas 04 e 05, o DAO concentra o SQL e o controlador atende a requisição web. No G10, acompanhe PedidosController → PedidoDAO → pedidos.jsp. Na aula 06, o Builder permite construir por etapas, como o Builder interno do Comprovante. Na aula 07, o contrato de comando tem implementações para cada ação. Aqui, cada comando atua nos itens do carrinho. O Factory Method usa a criação por sobrescrita em Padrao e Presente. Na cafeteria da aula 12, um condimento pode envolver outra bebida decorada. No G10, qualquer seguro pode envolver o frete com outra cobertura.

### SOLID na prática

- **Inversão de dependência (aula 14).** CompraService usa a interface RegistroPedidos. O Servlet injeta PedidoDAO em produção e CompraServiceTest fornece um mock desse contrato. A regra de confirmação pode ser testada sem conexão JDBC.

- **Responsabilidade única.** As tarifas ficam em Tarifas.java. O DAO cuida da persistência.
- **Extensão e substituição.** Um novo seguro pode estender FreteDecorator e implementar cobertura(). O checkout aceita qualquer Frete.
- **Interfaces e dependências.** O decorador depende do contrato Frete. O teste de delegação fornece uma entrega de R$ 0,37 e verifica que as duas coberturas preservam esse valor.

### Object Calisthenics aplicada

As linhas do carrinho usam um objeto que reúne produto e quantidade. A quantidade inválida é rejeitada na construção. O preço em BigDecimal evita aritmética binária de ponto flutuante. List.copyOf protege os itens já usados no comprovante. Métodos curtos, regras com retorno antecipado e comandos independentes reduzem o aninhamento que existia no Servlet. A adoção é seletiva: acessores JavaBean foram preservados para as JSPs e a API precisa ramificar por método HTTP.

### Avaliação de outros padrões

Uma estratégia separada para pagamento só faria diferença com mais de um meio de pagamento. O projeto simula PIX. Um Singleton com Connection compartilhada confundiria transações de clientes diferentes. O DAO abre a conexão da operação e a fecha ao terminar. Nenhum framework participa do Decorator.
