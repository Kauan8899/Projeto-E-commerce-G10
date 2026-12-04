# Camadas e Inversão de Dependência

As dependências apontam para dentro: apresentação → aplicação → domínio. O domínio declara **portas**
(interfaces) e a infraestrutura entrega os **adaptadores**. Os serviços nunca conhecem o MongoDB, o que
permite testá-los com dublês (Mockito) e trocar o banco sem mexer nas regras.

```mermaid
classDiagram
    direction LR

    namespace apresentacao {
        class ProdutosApi
        class PedidosApi
        class ClientesApi
        class CarrinhoController
        class CheckoutController
    }

    namespace aplicacao {
        class ServicoDeCatalogo
        class ServicoDeCarrinho
        class ServicoDeCompra
        class ServicoDeClientes
        class ServicoDePedidos
        class CodificadorDeSenhas {
            <<interface>>
        }
    }

    namespace dominio {
        class RepositorioDeProdutos {
            <<interface>>
        }
        class RepositorioDeClientes {
            <<interface>>
        }
        class RepositorioDePedidos {
            <<interface>>
        }
    }

    namespace infraestrutura {
        class RepositorioDeProdutosMongo
        class RepositorioDeClientesMongo
        class RepositorioDePedidosMongo
        class CodificadorDeSenhasBCrypt
        class ServicoDeUsuariosAutenticados
    }

    ProdutosApi --> ServicoDeCatalogo
    PedidosApi --> ServicoDeCompra
    PedidosApi --> ServicoDePedidos
    ClientesApi --> ServicoDeClientes
    CarrinhoController --> ServicoDeCarrinho
    CheckoutController --> ServicoDeCompra

    ServicoDeCatalogo --> RepositorioDeProdutos
    ServicoDeCompra --> RepositorioDeProdutos
    ServicoDeCompra --> RepositorioDePedidos
    ServicoDePedidos --> RepositorioDePedidos
    ServicoDeClientes --> RepositorioDeClientes
    ServicoDeClientes --> CodificadorDeSenhas

    RepositorioDeProdutos <|.. RepositorioDeProdutosMongo
    RepositorioDeClientes <|.. RepositorioDeClientesMongo
    RepositorioDePedidos <|.. RepositorioDePedidosMongo
    CodificadorDeSenhas <|.. CodificadorDeSenhasBCrypt
    ServicoDeUsuariosAutenticados --> RepositorioDeClientes
```
