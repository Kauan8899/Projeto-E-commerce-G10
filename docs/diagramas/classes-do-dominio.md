# Diagrama de classes do domínio

Entidades com todos os atributos e os relacionamentos. Os losangos cheios (composição) são documentos
**embutidos** no MongoDB; as setas simples são **referências** por id.

```mermaid
classDiagram
    direction LR

    class Cliente {
        -String id
        -String nome
        -Cpf cpf
        -Email email
        -Telefone telefone
        -LocalDate dataNascimento
        -String senhaCriptografada
        -Papel papel
        -boolean ativo
        -boolean aceitaComunicacoes
        -Instant dataCadastro
        -Instant dataUltimoAcesso
        -Endereco endereco
        +idadeEm(LocalDate hoje) int
        +registrarAcesso(Instant momento) Cliente
        +comSenha(String senhaCriptografada) Cliente
        +ehAdministrador() boolean
    }

    class Endereco {
        -String destinatario
        -String cep
        -String logradouro
        -String numero
        -String complemento
        -String bairro
        -String cidade
        -String uf
        -String pontoDeReferencia
        -TipoDeEndereco tipo
        +cepFormatado() String
        +resumo() String
    }

    class Produto {
        -String id
        -String sku
        -String nome
        -String descricao
        -Categoria categoria
        -String marca
        -String modelo
        -Dinheiro preco
        -Dinheiro precoPromocional
        -int pesoEmGramas
        -int garantiaEmMeses
        -String imagem
        -boolean ativo
        -Instant dataCadastro
        -Estoque estoque
        +precoDeVenda() Dinheiro
        +emPromocao() boolean
        +disponivelPara(Quantidade quantidade) boolean
    }

    class Estoque {
        -int quantidadeDisponivel
        -int quantidadeReservada
        -int quantidadeMinima
        -int quantidadeMaxima
        -String localizacao
        -String lote
        -Dinheiro custoMedioUnitario
        -SituacaoDoEstoque situacao
        -Instant dataUltimaEntrada
        -Instant dataUltimaSaida
        +quantidadeParaVenda() int
        +darBaixa(Quantidade quantidade, Instant momento) Estoque
        +devolver(Quantidade quantidade) Estoque
    }

    class Pedido {
        -String id
        -String numero
        -String clienteId
        -StatusDoPedido status
        -Instant dataCriacao
        -Instant dataAtualizacao
        -Dinheiro subtotal
        -Dinheiro valorDesconto
        -Dinheiro valorFrete
        -String descricaoEntrega
        -int prazoEntregaEmDias
        -Dinheiro total
        -String observacoes
        -Endereco enderecoEntrega
        -List~ItemDoPedido~ itens
        -Pagamento pagamento
        +dataPrevistaDeEntrega() LocalDate
        +quantidadeDeUnidades() int
    }

    class ItemDoPedido {
        -String produtoId
        -String skuProduto
        -String nomeProduto
        -Quantidade quantidade
        -Dinheiro precoUnitario
        +subtotal() Dinheiro
    }

    class Pagamento {
        -FormaDePagamento forma
        -StatusDoPagamento status
        -Dinheiro valor
        -String codigoTransacao
        -String chavePix
        -Instant dataPagamento
        +pixAprovado(Dinheiro valor, Instant momento) Pagamento$
    }

    class Carrinho {
        -List~ItemDoCarrinho~ itens
        +incluir(ItemDoCarrinho item) Carrinho
        +retirar(String produtoId) Carrinho
        +subtotal() Dinheiro
        +quantidadeDeUnidades() int
    }

    class ItemDoCarrinho {
        -Produto produto
        -Quantidade quantidade
        +subtotal() Dinheiro
    }

    Cliente "1" *-- "1" Endereco : endereco
    Produto "1" *-- "1" Estoque : estoque
    Pedido "0..*" --> "1" Cliente : clienteId
    Pedido "1" *-- "1..*" ItemDoPedido : itens
    Pedido "1" *-- "1" Pagamento : pagamento
    Pedido "1" *-- "1" Endereco : enderecoEntrega (cópia)
    ItemDoPedido "0..*" --> "1" Produto : produtoId
    Carrinho "1" *-- "0..*" ItemDoCarrinho : itens
    ItemDoCarrinho "0..*" --> "1" Produto : produto
```

## Objetos de valor e enumerações

Encapsulam tipos primitivos (Calistenia de Objetos, regra 3): cada um valida a si mesmo no construtor.

```mermaid
classDiagram
    class Dinheiro {
        -BigDecimal valor
        +somar(Dinheiro outro) Dinheiro
        +subtrair(Dinheiro outro) Dinheiro
        +multiplicar(int vezes) Dinheiro
        +percentual(int percentual) Dinheiro
        +formatado() String
    }
    class Quantidade {
        -int valor
        +somar(int unidades) Quantidade
    }
    class Email {
        -String endereco
    }
    class Cpf {
        -String numero
        +formatado() String
    }
    class Telefone {
        -String numero
        +formatado() String
    }
    class Papel {
        <<enumeration>>
        CLIENTE
        ADMINISTRADOR
    }
    class SituacaoDoEstoque {
        <<enumeration>>
        NORMAL
        BAIXO
        ESGOTADO
    }
    class StatusDoPedido {
        <<enumeration>>
        CONFIRMADO
        EM_SEPARACAO
        ENVIADO
        ENTREGUE
        CANCELADO
    }
```
