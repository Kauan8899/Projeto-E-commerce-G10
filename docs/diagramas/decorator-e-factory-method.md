# Decorator e Factory Method do frete

## Decorator, no mesmo formato da Cafeteria da aula

| Papel no padrão | Cafeteria (aula) | G10 Store |
|---|---|---|
| Component | `Bebida` | `Frete` |
| ConcreteComponent | `Cafe` | `FreteNormal`, `FreteExpresso` |
| Decorator | `CondimentoDecorator` | `FreteDecorator` |
| ConcreteDecorator | `Leite`, `Chocolate`… | `SeguroContraQuedas`, `SeguroContraRoubos`, `EmbalagemParaPresente` |
| Operações | `getDescricao()`, `custo()` | `getDescricao()`, `custo()` |

```mermaid
classDiagram
    direction TB

    class Frete {
        <<interface>>
        +getDescricao() String
        +custo() Dinheiro
    }

    class FreteNormal {
        -String descricao
        -Dinheiro precoBase
        +getDescricao() String
        +custo() Dinheiro
    }

    class FreteExpresso {
        -String descricao
        -Dinheiro precoBase
        +getDescricao() String
        +custo() Dinheiro
    }

    class FreteDecorator {
        <<abstract>>
        #Frete freteDecorado
        +getDescricao() String
        +custo() Dinheiro
    }

    class SeguroContraQuedas {
        +getDescricao() String
        +custo() Dinheiro
    }

    class SeguroContraRoubos {
        +getDescricao() String
        +custo() Dinheiro
    }

    class EmbalagemParaPresente {
        +getDescricao() String
        +custo() Dinheiro
    }

    Frete <|.. FreteNormal
    Frete <|.. FreteExpresso
    Frete <|.. FreteDecorator
    FreteDecorator o-- "1" Frete : freteDecorado
    FreteDecorator <|-- SeguroContraQuedas
    FreteDecorator <|-- SeguroContraRoubos
    FreteDecorator <|-- EmbalagemParaPresente
```

Exemplo: `new EmbalagemParaPresente(new SeguroContraRoubos(new FreteExpresso()))` →
descrição "Entrega expressa, Seguro contra roubos, Embalagem para presente" e custo R$ 20,00 + R$ 7,00 + R$ 5,00 = R$ 32,00.

## Factory Method (GoF)

`FabricaDeFrete` é o **Creator**: o método `criarFrete` é fixo (`final`) e chama o *factory method*
`criarFreteBase()`, que cada fábrica concreta implementa. A modalidade escolhida pelo cliente aponta para a
fábrica certa, sem `if` nem `switch` nos controllers.

```mermaid
classDiagram
    direction LR

    class FabricaDeFrete {
        <<abstract>>
        #criarFreteBase() Frete*
        +criarFrete(Set~AdicionalDeEntrega~ adicionais) Frete
    }
    class FabricaDeFreteNormal {
        #criarFreteBase() Frete
    }
    class FabricaDeFreteExpresso {
        #criarFreteBase() Frete
    }
    class ModalidadeDeEntrega {
        <<enumeration>>
        NORMAL
        EXPRESSA
        +getDescricao() String
        +getPrazoEmDias() int
        +fabrica() FabricaDeFrete
    }
    class AdicionalDeEntrega {
        <<enumeration>>
        SEGURO_CONTRA_QUEDAS
        SEGURO_CONTRA_ROUBOS
        EMBALAGEM_PARA_PRESENTE
        +decorar(Frete frete) Frete
    }
    class SelecaoDeEntrega {
        -ModalidadeDeEntrega modalidade
        -Set~AdicionalDeEntrega~ adicionais
        +montarFrete() Frete
        +prazoEmDias() int
    }

    FabricaDeFrete <|-- FabricaDeFreteNormal
    FabricaDeFrete <|-- FabricaDeFreteExpresso
    FabricaDeFreteNormal ..> FreteNormal : cria
    FabricaDeFreteExpresso ..> FreteExpresso : cria
    FabricaDeFrete ..> AdicionalDeEntrega : decora com
    ModalidadeDeEntrega --> FabricaDeFrete : fabrica()
    SelecaoDeEntrega --> ModalidadeDeEntrega
    SelecaoDeEntrega --> AdicionalDeEntrega
```
