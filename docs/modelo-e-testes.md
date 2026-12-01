# Como demonstrar a M2

## Do clique ao histórico

Entre como cliente, adicione produtos, escolha entrega e seguros e confirme o PIX simulado. Abra **Meus pedidos** no catálogo. Depois de sair e entrar novamente com a mesma conta, o histórico é lido do MySQL. Cada conta vê seus próprios pedidos. Compras feitas antes da migração só tinham comprovante em sessão e não têm histórico a importar.

| Relação | Representação | Operação que a exercita |
|---|---|---|
| Cliente 1:N Pedido | pedido.cliente_id referencia cliente.id. Pedido contém o Cliente. | PedidoDAO identifica o comprador pelo e-mail autenticado e consulta seus pedidos por JOIN. |
| Pedido 1:N Item | pedido_item tem chave (pedido_numero, linha). Pedido contém uma lista imutável de Item. | O checkout grava uma linha por produto. O histórico apresenta o nome, a quantidade e o preço da venda. |
| Pedido 1:1 Pagamento | pagamento.pedido_numero é simultaneamente chave primária e estrangeira. Pedido contém um Pagamento. | A chave impede um segundo pagamento. A transação só confirma o pedido após gravar o pagamento. O histórico mostra a forma e o valor pagos. |
| Produto e estoque | produto.estoque é o saldo disponível. Cada Item contém um Estoque com a quantidade vendida e o saldo registrado após a baixa. | O UPDATE testa preço e disponibilidade. A saída permite calcular o saldo anterior. A FK opcional para produto usa ON DELETE SET NULL e o item conserva o nome e preço históricos. |

### Os dez atributos persistidos de Pedido

| Coluna | Para que serve |
|---|---|
| numero | Identificador público mostrado no comprovante e histórico |
| checkout_id | Identificador único da tentativa de confirmação, que impede outra baixa com a mesma chave |
| cliente_id | Vínculo com a conta que fez a compra |
| emissao | Data usada para exibir e ordenar o histórico |
| subtotal | Soma dos produtos no momento da venda |
| embalagem | Tipo escolhido pelo comprador |
| taxa_embalagem | Valor cobrado pela embalagem naquele pedido |
| descricao_entrega | Modalidade e coberturas contratadas |
| valor_entrega | Soma do frete base e dos seguros |
| total | Valor final confirmado |

No Java, o record Pedido representa os dez dados do cabeçalho e agrega o pagamento e os itens. O comprovante da sessão discrimina o valor de cada seguro. O histórico persistente mostra as coberturas contratadas e o valor conjunto da entrega.

## Testes como na Aula 13

No projeto academiaBoaForma, AlunoServiceTest isola a dependência do serviço com Mockito e AlunoRepositoryTest exercita consultas com dados de teste. O G10 aplica as duas técnicas a Java, Servlets e JDBC. Antes, uma lista de Runnable alimentava um único método dinâmico. Agora cada cenário é um método JUnit 5 com @Test, @DisplayName e três passos comentados. **Arrange** prepara os dados, **Act** executa a operação real e **Assert** verifica seu efeito.

| Classe | Casos | O que mostrar |
|---|---:|---|
| FreteTest | 9 | Oito combinações e uma entrega substituta que comprova a delegação do Decorator |
| EmbalagemTest | 2 | A fábrica produz embalagem padrão ou presente, com taxa por pedido |
| ComprovanteTest | 2 | O Builder conserva os dados confirmados e rejeita compra vazia |
| ComandoCarrinhoTest | 7 | Adicionar, agrupar, atualizar, remover e rejeitar quantidades inválidas |
| SegurancaTest | 4 | Verificação de senha, sais distintos, hash inválido e escape HTML |
| CompraServiceTest | 3 | @BeforeEach abre os mocks, @Mock representa RegistroPedidos e @InjectMocks monta o serviço. verify confirma a gravação ou a ausência dela. Uma falha JDBC é propagada. |
| PedidoDAOTest | 6 | H2 em memória com a migração real, integridade, isolamento por cliente, exclusão de produto e rollback. No caso de conexão indisponível, when simula a falha de abertura e verify confirma a tentativa. |

Execute `mvn clean verify` na pasta G10. O JUnit cria um banco H2 distinto para cada método de PedidoDAOTest, usa JDBC real e fecha o banco ao fim. No IntelliJ, clique com o botão direito em src/test/java e execute os testes. Veja os resultados em target/surefire-reports.

A verificação HTTP em scripts/verificar_fluxo.py atravessa JSP, sessão, Servlet, DAO e MySQL. Use somente uma instância dedicada de demonstração com as três tabelas novas. O script exercita o catálogo REST, o acesso autenticado, os valores do recibo, o histórico de dois clientes e a disputa pelo estoque.
