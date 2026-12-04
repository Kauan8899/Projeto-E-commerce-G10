# Sequência: cadastrar produto pela API REST

```mermaid
sequenceDiagram
    autonumber
    actor Admin as Cliente HTTP (administrador)
    participant Basic as BasicAuthenticationFilter
    participant Autorizacao as AuthorizationFilter
    participant Api as ProdutosApi
    participant Catalogo as ServicoDeCatalogo
    participant Produtos as RepositorioDeProdutosMongo
    participant Erros as TratadorDeErrosDaApi

    Admin->>Basic: POST /api/v1/produtos (Authorization: Basic, JSON)
    alt sem credencial ou senha errada
        Basic-->>Admin: 401 application/problem+json
    end
    Basic->>Autorizacao: usuário autenticado
    alt papel diferente de ADMINISTRADOR
        Autorizacao-->>Admin: 403 application/problem+json
    end
    Autorizacao->>Api: cadastrar(@Valid ProdutoRequisicao)
    alt campo obrigatório ausente
        Api->>Erros: MethodArgumentNotValidException
        Erros-->>Admin: 400 com a lista de campos
    end
    Api->>Catalogo: cadastrar(DadosDoProduto)
    Catalogo->>Produtos: existeComSku(sku)
    alt SKU repetido
        Catalogo->>Erros: DadoDuplicadoException
        Erros-->>Admin: 409
    end
    Catalogo->>Produtos: salvar(produto)
    Produtos-->>Catalogo: produto com id
    Catalogo-->>Api: Produto
    Api-->>Admin: 201 Created + Location: /api/v1/produtos/{id}
```
