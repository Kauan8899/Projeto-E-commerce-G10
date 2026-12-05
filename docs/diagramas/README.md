# Diagramas do G10 Store

Diagramas UML feitos no [draw.io](https://www.drawio.com/). Cada um tem duas versões:

- **`.png`**: imagem em alta resolução, pronta para os slides e para o GitHub.
- **`.drawio`**: arquivo editável. Para alterar, abra no draw.io (desktop ou <https://app.diagrams.net>) e exporte de novo em **Arquivo → Exportar como → PNG** (zoom 200%).

As cores seguem as camadas: azul = apresentação, verde = aplicação, amarelo = domínio, roxo = infraestrutura e vermelho = Spring Security.

## Diagramas de classes

| Diagrama | O que mostra |
|---|---|
| [Domínio](classes-do-dominio.png) ([editável](classes-do-dominio.drawio)) | Entidades com todos os atributos, objetos de valor, enumerações e os relacionamentos 1:1 e 1:n com multiplicidades |
| [Decorator](classes-decorator.png) ([editável](classes-decorator.drawio)) | Frete no mesmo formato da Cafeteria da aula (Component, ConcreteComponent, Decorator e ConcreteDecorator) |
| [Factory Method](classes-factory-method.png) ([editável](classes-factory-method.drawio)) | Creator, ConcreteCreators, Product e ConcreteProducts da criação do frete |
| [Command e Builder](classes-command-e-builder.png) ([editável](classes-command-e-builder.drawio)) | Comandos do carrinho (Client, Invoker, Command, Receiver) e montagem do pedido (Director, Builder, Product) |
| [Camadas e DIP](classes-camadas.png) ([editável](classes-camadas.drawio)) | Portas (interfaces) do domínio e da aplicação e os adaptadores do MongoDB e do Spring Security |

## Diagramas de sequência

| Diagrama | O que mostra |
|---|---|
| [Finalizar compra](sequencia-finalizar-compra.png) ([editável](sequencia-finalizar-compra.drawio)) | Do `POST /checkout` até o pedido gravado, com o Decorator do frete e a baixa atômica do estoque |
| [Login](sequencia-login.png) ([editável](sequencia-login.drawio)) | Autenticação pela tela com Spring Security, CSRF e BCrypt |
| [Cadastrar produto pela API](sequencia-cadastrar-produto-api.png) ([editável](sequencia-cadastrar-produto-api.drawio)) | `POST /api/v1/produtos` com HTTP Basic, papel, validação e `201 Created` |

## Classes

### Domínio

![Diagrama de classes do domínio](classes-do-dominio.png)

### Decorator

![Diagrama de classes do Decorator](classes-decorator.png)

### Factory Method

![Diagrama de classes do Factory Method](classes-factory-method.png)

### Command e Builder

![Diagrama de classes do Command e do Builder](classes-command-e-builder.png)

### Camadas e Inversão de Dependência

![Diagrama de classes das camadas](classes-camadas.png)

## Sequência

### Finalizar a compra

![Diagrama de sequência de finalizar a compra](sequencia-finalizar-compra.png)

### Login pela tela

![Diagrama de sequência do login](sequencia-login.png)

### Cadastrar produto pela API REST

![Diagrama de sequência de cadastrar produto pela API](sequencia-cadastrar-produto-api.png)
