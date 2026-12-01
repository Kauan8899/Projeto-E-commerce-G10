# G10 · Roteiro de apresentação em dupla

## 1. Kauan mostra o carrinho, o Command e o Decorator

**Abertura:** “Vamos acompanhar uma compra. Eu mostro como o carrinho recebe os comandos e como a loja calcula a entrega. Depois meu colega mostra a embalagem, o comprovante e os testes que conferem essas regras.”

No IntelliJ, abra **G10 → src → main → java**. A partir daqui, siga as pastas abaixo. Se sua IDE já abriu a pasta G10 como raiz, comece em **src**.

| Abra, nesta ordem | Aponte no código | Explique ao professor |
|---|---|---|
| compra → ComandoCarrinho.java | Linha 7 define o contrato. Linhas 10, 16 e 31 definem Remover, Atualizar e Adicionar. | “Command representa uma ação como objeto. Cada comando conhece sua regra. Adicionar um produto repetido agrupa as unidades e respeita o estoque.” |
| Controller → CarrinhoController.java | Linha 54 escolhe o comando e chama executar sobre os itens da sessão. Linha 70 trata remoção. Linhas 73–75 selecionam adicionar ou atualizar. | “O controlador recebe o clique e delega a operação. O comando devolve a nova lista do carrinho.” |
| compra → frete → SelecaoFrete.java | Linha 7 escolhe normal ou expresso. Linha 8 passa o frete atual ao seguro contra quedas. Linha 9 passa o resultado ao seguro contra roubos. | “Cada seguro é um Decorator. Quando marco os dois, o segundo recebe a entrega que já contém o primeiro.” |
| compra → frete → FreteDecorator.java | Linha 7 implementa Frete. Linha 8 guarda o frete recebido em base. Linha 17 copia as parcelas de base. Linha 18 acrescenta a cobertura. Linha 19 devolve a lista. | “O que caracteriza o padrão é o seguro poder ser usado como frete e consultar o frete que recebeu antes de acrescentar a própria cobrança.” |
| compra → frete → SeguroContraQuedas.java e SeguroContraRoubos.java | Em cada arquivo, linha 5 herda o comportamento comum e linha 11 fornece a descrição e a tarifa da cobertura. | “No frete expresso, são R$ 20 da entrega, R$ 3 de quedas e R$ 7 de roubos. Com os dois, a entrega custa R$ 30.” |

**Passagem de fala:** “Já escolhemos como o produto chega. Agora falta escolher a embalagem e conferir quanto a compra inteira vai custar.”

## 2. O colega mostra o Factory Method e o Builder

| Abra a partir de src → main → java | Aponte no código | Explique ao professor |
|---|---|---|
| compra → ModalidadeCheckout.java | Linha 8 declara criarEmbalagem. Linhas 15 e 21 começam as duas implementações. Controller → FinalizarCompraController.java, linha 25, seleciona a modalidade. | “Factory Method resolve qual embalagem criar. A modalidade padrão cria embalagem gratuita e a presente cria embalagem com taxa única de R$ 5, mesmo com dois produtos.” |
| compra → Comprovante.java | Linha 38 declara a classe interna Builder. Linha 43 copia os itens; 45 recebe a embalagem; 50 recebe o frete; 55 cria o comprovante. No construtor, linha 23 calcula o subtotal, 25 copia as parcelas e 27 soma produtos, embalagem e entrega. | “Builder monta o comprovante por etapas. A cópia preserva o que foi comprado depois que o carrinho é limpo. A JSP exibe o comprovante e o navegador permite imprimi-lo ou salvá-lo em PDF.” |
| compra → ModalidadeCheckout.java | Volte à linha 11. Leia a chamada encadeada da esquerda para a direita. | “Começo pelos itens, uso a fábrica para obter a embalagem, acrescento o frete e construo o comprovante.” |

**Conta para fazer à mão:** dois produtos de R$ 89,90 dão R$ 179,80. Com a entrega de R$ 30 e presente de R$ 5, o total esperado é **R$ 214,80**.

**Se perguntarem pelos nomes:** Builder é o padrão de construção do comprovante. O *build* é a compilação e o empacotamento pelo Maven. Factory Method e Command também são dois padrões distintos.

## 3. Demonstração dos testes

**Kauan abre G10 → src → test → java → estudo → FreteTest.java**, no método da linha 107. O colega explica cada etapa enquanto Kauan aponta.

- **Arrange — preparar**, linha 109. Selecionamos entrega expressa e os dois seguros. Isso fixa o cenário.
- **Act — agir**, linha 111. Chamamos montar, o método usado pela loja. Isso exercita a implementação real.
- **Assert — verificar**, linhas 113–115. Comparamos o preço com R$ 30 e verificamos as três descrições. Se o seguro contra roubos desaparecer, o valor passa a R$ 23 e o teste acusa a falha.

**Por que os três A?** São três etapas de um cenário. O preparo diz em quais condições a regra vale, a ação executa a regra, e a verificação compara o resultado com uma expectativa independente. Verificar apenas que o preço é positivo deixaria passar uma cobrança incorreta.

**Por que três formas de testar?** Uma conta de frete pode ser conferida com objetos Java. Para saber se o serviço **chama** a gravação ou reage a um erro, usamos Mockito, que simula essa dependência. Para provar que um pedido falho **desfaz** a primeira baixa de estoque, executamos SQL e lemos o saldo em H2, um banco isolado em memória. Cada técnica responde a uma pergunta diferente.

