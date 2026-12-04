# Command (carrinho) e Builder (pedido)

## Command

Cada ação do carrinho é um objeto que sabe se executar sobre um `Carrinho` imutável e devolve o novo carrinho.
O `ServicoDeCarrinho` é o **Invoker**: busca o produto atualizado, cria o comando e o executa.

```mermaid
classDiagram
    class ComandoDoCarrinho {
        <<interface>>
        +executarEm(Carrinho carrinho) Carrinho
    }
    class AdicionarAoCarrinho {
        -Produto produto
        +executarEm(Carrinho carrinho) Carrinho
    }
    class AlterarQuantidadeNoCarrinho {
        -Produto produto
        -int novaQuantidade
        +executarEm(Carrinho carrinho) Carrinho
    }
    class RemoverDoCarrinho {
        -String produtoId
        +executarEm(Carrinho carrinho) Carrinho
    }
    class ServicoDeCarrinho {
        +adicionar(Carrinho carrinho, String produtoId) Carrinho
        +alterarQuantidade(Carrinho carrinho, String produtoId, int quantidade) Carrinho
        +remover(Carrinho carrinho, String produtoId) Carrinho
        +montar(List~ItemSolicitado~ itens) Carrinho
    }
    ComandoDoCarrinho <|.. AdicionarAoCarrinho
    ComandoDoCarrinho <|.. AlterarQuantidadeNoCarrinho
    ComandoDoCarrinho <|.. RemoverDoCarrinho
    ServicoDeCarrinho ..> ComandoDoCarrinho : cria e executa
    ComandoDoCarrinho ..> Carrinho : recebe e devolve
```

## Builder

O `Pedido` tem 16 campos e regras entre eles (desconto PIX, frete, prazo, pagamento). O `ConstrutorDePedido`
monta o pedido em passos com nomes claros e só entrega um objeto válido no `construir`.

```mermaid
classDiagram
    class ConstrutorDePedido {
        -Cliente cliente
        -Carrinho carrinho
        -SelecaoDeEntrega entrega
        -String observacoes
        +paraOCliente(Cliente cliente) ConstrutorDePedido
        +comItensDo(Carrinho carrinho) ConstrutorDePedido
        +comEntrega(SelecaoDeEntrega entrega) ConstrutorDePedido
        +comObservacoes(String observacoes) ConstrutorDePedido
        +construir(Instant momento) Pedido
    }
    ConstrutorDePedido ..> Pedido : constrói
    ConstrutorDePedido ..> SelecaoDeEntrega : montarFrete()
    ConstrutorDePedido ..> Pagamento : pixAprovado()
```
