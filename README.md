# G10 Store | E-commerce Java

Projeto acadêmico de **Kauan Domingos e Nicollas Pessoa**. A aplicação simula a compra de periféricos com pagamento PIX demonstrativo. O usuário pesquisa produtos, altera o carrinho, escolhe a entrega, os seguros e a embalagem e imprime o comprovante. O catálogo também pode ser administrado por uma API JSON.

## Comece por aqui

| Para fazer o quê | Abra |
|---|---|
| Rodar a loja e configurar o IntelliJ | Instruções abaixo |
| Entender o que mudou desde a primeira entrega | [Revisão do original](docs/revisao.md) |
| Estudar entidades, atributos e testes da Aula 13 | [Modelo e testes da M2](docs/modelo-e-testes.md) |
| Localizar e explicar cada padrão | [Padrões de projeto](docs/padroes.md) |
| Ver os diagramas UML | [Classes editável no draw.io](docs/G10-classes.drawio) · [Sequência editável no draw.io](docs/G10-sequencia.drawio) · [Diagramas comentados](docs/diagramas.md) |
| Ensaiar a demonstração e perguntas do professor | [Roteiro da dupla com arquivos, linhas e testes](docs/roteiro-dupla.md) · [Guia de estudo](docs/estudo.md) |
| Consultar o contrato HTTP da API | [OpenAPI 3](endpoints.yaml) |

### Execução local pelo IntelliJ IDEA

