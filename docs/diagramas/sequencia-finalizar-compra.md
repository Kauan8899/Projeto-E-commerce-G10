# Sequência: finalizar a compra

O cliente já tem itens no carrinho e escolheu entrega expressa com seguro contra roubos.

```mermaid
sequenceDiagram
    autonumber
    actor Cliente
    participant Tela as CheckoutController
    participant Sessao as SessaoDeCompra
    participant Compra as ServicoDeCompra
    participant Produtos as RepositorioDeProdutosMongo
    participant Construtor as ConstrutorDePedido
    participant Fabrica as FabricaDeFreteExpresso
    participant Pedidos as RepositorioDePedidosMongo

    Cliente->>Tela: POST /checkout (observações + token CSRF)
    Tela->>Sessao: carrinho() e entrega()
    Tela->>Compra: finalizar(email, carrinho, entrega, observações)
    loop cada item do carrinho
        Compra->>Produtos: buscarPorId(produtoId)
        Produtos-->>Compra: produto com preço e estoque atuais
    end
    Compra->>Construtor: paraOCliente, comItensDo, comEntrega, comObservacoes
    Construtor->>Fabrica: criarFrete(adicionais)
    Note over Fabrica: criarFreteBase() = FreteExpresso<br/>decorado com SeguroContraRoubos
    Fabrica-->>Construtor: Frete (descrição e custo somados)
    Construtor-->>Compra: construir(agora): Pedido com desconto PIX e Pagamento aprovado
    loop cada item do carrinho
        Compra->>Produtos: darBaixaNoEstoque(id, quantidade, agora)
        Note over Produtos: updateFirst condicional:<br/>só grava se o estoque lido não mudou
        alt outra compra mudou o estoque
            Produtos-->>Compra: false
            Compra->>Produtos: devolverAoEstoque(itens já baixados)
            Compra-->>Tela: RegraDeNegocioVioladaException
            Tela-->>Cliente: 302 /carrinho com o aviso
        else baixa feita
            Produtos-->>Compra: true
        end
    end
    Compra->>Pedidos: salvar(pedido)
    Pedidos-->>Compra: pedido com id
    Compra-->>Tela: Pedido
    Tela->>Sessao: encerrarCompra()
    Tela-->>Cliente: 302 /pedidos/{id}?confirmado (comprovante)
```
