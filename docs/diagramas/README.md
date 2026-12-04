# Diagramas do G10 Store

Todos os diagramas estão em [Mermaid](https://mermaid.js.org/), que o GitHub desenha direto na página.
Para colocar nos slides, abra o arquivo no GitHub (ou cole o bloco em <https://mermaid.live>) e exporte em PNG ou SVG.

| Diagrama | Tipo | O que mostra |
|---|---|---|
| [Domínio](classes-do-dominio.md) | Classes | Entidades com todos os atributos e os relacionamentos 1:1 e 1:n |
| [Decorator e Factory Method](decorator-e-factory-method.md) | Classes | Frete no mesmo formato da Cafeteria da aula |
| [Command e Builder](command-e-builder.md) | Classes | Comandos do carrinho e montagem do pedido |
| [Camadas e DIP](camadas.md) | Classes | Portas (interfaces) do domínio e adaptadores do MongoDB e do Spring |
| [Finalizar compra](sequencia-finalizar-compra.md) | Sequência | Do clique em "Confirmar" até o pedido gravado e o estoque baixado |
| [Login](sequencia-login.md) | Sequência | Autenticação pela tela com Spring Security |
| [Cadastrar produto pela API](sequencia-cadastrar-produto-api.md) | Sequência | `POST /api/v1/produtos` com HTTP Basic, papel e validação |