1. Abra a pasta G10 que contém o pom.xml. Importe como projeto Maven e selecione JDK 17 no Project SDK e no executor do Maven.
2. Abra a conexão MySQL de localhost na porta 3307 no Workbench, selecione **g10_entrega2** como esquema padrão e confirme com `SELECT DATABASE(), @@port;`. Para atualizar a base da entrega anterior, faça backup e execute **somente** [sql/03-pedidos.sql](sql/03-pedidos.sql) com uma conta autorizada a criar tabelas. O script acrescenta pedido, pedido_item e pagamento. Confira que o usuário da aplicação tem SELECT e INSERT nessas tabelas e mantém as permissões anteriores para cliente e produto. Esta etapa também vale para volumes Docker que já existiam. Em uma base isolada inteiramente nova, use 01-schema.sql, os dados opcionais de 02-demo.sql e a migração 03, nessa ordem.
3. Na janela Maven, execute os objetivos `clean` e `verify` (ou `mvn clean verify` pelo terminal). O Maven roda os testes de domínio, serviço e JDBC isolado e gera `target/g10.war`.
4. Em Run → Edit Configurations, adicione Tomcat Server → Local e selecione Apache Tomcat 9. Em Deployment adicione o artefato WAR do projeto com contexto /g10. O projeto usa javax.servlet.
5. Em Environment variables da configuração **do Tomcat**, informe as variáveis da tabela. Reinicie o Tomcat e abra [a tela de login](http://localhost:8080/g10/login.jsp).

| Variável | Configuração local |
|---|---|
| G10_DB_URL | jdbc:mysql://localhost:3307/g10_entrega2 |
| G10_DB_USER | Usuário existente com acesso à base |
| G10_DB_PASSWORD | Senha desse usuário, informada apenas no ambiente local |
| G10_ADMIN_TOKEN | Token opcional para gravação pela API de produtos |

**Erro “Configure G10_DB_PASSWORD”.** Conexao.java emite essa mensagem quando o processo do Tomcat recebe a variável ausente ou em branco. Preencha o valor na configuração local de execução do Tomcat e pare e inicie o servidor. Uma variável definida somente no terminal do Maven ou em um arquivo .env do Compose não chega automaticamente ao Tomcat iniciado pelo IntelliJ. Mantenha as credenciais fora dos arquivos compartilhados da IDE e do repositório.

Se a edição do IntelliJ não oferecer Tomcat Server, compile pelo Maven da IDE, copie target/g10.war para webapps do Tomcat e execute bin\catalina.bat run em um terminal com as variáveis configuradas.

## Frete e embalagem

As tarifas demonstrativas ficam em src/main/java/compra/Tarifas.java. Todos os valores são em reais e cobrados uma vez por pedido.

| Entrega ou adicional | Valor |
|---|---:|
| Normal | 10,00 |
| Expressa | 20,00 |
| Seguro contra quedas | 3,00 |
| Seguro contra roubos | 7,00 |
| Embalagem padrão | 0,00 |
| Embalagem para presente | 5,00 |

No carrinho, a entrega inicial é normal, sem seguros. Alterar a entrega ou marcar um seguro atualiza a prévia. O botão Atualizar entrega também funciona sem JavaScript. No checkout, a escolha da embalagem atualiza o total do PIX simulado. O comprovante registra os produtos, a modalidade de entrega, cada seguro contratado e a embalagem.

## Docker e integração contínua

O [Dockerfile](Dockerfile) executa `mvn clean verify` com Java 17 e instala o WAR no Tomcat 9. O [Compose](compose.yaml) inicia a aplicação e um MySQL isolado. Para executar essa alternativa, configure `G10_DB_PASSWORD` e `G10_DB_ROOT_PASSWORD` no ambiente e rode `docker compose up -d --build` na pasta do projeto. Para testar a escrita na API, configure também `G10_ADMIN_TOKEN`. O [workflow do GitHub Actions](.github/workflows/build.yml) compila o projeto e executa o teste HTTP nesse ambiente.

## Rotas da aplicação

| Método e caminho (após /g10) | Entrada e resultado |
|---|---|
| GET /login.jsp ou /cadastro.jsp | Abre formulário e cria token CSRF |
| POST /cadastro | nome, email, senha, confirmarSenha; cria conta |
| POST /login e POST /sair | Autentica com email e senha ou encerra a sessão |
| GET /produtos?busca=mouse | Catálogo da loja com pesquisa |
| GET /carrinho e POST /carrinho | Exibe o carrinho ou executa adicionar, atualizar e remover; produtoId e, ao atualizar, quantidade. A ação entrega recebe tipoFrete (normal/expresso) e os opcionais quedas e roubos (sim) |
| GET /checkout | Prévia com o frete selecionado, os dois totais de embalagem e identificador da confirmação |
| POST /finalizarCompra | checkoutId e modalidade padrao/presente; grava pedido, itens, baixa e pagamento em uma transação e disponibiliza o comprovante |
| GET /pedidos | Histórico da conta autenticada, com itens, modalidade de entrega e pagamento |
| GET /compraSucesso.jsp e /comprovante.jsp | Confirmação e impressão do recibo |
| GET /redefinirSenha.jsp e POST /redefinirSenha | Sessão autenticada; senha atual, nova e confirmação |

Os formulários POST incluem `csrf`. A aplicação usa redirecionamento após o POST. Abrir uma página protegida sem sessão redireciona para o login. O último comprovante fica disponível até sair, expirar a sessão ou concluir a próxima compra.

## API de produtos

Os caminhos da tabela são relativos ao contexto `/g10`. Por exemplo, o catálogo local está em [GET /g10/api/produtos](http://localhost:8080/g10/api/produtos). GET é público. Cada POST, PUT ou DELETE exige o cabeçalho `Authorization: Bearer <token>`. A API ignora a sessão do navegador. As gravações com corpo exigem `Content-Type: application/json`.

| Método | Recurso | Sucesso |
|---|---|---|
| GET | /api/produtos?busca=mouse | 200 e lista (pode estar vazia) |
| GET | /api/produtos/{id} | 200 e produto |
| POST | /api/produtos | 201, produto criado e cabeçalho Location |
| PUT | /api/produtos/{id} | 204, substitui os dados editáveis |
| DELETE | /api/produtos/{id} | 204 |
| OPTIONS | coleção ou item | 204 e métodos em Allow |

Exemplo de corpo para POST ou PUT:

```json
{"nome":"Mouse USB","descricao":"Mouse da bancada","preco":89.90,"estoque":8,"imagem":"mouse.png"}
```

No PowerShell, explore a leitura com `Invoke-RestMethod 'http://localhost:8080/g10/api/produtos?busca=mouse'`. Para cadastrar um produto de demonstração:

```powershell
$base = 'http://localhost:8080/g10/api/produtos'
$headers = @{ Authorization = "Bearer $env:G10_ADMIN_TOKEN" }
$produto = @{nome='Mouse USB'; descricao='Mouse da bancada'; preco=89.90; estoque=8; imagem='mouse.png'}
Invoke-RestMethod -Uri $base -Method Post -Headers $headers -ContentType 'application/json' -Body ($produto | ConvertTo-Json)
```

Confira os erros 400 (dados), 401 (credencial), 404 (recurso), 405 (método), 413 (tamanho), 415 (tipo de conteúdo) e 500 (falha interna) em `endpoints.yaml`.

## Testar e publicar a versão do grupo

- **JUnit** · 33 métodos de teste em sete classes. Execute o pacote estudo no IntelliJ ou mvn clean verify pelo Maven. Consulte [modelo e testes](docs/modelo-e-testes.md).
- **Integração** · Somente em um Tomcat dedicado, conectado a uma **instância isolada de demonstração**, configure G10_BASE_URL com a URL desse Tomcat, G10_TESTE_ISOLADO=sim e o mesmo `G10_ADMIN_TOKEN` do Tomcat e execute `python scripts/verificar_fluxo.py` (Python 3). O teste cria duas contas com e-mails @example.invalid, cria dois produtos temporários e os remove ao terminar. As contas e o pedido de teste, com seus itens e pagamento, permanecem na base de demonstração.
- **Estrutura no GitHub** · Coloque o conteúdo da pasta que contém `pom.xml` na raiz do repositório, incluindo `.github`, `.gitignore`, os fontes e a documentação. O workflow executa o Maven e o Compose a partir dessa raiz. Exclua da entrega configurações privadas da IDE, arquivos `.env` e artefatos gerados em `target/`.

## Validação em 24/11/2026

O comando mvn clean verify gerou target/g10.war com alvo Java 17, executando em JVM 21. Os 33 testes passaram, sem erros, falhas ou testes pulados. A integração HTTP passou no Tomcat 9.0.109 com MySQL 8.0 na porta isolada 34337, incluindo histórico por cliente e rollback. A migração 03 foi aplicada duas vezes nessa base. O MySQL principal da porta 3307 ficou fora dos testes. A execução pela interface do IntelliJ, a JVM 17 e o Compose não foram exercitados nessa rodada.
