# G10 Store · E-commerce com padrões de projeto

[![Build do G10](https://github.com/Kauan8899/Projeto-E-commerce-G10/actions/workflows/build.yml/badge.svg)](https://github.com/Kauan8899/Projeto-E-commerce-G10/actions/workflows/build.yml)

Loja virtual de periféricos feita para a disciplina de **Padrões de Projeto**. O cliente cria a conta, busca produtos,
monta o carrinho, escolhe a entrega e os adicionais (seguro e embalagem), paga via **PIX simulado com 5% de desconto**
e acompanha os pedidos. O catálogo também é mantido por uma **API REST** protegida.

| | |
|---|---|
| **Instituição** | Universidade de Mogi das Cruzes (UMC) |
| **Curso e turma** | Engenharia de Software · 5B |
| **Disciplina** | Padrões de Projeto · Prof. Pedro Toledo |
| **Grupo** | G10 |
| **Alunos** | Nicollas Carneiro Pessoa · Kauan Domingos |

## Sumário

1. [Funcionalidades](#funcionalidades)
2. [Tecnologias](#tecnologias)
3. [Arquitetura e pastas](#arquitetura-e-pastas)
4. [Padrões de projeto](#padrões-de-projeto)
5. [SOLID](#solid)
6. [Calistenia de Objetos](#calistenia-de-objetos)
7. [Entidades e atributos](#entidades-e-atributos)
8. [MongoDB e relacionamentos](#mongodb-e-relacionamentos)
9. [Spring Security](#spring-security)
10. [API REST](#api-rest)
11. [Diagramas](#diagramas)
12. [Testes e cobertura](#testes-e-cobertura)
13. [Como rodar com Docker](#como-rodar-com-docker)
14. [Como rodar sem Docker](#como-rodar-sem-docker)
15. [Integração contínua](#integração-contínua)
16. [Critérios de avaliação e onde estão atendidos](#critérios-de-avaliação-e-onde-estão-atendidos)

## Funcionalidades

- **Catálogo** com busca por nome, marca ou modelo, paginação, preço promocional riscado e aviso de "últimas unidades".
- **Conta**: cadastro com dados pessoais e endereço (CPF validado pelo dígito verificador, maior de 18 anos), login, troca de senha e logout.
- **Carrinho** guardado na sessão: adicionar, alterar quantidade e remover.
- **Entrega**: normal (R$ 10,00, 7 dias) ou expressa (R$ 20,00, 2 dias), com adicionais que se somam: seguro contra quedas (+R$ 3,00), seguro contra roubos (+R$ 7,00) e embalagem para presente (+R$ 5,00).
- **Checkout** com endereço, prazo, data prevista e chave PIX; o pagamento é aprovado na hora (simulação).
- **Pedidos**: histórico do cliente e comprovante com itens, valores, transação e endereço.
- **API REST** `/api/v1` para produtos, clientes e pedidos, documentada no Swagger UI.
- **Administrador** criado na primeira subida a partir de variáveis de ambiente; só ele altera o catálogo.

## Tecnologias

| Tecnologia | Para quê | Por quê |
|---|---|---|
| Java 17 | Linguagem | Versão LTS exigida no curso; usa `record` para entidades e objetos de valor imutáveis |
| Spring Boot 4.2 | Base da aplicação | Injeção de dependência, Tomcat embutido e configuração automática; a linha 3.x deixou de ter suporte em 2026 |
| Spring Web MVC + JSP/JSTL | Telas | Mantém as telas JSP do projeto, agora sem scriptlets (só EL e `<c:out>`, que escapa o HTML) |
| Spring Security 7 | Autenticação e autorização | Login por formulário, HTTP Basic na API, BCrypt, CSRF e cabeçalhos de segurança |
| MongoDB 8 + Spring Data MongoDB | Banco NoSQL | Documentos embutidos combinam com Pedido→Itens e Produto→Estoque; acesso por `MongoTemplate` nos adaptadores |
| Bean Validation | Validação da API | Campos obrigatórios conferidos antes de chegar ao domínio |
| springdoc-openapi | Documentação da API | Swagger UI gerado a partir dos controllers |
| JUnit 6, Mockito, AssertJ | Testes unitários | Domínio e serviços testados isoladamente, com dublês nas portas |
| Testcontainers | Testes de integração | Sobe um MongoDB real em Docker para testar os adaptadores, a segurança, a API e as telas |
| JaCoCo | Cobertura | O build **falha** se a cobertura de linhas ou de ramificações ficar abaixo de 100% |
| Maven Wrapper | Build | `./mvnw` baixa o Maven certo; não é preciso instalar nada além do JDK |
| Docker Compose | Execução | Sobe MongoDB (com usuário e senha) e a aplicação com um comando |
| GitHub Actions | Integração contínua | Roda os testes, publica a cobertura e testa a aplicação no ar a cada push |

## Arquitetura e pastas

O código segue camadas com **portas e adaptadores**: o domínio não conhece Spring nem MongoDB, e as dependências
apontam sempre para dentro (apresentação → aplicação → domínio ← infraestrutura).

```text
src/main/java/br/edu/umc/g10/loja/
├── AplicacaoLoja.java                 ponto de entrada do Spring Boot
├── dominio/                           regras de negócio em Java puro (sem framework)
│   ├── compartilhado/                 Dinheiro, Quantidade, Pagina, Regras e exceções de negócio
│   ├── cliente/                       Cliente, Endereco, Email, Cpf, Telefone, Papel, RepositorioDeClientes (porta)
│   ├── produto/                       Produto, Estoque, Categoria, SituacaoDoEstoque, RepositorioDeProdutos (porta)
│   ├── carrinho/                      Carrinho, ItemDoCarrinho e os comandos (Command)
│   ├── entrega/                       Frete e decorators (Decorator), fábricas de frete (Factory Method)
│   └── pedido/                        Pedido, ItemDoPedido, Pagamento, ConstrutorDePedido (Builder), RepositorioDePedidos (porta)
├── aplicacao/                         casos de uso: ServicoDeClientes, ServicoDeCatalogo, ServicoDeCarrinho,
│                                      ServicoDeCompra, ServicoDePedidos e a porta CodificadorDeSenhas
├── infraestrutura/
│   ├── configuracao/                  relógio da loja e documentação OpenAPI
│   ├── persistencia/                  adaptadores MongoDB, conversores, índices e dados iniciais
│   └── seguranca/                     Spring Security, UserDetailsService, BCrypt e respostas 401/403 da API
└── apresentacao/
    ├── api/                           controllers REST, DTOs (records) e tratamento de erros (ProblemDetail)
    └── web/                           controllers das telas, carrinho da sessão e formulários

src/main/webapp/
├── WEB-INF/jsp/                       telas JSP (JSTL/EL) e trechos comuns em comum/
├── css/loja.css                       estilo único das telas
└── imagens/produtos/                  fotos dos produtos de demonstração

src/test/java/...                      espelha os pacotes de main
docs/diagramas/                        diagramas de classes e de sequência (Mermaid)
docs/roteiro-de-apresentacao.md        roteiro da apresentação e perguntas prováveis
```

## Padrões de projeto

### Decorator (obrigatório, sem framework)

**O quê.** O frete é montado empilhando adicionais sobre uma entrega base. Cada adicional "embrulha" o frete
anterior, acrescenta a sua descrição e soma o seu valor.

**Por quê.** Com 2 modalidades e 3 adicionais combináveis, a herança exigiria 16 subclasses (2 × 2³). Com o
Decorator são 3 classes que se combinam em tempo de execução, e um adicional novo não altera nenhuma classe existente.

**Onde.** Pacote [`dominio/entrega`](src/main/java/br/edu/umc/g10/loja/dominio/entrega), só com Java puro, no
mesmo formato da Cafeteria mostrada em aula:

| Papel | Cafeteria (aula) | G10 Store |
|---|---|---|
| Component | `Bebida` | [`Frete`](src/main/java/br/edu/umc/g10/loja/dominio/entrega/Frete.java) |
| ConcreteComponent | `Cafe` | [`FreteNormal`](src/main/java/br/edu/umc/g10/loja/dominio/entrega/FreteNormal.java), [`FreteExpresso`](src/main/java/br/edu/umc/g10/loja/dominio/entrega/FreteExpresso.java) |
| Decorator | `CondimentoDecorator` | [`FreteDecorator`](src/main/java/br/edu/umc/g10/loja/dominio/entrega/FreteDecorator.java) |
| ConcreteDecorator | `Leite`, `Chocolate`… | [`SeguroContraQuedas`](src/main/java/br/edu/umc/g10/loja/dominio/entrega/SeguroContraQuedas.java), [`SeguroContraRoubos`](src/main/java/br/edu/umc/g10/loja/dominio/entrega/SeguroContraRoubos.java), [`EmbalagemParaPresente`](src/main/java/br/edu/umc/g10/loja/dominio/entrega/EmbalagemParaPresente.java) |

```java
public abstract class FreteDecorator implements Frete {
    protected final Frete freteDecorado;
    // ...
}

public class SeguroContraRoubos extends FreteDecorator {
    public String getDescricao() { return freteDecorado.getDescricao() + ", Seguro contra roubos"; }
    public Dinheiro custo()      { return freteDecorado.custo().somar(VALOR_ADICIONAL); }
}

Frete frete = new EmbalagemParaPresente(new SeguroContraRoubos(new FreteExpresso()));
frete.getDescricao(); // "Entrega expressa, Seguro contra roubos, Embalagem para presente"
frete.custo();        // R$ 32,00
```

A única diferença em relação à aula é o tipo do valor: `Dinheiro` (com `BigDecimal`) no lugar de `double`, para não
haver erro de arredondamento em dinheiro. Testes: [`DecoratorDeFreteTest`](src/test/java/br/edu/umc/g10/loja/dominio/entrega/DecoratorDeFreteTest.java).

### Factory Method (GoF)

**O quê.** [`FabricaDeFrete`](src/main/java/br/edu/umc/g10/loja/dominio/entrega/FabricaDeFrete.java) é o *Creator*:
o método `criarFrete(adicionais)` é `final`, chama o método fábrica `criarFreteBase()` e aplica os decorators.
[`FabricaDeFreteNormal`](src/main/java/br/edu/umc/g10/loja/dominio/entrega/FabricaDeFreteNormal.java) e
[`FabricaDeFreteExpresso`](src/main/java/br/edu/umc/g10/loja/dominio/entrega/FabricaDeFreteExpresso.java) são os
*ConcreteCreators*.

**Por quê.** Quem usa o frete não sabe qual classe concreta é criada. A
[`ModalidadeDeEntrega`](src/main/java/br/edu/umc/g10/loja/dominio/entrega/ModalidadeDeEntrega.java) escolhida pelo
cliente devolve a sua fábrica (`fabrica()`), então não há `if` nem `switch` de modalidade em lugar nenhum.

**Onde é usado.** [`SelecaoDeEntrega.montarFrete()`](src/main/java/br/edu/umc/g10/loja/dominio/entrega/SelecaoDeEntrega.java),
chamado pelo Builder do pedido. Testes: [`FabricaDeFreteTest`](src/test/java/br/edu/umc/g10/loja/dominio/entrega/FabricaDeFreteTest.java).

### Command

**O quê.** Cada ação do carrinho é um objeto que implementa
[`ComandoDoCarrinho`](src/main/java/br/edu/umc/g10/loja/dominio/carrinho/ComandoDoCarrinho.java):
`AdicionarAoCarrinho`, `AlterarQuantidadeNoCarrinho` e `RemoverDoCarrinho`. O
[`ServicoDeCarrinho`](src/main/java/br/edu/umc/g10/loja/aplicacao/ServicoDeCarrinho.java) é o *Invoker*.

**Por quê.** A regra de cada ação (produto inativo, estoque, quantidade zero remove) fica numa classe pequena, e o
mesmo comando serve às telas e à API (`montar` usa os comandos para montar o carrinho de um pedido da API).

### Builder

**O quê.** [`ConstrutorDePedido`](src/main/java/br/edu/umc/g10/loja/dominio/pedido/ConstrutorDePedido.java) monta o
[`Pedido`](src/main/java/br/edu/umc/g10/loja/dominio/pedido/Pedido.java) em passos (`paraOCliente`, `comItensDo`,
`comEntrega`, `comObservacoes`, `construir`).

**Por quê.** O pedido tem 16 campos com regras entre eles: subtotal, desconto PIX de 5%, frete do Decorator, prazo,
total, número, endereço copiado e pagamento. O Builder concentra esse cálculo e só entrega um pedido válido.

### Repository, portas e adaptadores

As interfaces `RepositorioDeClientes`, `RepositorioDeProdutos` e `RepositorioDePedidos` ficam no domínio; as
implementações com `MongoTemplate` ficam em [`infraestrutura/persistencia`](src/main/java/br/edu/umc/g10/loja/infraestrutura/persistencia).
O mesmo vale para `CodificadorDeSenhas` (aplicação) e `CodificadorDeSenhasBCrypt` (infraestrutura).

### Outros padrões usados

| Padrão | Onde | Para quê |
|---|---|---|
| MVC | `apresentacao/web` + `WEB-INF/jsp` | Controllers preparam o modelo; JSPs só exibem |
| DTO | `apresentacao/api/dto` | A API não expõe o domínio nem a senha; cada DTO converte para o domínio e de volta |
| Value Object | `Dinheiro`, `Quantidade`, `Email`, `Cpf`, `Telefone` | Valores que se validam sozinhos e não mudam |
| Post/Redirect/Get | Controllers das telas | Recarregar a página nunca reenvia um formulário |

**Por que não Singleton?** Os serviços já têm uma única instância gerenciada pelo Spring. Um Singleton do GoF
(construtor privado e `getInstance()`) impediria injetar dublês nos testes e esconderia as dependências.

## SOLID

| Princípio | Como foi aplicado | Exemplo |
|---|---|---|
| **S**: responsabilidade única | Um serviço por caso de uso; controllers só traduzem HTTP; cada DTO só converte dados | [`ServicoDeCompra`](src/main/java/br/edu/umc/g10/loja/aplicacao/ServicoDeCompra.java) só finaliza compras; [`PoliticaDeSenhas`](src/main/java/br/edu/umc/g10/loja/aplicacao/PoliticaDeSenhas.java) só valida senhas |
| **O**: aberto/fechado | Um adicional de entrega novo é uma classe decorator nova mais uma constante no enum; nada existente muda | [`AdicionalDeEntrega`](src/main/java/br/edu/umc/g10/loja/dominio/entrega/AdicionalDeEntrega.java) |
| **L**: substituição de Liskov | Qualquer `Frete`, decorado ou não, é usado no lugar do outro; qualquer fábrica substitui a `FabricaDeFrete` | `ConstrutorDePedido` só conhece `Frete` |
| **I**: segregação de interfaces | Portas pequenas, cada uma com o que o caso de uso precisa | [`CodificadorDeSenhas`](src/main/java/br/edu/umc/g10/loja/aplicacao/CodificadorDeSenhas.java) tem 2 métodos |
| **D**: inversão de dependência | Serviços dependem das interfaces do domínio; os adaptadores MongoDB e BCrypt são injetados pelo Spring | [diagrama de camadas](docs/diagramas/camadas.md) |

## Calistenia de Objetos

| Regra | Situação | Onde ver |
|---|---|---|
| 1. Um nível de indentação por método | Aplicada | Nenhum bloco aninhado: laços e condições viram métodos com nome (`ServicoDeCompra.darBaixa`, `Carrinho.posicaoDoProduto`) |
| 2. Não usar `else` | Aplicada: **nenhum `else`** em `src/main` | Retorno antecipado, por exemplo em `CheckoutController.exibir` |
| 3. Encapsular primitivos e Strings | Aplicada | `Dinheiro`, `Quantidade`, `Email`, `Cpf`, `Telefone` |
| 4. Coleções de primeira classe | Aplicada | [`Carrinho`](src/main/java/br/edu/umc/g10/loja/dominio/carrinho/Carrinho.java) é a única dona da lista de itens |
| 5. Um ponto por linha | Aplicada no domínio | Objetos pedem aos vizinhos diretos (`item.subtotal()`); as exceções são APIs fluentes (Builder, Spring Security) |
| 6. Não abreviar | Aplicada | Nomes completos em português: `quantidadeDisponivel`, `ServicoDeUsuariosAutenticados` |
| 7. Entidades pequenas | Aplicada | 94 das 99 classes têm até 80 linhas; a maior (conversores do MongoDB) tem 113 |
| 8. No máximo duas variáveis de instância | Adaptada | Conflita com a exigência de entidades com 10 atributos ou mais; os objetos de valor e os comandos respeitam a regra |
| 9. Sem getters e setters | Aplicada | Records imutáveis, sem setters; mudanças geram um novo objeto (`registrarAcesso`, `darBaixa`) |

## Entidades e atributos

Contagem de atributos de negócio, **sem** contar o `id` nem as chaves estrangeiras (`clienteId`, `produtoId`):

| Entidade | Atributos de negócio | Total |
|---|---|---|
| **Cliente** | nome, cpf, email, telefone, dataNascimento, senhaCriptografada, papel, ativo, aceitaComunicacoes, dataCadastro, dataUltimoAcesso, endereco | 12 |
| **Endereco** | destinatario, cep, logradouro, numero, complemento, bairro, cidade, uf, pontoDeReferencia, tipo | 10 |
| **Produto** | sku, nome, descricao, categoria, marca, modelo, preco, precoPromocional, pesoEmGramas, garantiaEmMeses, imagem, ativo, dataCadastro, estoque | 14 |
| **Estoque** | quantidadeDisponivel, quantidadeReservada, quantidadeMinima, quantidadeMaxima, localizacao, lote, custoMedioUnitario, situacao, dataUltimaEntrada, dataUltimaSaida | 10 |
| **Pedido** | numero, status, dataCriacao, dataAtualizacao, subtotal, valorDesconto, valorFrete, descricaoEntrega, prazoEntregaEmDias, total, observacoes, enderecoEntrega, itens, pagamento | 14 |
| ItemDoPedido (auxiliar) | skuProduto, nomeProduto, quantidade, precoUnitario (+ subtotal calculado) | 4 |
| Pagamento (auxiliar) | forma, status, valor, codigoTransacao, chavePix, dataPagamento | 6 |

Todos os atributos são usados: validações (CPF, CEP, UF, preço promocional menor que o preço, situação do estoque
calculada pela quantidade mínima), telas (marca, modelo, garantia, prazo, endereço) e API.

## MongoDB e relacionamentos

| Coleção | Relacionamento | Como fica no documento |
|---|---|---|
| `clientes` | Cliente **1:1** Endereço | documento embutido `endereco` |
| `produtos` | Produto **1:1** Estoque | documento embutido `estoque` |
| `pedidos` | Cliente **1:n** Pedido | referência `clienteId`, com índice `pedidos_do_cliente` (clienteId + dataCriacao) |
| `pedidos` | Pedido **1:n** ItemDoPedido | array embutido `itens` |
| `pedidos` | Pedido **1:1** Pagamento | documento embutido `pagamento` |
| `pedidos` | ItemDoPedido **n:1** Produto | referência `produtoId`, com cópia do SKU, nome e preço do momento da compra |

Exemplo de pedido gravado (valores reais de uma compra feita pela aplicação):

```json
{
  "_id": "<ObjectId do pedido>",
  "numero": "G10-20261203-743D68BA",
  "clienteId": "<id do cliente>",
  "status": "CONFIRMADO",
  "subtotal": "Decimal128('258.00')",
  "valorDesconto": "Decimal128('12.90')",
  "valorFrete": "Decimal128('32.00')",
  "descricaoEntrega": "Entrega expressa, Seguro contra roubos, Embalagem para presente",
  "prazoEntregaEmDias": 2,
  "total": "Decimal128('277.10')",
  "enderecoEntrega": { "destinatario": "...", "cep": "08780911", "cidade": "Mogi das Cruzes", "uf": "SP", "...": "..." },
  "itens": [ { "produtoId": "...", "skuProduto": "CON-001", "nomeProduto": "Controle", "quantidade": 2, "precoUnitario": "Decimal128('129.00')" } ],
  "pagamento": { "forma": "PIX", "status": "APROVADO", "valor": "Decimal128('277.10')", "codigoTransacao": "PIX-ADDF8ED556B44E79", "chavePix": "pix@g10store.com.br", "dataPagamento": "ISODate(...)" }
}
```

Detalhes da implementação:

- **Domínio sem anotações.** As entidades são records gravados direto pelo `MongoTemplate`; os conversores de
  [`ConversoresDoMongo`](src/main/java/br/edu/umc/g10/loja/infraestrutura/persistencia/ConversoresDoMongo.java)
  transformam `Dinheiro` em `Decimal128` (sem perda de centavos) e `Email`, `Cpf`, `Telefone` e `Quantidade` em texto ou número.
- **Índices únicos** (e-mail, CPF, SKU e número do pedido) criados na subida por
  [`CriadorDeIndices`](src/main/java/br/edu/umc/g10/loja/infraestrutura/persistencia/CriadorDeIndices.java).
- **Baixa de estoque atômica.** [`RepositorioDeProdutosMongo.darBaixaNoEstoque`](src/main/java/br/edu/umc/g10/loja/infraestrutura/persistencia/RepositorioDeProdutosMongo.java)
  usa um `updateFirst` que só grava se o estoque ainda for o que foi lido ("comparar e trocar"). Se outra compra
  chegou antes, a baixa é recusada e o `ServicoDeCompra` devolve ao estoque os itens já baixados. Não é preciso
  *replica set* nem transação.
- **Dados iniciais.** Num banco vazio, [`CarregadorDeDadosIniciais`](src/main/java/br/edu/umc/g10/loja/infraestrutura/persistencia/CarregadorDeDadosIniciais.java)
  grava 10 produtos de marcas fictícias e o administrador definido em `G10_ADMIN_EMAIL` e `G10_ADMIN_SENHA`.

## Spring Security

Configuração em [`ConfiguracaoDeSeguranca`](src/main/java/br/edu/umc/g10/loja/infraestrutura/seguranca/ConfiguracaoDeSeguranca.java),
com duas cadeias de filtros:

| Cadeia | Rotas | Autenticação | Sessão | CSRF |
|---|---|---|---|---|
| API | `/api/**` | HTTP Basic | sem sessão (stateless) | desligado (não há cookie de sessão a explorar) |
| Telas | todo o resto | formulário em `/entrar`, logout por POST em `/sair` | sessão trocada no login | ligado em todos os formulários |

| Quem | Pode |
|---|---|
| Visitante | ver o catálogo, criar conta, `GET /api/v1/produtos`, `POST /api/v1/clientes`, Swagger e `/actuator/health` |
| `CLIENTE` | carrinho, checkout, os próprios pedidos (um cliente não enxerga pedido de outro: 404), perfil e troca de senha |
| `ADMINISTRADOR` | tudo do cliente, mais cadastrar, alterar e excluir produtos pela API |

- **Senhas** com BCrypt (`{bcrypt}$2a$...`), validadas por [`PoliticaDeSenhas`](src/main/java/br/edu/umc/g10/loja/aplicacao/PoliticaDeSenhas.java) (8 a 72 caracteres e confirmação).
- **Usuários** carregados do MongoDB por [`ServicoDeUsuariosAutenticados`](src/main/java/br/edu/umc/g10/loja/infraestrutura/seguranca/ServicoDeUsuariosAutenticados.java); conta desativada não entra.
- **Último acesso** gravado após cada login pela tela ([`TratadorDeLoginBemSucedido`](src/main/java/br/edu/umc/g10/loja/infraestrutura/seguranca/TratadorDeLoginBemSucedido.java)).
- **Cabeçalhos**: Content-Security-Policy, `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff` e `Cache-Control`.
- **Erros da API** 401 e 403 no formato `application/problem+json` ([`RespostasDeSegurancaDaApi`](src/main/java/br/edu/umc/g10/loja/infraestrutura/seguranca/RespostasDeSegurancaDaApi.java)).
- **Sem segredos no código**: credenciais só por variáveis de ambiente (`.env`, ignorado pelo Git).

## API REST

Base: `/api/v1`. Documentação interativa em <http://localhost:8080/swagger-ui.html>.

| Método e rota | Acesso | Sucesso | Erros |
|---|---|---|---|
| `GET /produtos?busca=&pagina=0&tamanho=12` | público | 200 com página | 400 (tamanho acima de 100) |
| `GET /produtos/{id}` | público | 200 | 404 |
| `POST /produtos` | administrador | 201 + `Location` | 400, 401, 403, 409 (SKU repetido), 422 |
| `PUT /produtos/{id}` | administrador | 200 | 400, 401, 403, 404, 409, 422 |
| `DELETE /produtos/{id}` | administrador | 204 | 401, 403, 404 |
| `POST /clientes` | público | 201 + `Location: /api/v1/clientes/eu` | 400, 409 (e-mail ou CPF), 422 (menor de idade) |
| `GET /clientes/eu` | autenticado | 200 (sem a senha) | 401 |
| `POST /pedidos/simulacao` | autenticado | 200 com valores, sem gravar | 400, 401, 422 |
| `POST /pedidos` | autenticado | 201 + `Location` | 400, 401, 422 (estoque) |
| `GET /pedidos` | autenticado | 200 com os pedidos do cliente | 401 |
| `GET /pedidos/{id}` | autenticado | 200 | 401, 404 (inexistente ou de outro cliente) |

Todos os erros seguem a RFC 9457 (`ProblemDetail`) em português, por
[`TratadorDeErrosDaApi`](src/main/java/br/edu/umc/g10/loja/apresentacao/api/TratadorDeErrosDaApi.java). Exemplo:

```bash
curl -u "admin@g10store.com.br:SENHA_DO_ENV" -H "Content-Type: application/json" \
  -X POST http://localhost:8080/api/v1/pedidos/simulacao \
  -d '{"itens":[{"produtoId":"<id>","quantidade":2}],"modalidade":"EXPRESSA","adicionais":["SEGURO_CONTRA_QUEDAS"]}'
```

## Diagramas

Todos em [`docs/diagramas`](docs/diagramas), em Mermaid (o GitHub desenha na própria página):

- Classes: [domínio com 1:1 e 1:n](docs/diagramas/classes-do-dominio.md) · [Decorator e Factory Method](docs/diagramas/decorator-e-factory-method.md) · [Command e Builder](docs/diagramas/command-e-builder.md) · [camadas e DIP](docs/diagramas/camadas.md)
- Sequência: [finalizar compra](docs/diagramas/sequencia-finalizar-compra.md) · [login](docs/diagramas/sequencia-login.md) · [cadastrar produto pela API](docs/diagramas/sequencia-cadastrar-produto-api.md)

```mermaid
classDiagram
    direction LR
    class Frete {
        <<interface>>
        +getDescricao() String
        +custo() Dinheiro
    }
    class FreteDecorator {
        <<abstract>>
        #Frete freteDecorado
    }
    Frete <|.. FreteNormal
    Frete <|.. FreteExpresso
    Frete <|.. FreteDecorator
    FreteDecorator o-- Frete
    FreteDecorator <|-- SeguroContraQuedas
    FreteDecorator <|-- SeguroContraRoubos
    FreteDecorator <|-- EmbalagemParaPresente
    FabricaDeFrete <|-- FabricaDeFreteNormal
    FabricaDeFrete <|-- FabricaDeFreteExpresso
    FabricaDeFreteNormal ..> FreteNormal : criarFreteBase()
    FabricaDeFreteExpresso ..> FreteExpresso : criarFreteBase()
```

## Testes e cobertura

```bash
./mvnw verify          # Linux/macOS/Git Bash
mvnw.cmd verify        # Windows (PowerShell ou CMD)
```

- **174 testes** em 35 classes, todos passando.
- **Cobertura de 100% de linhas e de ramificações**, verificada pelo JaCoCo no `verify`: se cair, o build falha.
  O relatório fica em `target/site/jacoco/index.html`.
- **Unitários** (sem Spring): domínio (regras, objetos de valor, Decorator, Factory Method, Command, Builder) e
  serviços com Mockito nas portas.
- **Integração** com Testcontainers (MongoDB real em Docker): adaptadores do MongoDB, segurança (401, 403, CSRF,
  login, logout, cabeçalhos), API REST (status, `Location`, `ProblemDetail`) e telas (carrinho na sessão, checkout,
  comprovante).
- Os testes de integração precisam do **Docker em execução**.

## Como rodar com Docker

Pré-requisito: Docker Desktop (Windows/macOS) ou Docker Engine com Compose (Linux).

```bash
git clone https://github.com/Kauan8899/Projeto-E-commerce-G10.git
cd Projeto-E-commerce-G10
cp .env.exemplo .env          # no PowerShell: Copy-Item .env.exemplo .env
# edite o .env e troque as senhas (só letras e números)
docker compose up -d --build
```

- Loja: <http://localhost:8080>
- Swagger UI: <http://localhost:8080/swagger-ui.html>
- Saúde: <http://localhost:8080/actuator/health>
- Administrador: o e-mail e a senha que estão no `.env`.

Para parar: `docker compose down` (os dados ficam no volume `dados-mongo`; `docker compose down -v` apaga tudo).

## Como rodar sem Docker

Pré-requisitos: **JDK 17 ou mais novo** e **MongoDB Community 8** rodando em `localhost:27017`
([instalação](https://www.mongodb.com/docs/manual/administration/install-community/)).

1. Defina o administrador (opcional) e, se o MongoDB tiver usuário e senha, a conexão:

   ```powershell
   $env:G10_ADMIN_EMAIL = "admin@g10store.com.br"
   $env:G10_ADMIN_SENHA = "umaSenhaForte123"
   # $env:G10_MONGODB_URI = "mongodb://usuario:senha@localhost:27017/g10_store?authSource=admin"
   ```

   No Linux/macOS use `export G10_ADMIN_EMAIL=...`. Sem `G10_MONGODB_URI`, a aplicação usa
   `mongodb://localhost:27017/g10_store`.

2. Suba a aplicação:

   ```bash
   ./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
   ```

3. Abra <http://localhost:8080>.

No IntelliJ IDEA: abra a pasta como projeto Maven, use o JDK 17+ e rode a classe `AplicacaoLoja` com as variáveis
acima em *Run → Edit Configurations → Environment variables*.

> **Pasta com espaço no nome (Windows).** Se for rodar o WAR gerado (`java -jar target/g10-store.war`), copie-o para
> uma pasta sem espaços: o motor de JSP do Tomcat não encontra as páginas quando o caminho do WAR tem espaço.
> O `spring-boot:run` e o Docker não têm esse problema.

| Variável | Padrão | Para quê |
|---|---|---|
| `G10_MONGODB_URI` | `mongodb://localhost:27017/g10_store` | Conexão com o MongoDB |
| `G10_ADMIN_EMAIL` | vazio | E-mail do administrador criado na primeira subida |
| `G10_ADMIN_SENHA` | vazio | Senha desse administrador (8 a 72 caracteres) |
| `G10_MONGO_USUARIO`, `G10_MONGO_SENHA` | só no Docker | Usuário e senha do contêiner do MongoDB |

## Integração contínua

O [workflow do GitHub Actions](.github/workflows/build.yml) roda a cada push e pull request:

1. `./mvnw -B verify` com JDK 17 (testes + regra de 100% de cobertura) e publica o relatório do JaCoCo.
2. Gera senhas temporárias, sobe MongoDB e aplicação com `docker compose up -d --build`.
3. Testa a aplicação no ar: saúde, 10 produtos na API, 401 sem credencial, perfil do administrador e a tela inicial.

## Critérios de avaliação e onde estão atendidos

| Critério (especificação M2) | Onde |
|---|---|
| Decorator sem framework, no padrão da aula | [`dominio/entrega`](src/main/java/br/edu/umc/g10/loja/dominio/entrega) · [diagrama](docs/diagramas/decorator-e-factory-method.md) · [testes](src/test/java/br/edu/umc/g10/loja/dominio/entrega/DecoratorDeFreteTest.java) |
| Demais padrões aplicados com propósito | Factory Method, Command, Builder, Repository/portas e adaptadores, MVC, DTO ([seção](#padrões-de-projeto)) |
| SOLID | [tabela](#solid) e [diagrama de camadas](docs/diagramas/camadas.md) |
| Calistenia de Objetos | [tabela](#calistenia-de-objetos) |
| Testes unitários automatizados | 174 testes, 100% de linhas e ramificações ([seção](#testes-e-cobertura)) |
| GitHub + README | este arquivo, histórico com Conventional Commits e CI |
| Padrões REST | `/api/v1`, verbos e status corretos, `Location`, paginação, `ProblemDetail`, Swagger ([seção](#api-rest)) |
| Relacionamentos 1:1 e 1:n | [seção](#mongodb-e-relacionamentos) e [diagrama de domínio](docs/diagramas/classes-do-dominio.md) |
| Diagramas de classes e de sequência | [`docs/diagramas`](docs/diagramas) |
| Entidades com 10 atributos ou mais | [tabela](#entidades-e-atributos) |
| Bônus: banco NoSQL | MongoDB como único banco |
| Bônus: Spring Security | [seção](#spring-security) |

Roteiro da apresentação e perguntas prováveis: [`docs/roteiro-de-apresentacao.md`](docs/roteiro-de-apresentacao.md).
