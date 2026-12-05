# Roteiro de apresentação (G10 · Padrões de Projeto · 5B ES)

Duração sugerida: 15 minutos de demonstração e 5 de perguntas. Antes de começar, deixe aberto:

1. A loja rodando com `docker compose up -d --build` em <http://localhost:8080>.
2. O IntelliJ com o projeto e o terminal na pasta do repositório.
3. O Swagger UI em <http://localhost:8080/swagger-ui.html>.
4. O relatório de cobertura (`target/site/jacoco/index.html`), gerado com `./mvnw verify`.

## 1. Visão geral (Nicollas, 2 min)

- O que a loja faz: catálogo, carrinho, entrega com adicionais, pagamento PIX simulado com 5% de desconto, histórico de pedidos e API REST.
- Mostrar a árvore de pacotes: `dominio` (sem framework), `aplicacao`, `infraestrutura`, `apresentacao`.
- Abrir o [diagrama de camadas](diagramas/classes-camadas.png): as setas apontam para o domínio (DIP).

## 2. Decorator (Kauan, 3 min)

- Abrir lado a lado a Cafeteria da aula e o [diagrama do Decorator](diagramas/classes-decorator.png):
  `Frete` (≈ `Bebida`), `FreteNormal` (≈ `Cafe`), `FreteDecorator` (≈ `CondimentoDecorator`), `SeguroContraQuedas` (≈ `Leite`).
- Destacar: referência `protected final Frete freteDecorado`, `getDescricao()` concatenando e `custo()` somando; nenhuma anotação do Spring no pacote.
- Rodar `DecoratorDeFreteTest` no IntelliJ.
- Na loja: adicionar um produto, escolher **Expressa + Seguro contra roubos + Embalagem para presente** e mostrar o frete virar R$ 32,00 com a descrição encadeada.

## 3. Factory Method, Command e Builder (Kauan, 3 min)

- Mostrar o [diagrama do Factory Method](diagramas/classes-factory-method.png): `FabricaDeFrete.criarFrete` é `final` e chama o método fábrica `criarFreteBase()`; cada modalidade tem a sua fábrica (`ModalidadeDeEntrega.fabrica()`), sem `if`/`switch`.
- Command: botões do carrinho → `AdicionarAoCarrinho`, `AlterarQuantidadeNoCarrinho`, `RemoverDoCarrinho`, executados pelo `ServicoDeCarrinho` (Invoker).
- Builder: `ConstrutorDePedido` monta o pedido com desconto, frete, prazo e pagamento.

## 4. SOLID e Calistenia de Objetos (Nicollas, 2 min)

- S: um serviço por caso de uso; controllers só traduzem HTTP.
- O: novo adicional = nova classe decorator + uma linha no enum, sem alterar as existentes.
- L: qualquer `Frete` decorado substitui o frete base.
- I: portas pequenas (`RepositorioDeProdutos`, `CodificadorDeSenhas`).
- D: serviços dependem das interfaces; os adaptadores do MongoDB e do BCrypt são injetados.
- Calistenia: `Dinheiro`, `Quantidade`, `Email`, `Cpf`, `Telefone`; `Carrinho` como coleção de primeira classe; nenhum `else` no código.

## 5. MongoDB e relacionamentos (Nicollas, 2 min)

```bash
docker compose exec mongo mongosh -u g10 -p --authenticationDatabase admin g10_store
db.produtos.findOne({ sku: "MOU-001" })   // estoque embutido (1:1)
db.pedidos.findOne()                       // itens embutidos (1:n), pagamento (1:1), clienteId (n:1)
```

- Explicar a baixa de estoque atômica (update condicional) e a devolução quando algo falha.

## 6. Spring Security e API REST (Nicollas, 2 min)

- Tela: entrar, mostrar que `/pedidos` sem login redireciona para `/entrar`.
- Swagger: `GET /api/v1/produtos` sem login (200); `POST /api/v1/produtos` sem login (401), como cliente (403) e como administrador (201 + `Location`).

## 7. Testes (Kauan, 1 min)

- `./mvnw verify`: todos os testes passam e o JaCoCo exige 100% de linhas e ramificações; abaixo disso, o build falha.
- Abrir o relatório e mostrar 100%.

## Perguntas prováveis

| Pergunta | Resposta curta |
|---|---|
| Por que o Decorator não usa Spring? | O critério pede "sem framework": o pacote `dominio/entrega` só usa Java puro. O Spring entra nas camadas de fora. |
| Qual a diferença entre o Decorator e herança? | Com herança seriam 2 modalidades × 8 combinações de adicionais = 16 classes; com decorators são 3 classes que se combinam em tempo de execução. |
| Onde está o método fábrica? | `FabricaDeFrete.criarFreteBase()`, abstrato, implementado em `FabricaDeFreteNormal` e `FabricaDeFreteExpresso`. |
| Por que o endereço é copiado no pedido? | O pedido guarda o endereço do momento da compra; se o cliente mudar de endereço depois, o histórico continua correto. |
| E se duas pessoas comprarem a última unidade ao mesmo tempo? | A baixa é um `updateFirst` que só grava se o estoque ainda for o lido; a segunda compra recebe "o estoque mudou" e nada é cobrado. |
| Como as senhas são guardadas? | Hash BCrypt com o prefixo `{bcrypt}`; a senha aberta nunca é gravada nem devolvida pela API. |
| Por que records? | São imutáveis, sem setters, com `equals`/`hashCode` prontos; as regras ficam no construtor compacto. |
