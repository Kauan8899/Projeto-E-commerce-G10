# Diagramas UML da entrega

O GitHub renderiza estes blocos Mermaid na visualização do Markdown. Cada diagrama mostra uma parte do código para que as setas possam ser lidas durante a apresentação.

## Classes · Composição do preço

```mermaid
classDiagram
direction TB
class Frete {
  <<interface>>
  +parcelas() List
  +valor() BigDecimal
}
Frete <|.. FreteNormal
Frete <|.. FreteExpresso
Frete <|.. FreteDecorator
FreteDecorator --> "1" Frete : entrega envolvida
FreteDecorator <|-- SeguroContraQuedas
FreteDecorator <|-- SeguroContraRoubos
SelecaoFrete ..> Frete : monta
```

Cada seguro recebe outro Frete. Ao consultar as parcelas, o decorador copia as parcelas da entrega recebida e acrescenta sua cobertura.

## Classes · Criação do comprovante

```mermaid
classDiagram
direction TB
class ModalidadeCheckout {
  <<abstract>>
  +preparar(itens, frete) Comprovante
  #criarEmbalagem() Embalagem
}
class Padrao
class Presente
class Builder {
  +comEmbalagem(embalagem) Builder
  +comFrete(frete) Builder
  +construir() Comprovante
}
class Comprovante
class ItemCarrinho
ModalidadeCheckout <|-- Padrao
ModalidadeCheckout <|-- Presente
ModalidadeCheckout ..> Builder : usa
Builder ..> Comprovante : constrói
Comprovante --> "1..*" ItemCarrinho : linhas imutáveis
```

Padrao e Presente são classes estáticas internas a ModalidadeCheckout. Builder é interno a Comprovante.

## Classes · Entrada web e persistência

```mermaid
classDiagram
direction TB
class ComandoCarrinho {
  <<interface>>
  +executar(itens) List
}
CarrinhoController ..> ComandoCarrinho : invoca
ComandoCarrinho <|.. Adicionar
ComandoCarrinho <|.. Atualizar
ComandoCarrinho <|.. Remover
CarrinhoController ..> ProdutoDAO : consulta estoque
ProdutoController ..> ProdutoDAO : pesquisa
ProdutosApi ..> ProdutoDAO : administra
FinalizarCompraController ..> CompraService : confirma
CompraService ..> RegistroPedidos
RegistroPedidos <|.. PedidoDAO
PedidosController ..> PedidoDAO : consulta histórico
PedidoDAO ..> Conexao
LoginController ..> ClienteDAO : autentica
CadastroController ..> ClienteDAO : cadastra
RedefinirSenhaController ..> ClienteDAO : troca senha
ClienteDAO ..> Conexao
ProdutoDAO ..> Conexao
```

## Sequência · Do clique à baixa de estoque

```mermaid
sequenceDiagram
    actor U as Cliente
    participant F as FinalizarCompraController
    participant S as CompraService
    participant M as ModalidadeCheckout
    participant D as PedidoDAO
    participant B as MySQL
    U->>F: POST /finalizarCompra com modalidade e checkoutId
    F->>F: Conferir chave da sessão
    F->>S: confirmar compra
    S->>M: preparar(itens, frete)
    M->>M: criarEmbalagem e construir comprovante
    M-->>S: Comprovante com linhas e total
    S->>D: registrar pedido
    D->>B: Iniciar transação e inserir pedido do cliente
    loop Cada linha por ID
        D->>B: UPDATE condicionado a estoque e preço
        B-->>D: Quantidade de linhas alteradas
        opt Baixa realizada
            D->>B: Inserir item com saldo após a venda
        end
    end
    alt Todos os itens baixados
        D->>B: Inserir pagamento e confirmar transação
        D-->>S: Compra confirmada
        S-->>F: Comprovante
        F->>F: Salvar comprovante e limpar carrinho
        F-->>U: Redirecionar para compraSucesso.jsp
    else Primeiro item em conflito
        D->>B: rollback das atualizações da compra
        D-->>S: Conflito de preço ou estoque
        S-->>F: Falha na confirmação
        F-->>U: Redirecionar ao carrinho com mensagem
    end
```

O filtro valida autenticação e CSRF antes da entrada no Servlet. Uma chave de checkout expirada retorna ao carrinho antes da criação do comprovante. No ramo de conflito, a iteração para no primeiro UPDATE que altera zero linhas.