### O que fazem os 33 testes

Todos os arquivos abaixo ficam em **src → test → java → estudo**. Os números são as linhas de início dos métodos.

| Arquivo | Cenários e linhas | Por que testar aqui |
|---|---|---|
| FreteTest.java · 9 | Normal sem seguro (16), quedas (29), roubos (42), ambos (55). Expresso sem seguro (68), quedas (81), roubos (94), ambos (107). Frete fornecido pelo chamador (120). | Os oito primeiros conferem valor e parcelas. O último usa uma base de R$ 0,37: com os seguros espera R$ 10,37, mostrando que o decorador aproveita a base recebida. |
| EmbalagemTest.java · 2 | Padrão gratuita (17); presente para duas unidades (29). | Verifica o objeto produzido pela modalidade e o total. Detecta a cobrança indevida da taxa por produto. |
| ComprovanteTest.java · 2 | Valores e itens preservados ao limpar a lista original (17); rejeição do pedido vazio (35). | Exercita o Builder diretamente e confere se o recibo continua válido após a compra. |
| ComandoCarrinhoTest.java · 7 | Primeira unidade (17); agrupar repetido (28); rejeitar excesso (39); atualizar para zero remove (50); atualização inválida preserva a lista (61); remover ausente conserva as outras linhas (73); quantidade inválida (84). | Os comandos transformam uma lista em outra. Dá para conferir o estado anterior e o resultado sem sessão, navegador ou banco. |
| SegurancaTest.java · 4 | Senha correta e incorreta (12); sais distintos para senhas iguais (25); hash inválido (37); escape de caracteres HTML (48). | Exercita os métodos reais usados no login e nas páginas. |
| CompraServiceTest.java · 3 | Registra exatamente o recibo devolvido (34); compra vazia não chega à persistência (46); falha de gravação é propagada (59). | O mock representa o registro de pedidos. O serviço é real. Com verify conferimos se a chamada esperada aconteceu. |
| PedidoDAOTest.java · 6 | Histórico por cliente com itens, pagamento e estoque (60); rollback na segunda linha (81); chave repetida impede novo débito (96); pagamento único (109); histórico após excluir produto (121); falha de conexão (135). | Os cinco primeiros usam H2 e a migração SQL. No último, when simula falha na abertura da conexão e verify confirma a tentativa. |

**Segunda demonstração, se houver tempo:** abra PedidoDAOTest.java na linha 81. “O primeiro produto tem estoque. O segundo está esgotado. Depois da tentativa, consultamos o banco. O primeiro saldo continua em três e as três tabelas da compra continuam vazias.” Um teste que apenas esperasse a exceção deixaria escapar uma baixa parcial.

## 4. Como executar na frente do professor

1. **Para mostrar um cenário:** abra FreteTest.java, localize freteExpressoComAmbos na linha 107 e clique no triângulo verde ao lado do método → Run. Espere um teste aprovado na aba Run. Expanda o resultado para mostrar o nome do cenário definido em @DisplayName.
2. **Para mostrar toda a suíte no IntelliJ:** clique com o botão direito no pacote **estudo**, dentro de src/test/java, e escolha executar os testes do pacote. Espere **33 aprovados**.
3. **Para mostrar pelo Maven:** no terminal, entre na pasta **G10 que contém pom.xml**. Use um dos comandos abaixo. Sem mvn disponível no terminal, use a janela Maven do IntelliJ: em Lifecycle, execute test para a suíte, ou clean e depois verify para o build completo.

```powershell
# Somente o cenário demonstrado (as aspas funcionam no PowerShell)
mvn "-Dtest=FreteTest#freteExpressoComAmbos" test

# Toda a suíte
mvn test

# Limpa os artefatos anteriores, testa e gera o WAR
mvn clean verify
```

Na última execução registrada do build completo, o resultado foi **33 executados, zero falhas, zero erros, zero ignorados**, com **BUILD SUCCESS**. O Maven grava os relatórios em **target/surefire-reports** e o WAR em **target/g10.war**. Os testes JUnit podem ser apresentados com o Tomcat desligado. O script HTTP é uma demonstração separada que grava dados e exige banco isolado.

## 5. Fechamento e perguntas curtas

- **Onde entram Model, MVC e DAO?** Em src/main/java/Model, Pedido representa a compra. PedidosController atende à requisição, PedidoDAO lê o histórico e a JSP apresenta a lista. O SQL fica no DAO.
- **Onde estão as relações exigidas?** Um cliente tem vários pedidos; um pedido tem vários itens; o pagamento é único por pedido. A chave de pagamento também referencia o pedido. Mostrem “Meus pedidos” e, se solicitado, sql/03-pedidos.sql.
- **E se o usuário clicar duas vezes ou o estoque acabar?** A confirmação usa uma chave única. Pedido, pagamento e baixa de estoque participam da mesma transação.
- **Onde estão os diagramas?** Em G10 → docs → G10-classes.drawio e G10-sequencia.drawio.
- **Como foi usada a IA?** “Indicamos os exemplos da Aula 13 e os critérios do projeto. O Codex ajudou a implementar e executar os testes. Podemos mostrar a regra de negócio, o resultado esperado e qual erro cada cenário detectaria.”
