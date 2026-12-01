# Da tela ao banco · Guia para a apresentação

## Ensaio de seis minutos

| Tempo | Faça na tela | Explique em suas palavras |
|---|---|---|
| 0:00–1:00 | Abra /checkout em janela privada, depois cadastre-se e entre | O filtro exige login. O Servlet de autenticação troca a sessão anterior por uma nova. |
| 1:00–2:00 | Busque “mouse”, adicione duas unidades do mouse de R$ 89,90 | A JSP envia produtoId. O Controller escolhe Adicionar e o DAO consulta o estoque. A regra impede somar além do disponível. |
| 2:00–3:00 | Escolha entrega expressa e marque os dois seguros no carrinho | Produtos R$ 179,80 + expresso R$ 20,00 + quedas R$ 3,00 + roubos R$ 7,00 = R$ 209,80. Desmarque e marque novamente um seguro para mostrar a diferença. |
| 3:00–4:00 | Confirme a opção presente e abra o comprovante | O Factory Method criou a embalagem com taxa de R$ 5,00. O total passa a R$ 214,80. O Builder congelou os dados do recibo. O DAO confirmou a baixa de todas as linhas na mesma transação. |
| 4:00–5:00 | Consulte /api/produtos?busca=mouse em outra aba | A rota retorna JSON. A JSP de catálogo retorna HTML. Mostre o mesmo estoque nas duas formas de acesso. |
| 5:00–6:00 | Execute FreteTest e abra o caso “Seguro preserva uma base fornecida pelo chamador” | O teste fornece um preço de R$ 0,37. Se o decorador delegar aos dois seguros, o total será R$ 10,37. Isso exercita o objeto sem navegador e sem banco. |

O exemplo parte dos dados fictícios de sql/02-demo.sql. Se a turma já tiver mudado os preços, calcule o subtotal mostrado na tela e acrescente somente a entrega, os seguros e a embalagem selecionados.

## Leia o código nesta ordem

1. **Model/Produto e Model/ItemCarrinho.** Siga um produto de preço 89,90 até getSubtotal(). Identifique onde quantidade zero é recusada.
2. **Controller/CarrinhoController e compra/ComandoCarrinho.** Coloque um breakpoint na chamada executar(). Adicione o mesmo ID duas vezes. Observe a quantidade e o tamanho da lista.
3. **compra/frete/SelecaoFrete e FreteDecorator.** Siga montar() e depois parcelas(). Com dois seguros, cada objeto consulta o anterior e acrescenta sua parcela.
4. **compra/ModalidadeCheckout e compra/Comprovante.** Veja qual subclasse implementa criarEmbalagem(). Acompanhe o Builder até construir(). Retirar o carrinho da sessão depois da compra preserva o recibo.
5. **Dao/PedidoDAO.registrar e gravarItens.** Localize setAutoCommit(false), a condição WHERE, o teste do número de linhas alteradas, commit e rollback.
6. **Controller/ProdutosApi.** Localize a diferença entre criar e atualizar. Em POST, o servidor gera o ID e responde 201 com Location. Em PUT, o cliente indica o ID na URL e substitui os dados editáveis daquele produto.

## Perguntas para responder sem decorar

**Por que não bastava consultar o estoque antes de comprar?** Imagine uma última unidade e dois carrinhos. Os dois podem ler estoque 1. O UPDATE só reduz quando a linha ainda satisfaz a condição no momento da escrita. Se o segundo cliente tiver outro item já baixado na mesma compra, o rollback devolve essa unidade.

**O que torna o Decorator diferente de uma simples soma na JSP?** Cada seguro implementa Frete e delega a obtenção das parcelas ao Frete que recebeu. A confirmação no servidor e a prévia da tela usam a mesma regra. O cliente não envia o valor monetário do pedido.

**Onde estão polimorfismo e composição?** A modalidade escolhe a implementação de criarEmbalagem() por sobrescrita. O seguro mantém uma referência a Frete. Peça ao professor para escolher uma modalidade e mostre qual implementação entra no fluxo.

**Por que Builder e Factory Method aparecem na mesma compra?** A fábrica cria a embalagem escolhida. O Builder reúne os dados que irão compor o comprovante final. São objetos criados em momentos e com objetivos diferentes.

**Qual a diferença entre teste unitário e integração?** O teste de adicionar acima do estoque usa um Produto em memória. O teste scripts/verificar_fluxo.py atravessa HTTP, sessão, JSP, JDBC e MySQL e verifica o estado final do catálogo.

**O que acontece se o preço mudar depois da prévia?** O UPDATE exige o mesmo preço usado no carrinho. Um conflito preserva os itens. Atualize a quantidade do item no carrinho para carregar o preço atual e confira o checkout novamente.

**O que é REST neste projeto?** O recurso é produto. A URL identifica a coleção ou um item. O método HTTP expressa a operação, o JSON representa os dados e o código de status informa o resultado. Cada requisição administrativa carrega a credencial necessária.

**Por que não usar MongoDB só para ganhar bônus?** O problema demonstrado exige consistência entre várias linhas de estoque, e o projeto já usa InnoDB. O grupo pode explicar o custo de manter dois bancos e justificar a escolha de concentrar esforço em testes e segurança.

## Mostre os relacionamentos

Abra Meus pedidos depois de confirmar uma compra. Mostre as linhas pertencentes ao mesmo pedido e o pagamento único. Em PedidoDAOTest, abra pagamentoUnico e rollback. A primeira prova vem da restrição de chave do banco e a segunda observa o saldo do produto depois da falha. Consulte [o modelo e a suíte da M2](modelo-e-testes.md).

## Antes da apresentação

- Rode o fluxo completo em um banco de demonstração e confira os relatórios do Maven.
- Abra a conta em duas janelas privadas independentes para observar a disputa pela última unidade ou execute o script de integração.
- Guarde o resultado do build realmente executado pelo grupo e o endereço do commit apresentado. Mencione quais partes foram desenvolvidas com assistência de IA conforme a orientação da disciplina.
- Faça uma mudança pequena para demonstrar compreensão: altere localmente uma tarifa em Tarifas.java e preveja quais testes precisarão de novo valor esperado. Restaure o valor antes da apresentação caso queira seguir os números do roteiro.
