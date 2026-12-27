# Electronics API

API REST para gerenciamento de produtos eletrônicos, desenvolvida como solução para o desafio técnico Back-end Java da DoroTech.

![Java](https://img.shields.io/badge/Java-21-orange)
![Quarkus](https://img.shields.io/badge/Quarkus-4.0.2.1-blue)
![DynamoDB](https://img.shields.io/badge/DynamoDB-NoSQL-blue)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED)
![Tests](https://img.shields.io/badge/Tests-29%20passed-brightgreen)
![Status](https://img.shields.io/badge/Status-Concluido-brightgreen)

## 1. Projeto

O Electronics API é uma aplicação back-end desenvolvida em Java com Quarkus, destinada ao gerenciamento de produtos eletrônicos por meio de uma API REST integrada ao banco de dados NoSQL DynamoDB.

O projeto foi organizado em camadas para separar as responsabilidades da aplicação, facilitar a manutenção do código e permitir a evolução das funcionalidades.

A aplicação utiliza Docker Compose para proporcionar um ambiente local reproduzível, com inicialização automática do banco de dados e persistência das informações.

### Funcionalidades

- Cadastrar produtos.
- Listar todos os produtos cadastrados.
- Consultar um produto específico pelo ID.
- Atualizar os dados de um produto.
- Excluir produtos.
- Validar os dados recebidos pela API.
- Gerar identificadores únicos utilizando UUID.
- Tratar exceções de produtos inexistentes.
- Persistir os dados no DynamoDB.
- Criar automaticamente a tabela durante a inicialização.
- Disponibilizar documentação OpenAPI.
- Executar testes automatizados.

### Regras de negócio

| Campo | Tipo | Regra |
|---|---|---|
| id | String | Identificador UUID gerado automaticamente |
| name | String | Obrigatório e não pode estar vazio |
| description | String | Obrigatório e não pode estar vazio |
| price | BigDecimal | Obrigatório e maior que zero |
| amount | Integer | Obrigatório e maior ou igual a zero |

A utilização de `BigDecimal` permite trabalhar com valores monetários utilizando precisão decimal.

A quantidade zero é permitida para representar produtos sem estoque.

A atualização e a exclusão utilizam operações condicionais no DynamoDB, evitando que registros inexistentes sejam atualizados ou excluídos indevidamente.

## 2. Arquitetura

A aplicação segue uma arquitetura em camadas, com separação entre a interface HTTP, a lógica da aplicação e a persistência dos dados.

```mermaid
flowchart TD
    A[Cliente HTTP / Postman] --> B[ProdutoResource]
    B --> C[ProdutoService]
    C --> D[ProdutoRepository]
    D --> E[(DynamoDB)]

    F[DTOs e Bean Validation] --> B
    C --> G[Tratamento de Excecoes]
    G --> H[Resposta HTTP]
    I[DynamoDbConfig] --> E
    J[DynamoDbInitializer] --> E
```

### Responsabilidades

| Camada | Responsabilidade |
|---|---|
| Resource | Receber requisições HTTP e retornar respostas |
| Service | Gerenciar a lógica da aplicação e conversão dos objetos |
| Repository | Executar operações de persistência no DynamoDB |
| Model | Representar a entidade Produto |
| DTO | Padronizar os dados de entrada e saída |
| Exception | Tratar exceções e respostas HTTP |
| Config | Configurar o cliente DynamoDB e inicializar a tabela |

Foi utilizado o padrão Repository para separar a lógica da aplicação das operações de acesso ao banco de dados.

### Estrutura de diretórios

```text
dorotech-java-test/
├── .mvn/
├── src/
│   ├── main/
│   │   ├── docker/
│   │   │   └── Dockerfile.jvm
│   │   ├── java/br/com/eduardotaveira/
│   │   │   ├── config/
│   │   │   ├── dto/
│   │   │   ├── exception/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── resource/
│   │   │   └── service/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/br/com/eduardotaveira/
│           ├── config/
│           └── resource/
├── .dockerignore
├── .gitattributes
├── .gitignore
├── compose.yaml
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## 3. Tecnologias

| Tecnologia | Versão | Finalidade |
|---|---|---|
| Java | 21 | Linguagem de desenvolvimento |
| Quarkus | 4.0.2.1 | Framework back-end |
| AWS SDK for Java | 2.61.7 | Comunicação com o DynamoDB |
| DynamoDB Local | 3.3.2 | Banco de dados NoSQL |
| Maven | Maven Wrapper | Gerenciamento de dependências e build |
| OpenAPI | 3.1.0 | Documentação da API |
| Docker | Docker Engine | Containerização da aplicação |
| Docker Compose | V2 | Orquestração do ambiente |
| JUnit | Gerenciada pelo Quarkus BOM | Testes automatizados |
| REST Assured | Gerenciada pelo Quarkus BOM | Testes HTTP |
| Git | — | Controle de versão |

### Documentação oficial

- [Java 21](https://docs.oracle.com/en/java/javase/21/)
- [Quarkus](https://quarkus.io/guides/)
- [AWS SDK for Java](https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/home.html)
- [Amazon DynamoDB](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/Introduction.html)
- [DynamoDB Local](https://docs.aws.amazon.com/pt_br/amazondynamodb/latest/developerguide/DynamoDBLocal.DownloadingAndRunning.html)
- [Apache Maven](https://maven.apache.org/)
- [Docker Compose](https://docs.docker.com/compose/)
- [JUnit](https://junit.org/)
- [REST Assured](https://rest-assured.io/)
- [OpenAPI](https://spec.openapis.org/oas/v3.1.0)
- [Git](https://git-scm.com/doc)

### Dependências utilizadas

| Dependência | Justificativa |
|---|---|
| quarkus-rest-jackson | Implementação da API REST e serialização JSON |
| quarkus-hibernate-validator | Validação dos dados recebidos |
| quarkus-smallrye-openapi | Documentação OpenAPI e Swagger UI |
| quarkus-arc | Injeção de dependências |
| software.amazon.awssdk:dynamodb | Operações no banco de dados DynamoDB |
| quarkus-junit | Integração dos testes com o Quarkus |
| rest-assured | Testes automatizados dos endpoints HTTP |

As dependências são gerenciadas pelo Maven, utilizando os BOMs do Quarkus e do AWS SDK.

## 4. Como compilar e rodar

### Pré-requisitos

- JDK Java 21.
- Docker com Docker Compose V2.
- Git.
- Conexão com a internet para baixar as dependências e imagens iniciais.

Não é necessário possuir uma conta AWS para executar o projeto, pois o banco utilizado é o DynamoDB Local.

Também não é necessário instalar o Maven separadamente, pois o projeto disponibiliza o Maven Wrapper.

### 4.1. Clonar o repositório

```bash
git clone --branch Eduardo-Taveira https://github.com/Eduardo-Taveira/dorotech-java-test.git
cd dorotech-java-test
```

### 4.2. Iniciar o banco de dados

```bash
docker compose up -d dynamodb
```

O Docker Compose configura automaticamente a rede, o volume persistente e as permissões do diretório de armazenamento do DynamoDB.

### 4.3. Compilar e executar os testes

No Windows PowerShell:

```powershell
.\mvnw.cmd clean verify
```

No Linux ou macOS:

```bash
chmod +x mvnw
./mvnw clean verify
```

O banco de dados deve estar disponível antes da execução dos testes.

Resultado esperado:

```text
Tests run: 29, Failures: 0, Errors: 0, Skipped: 0

BUILD SUCCESS
```

### 4.4. Iniciar a aplicação com Docker

Após a compilação:

```bash
docker compose up -d --build
```

Verificar os containers:

```bash
docker compose ps -a
```

Acompanhar a inicialização da aplicação:

```bash
docker compose logs -f api
```

Aguarde a confirmação de que o Quarkus está escutando na porta 8080 antes de realizar as requisições.

Pressione Ctrl+C para sair da visualização dos logs. Isso não interrompe os containers iniciados em segundo plano.

### Endereços disponíveis

| Serviço | Endereço |
|---|---|
| API REST | http://localhost:8080 |
| Produtos | http://localhost:8080/products |
| OpenAPI | http://localhost:8080/q/openapi |
| DynamoDB Local | http://localhost:8000 |

Em uma instalação nova, o endpoint de listagem deve retornar um array vazio:

```json
[]
```

### 4.5. Executar em modo de desenvolvimento

Para executar o Quarkus localmente com Live Coding, interrompa somente o container da API e mantenha o banco em funcionamento.

```bash
docker compose stop api
docker compose up -d dynamodb
```

No Windows:

```powershell
.\mvnw.cmd quarkus:dev
```

No Linux ou macOS:

```bash
./mvnw quarkus:dev
```

A documentação interativa Swagger UI estará disponível no modo de desenvolvimento:

http://localhost:8080/q/swagger-ui

### 4.6. Encerrar o ambiente

```bash
docker compose down
```

Esse comando remove os containers e a rede do projeto, preservando o volume de dados.

Para iniciar novamente:

```bash
docker compose up -d
```

**Atenção:** o comando `docker compose down -v` remove também o volume persistente e ocasiona a exclusão dos dados armazenados localmente.

## 5. Banco de dados

O projeto utiliza o DynamoDB Local como banco de dados NoSQL.

Durante a inicialização, a aplicação verifica se a tabela existe. Caso não exista, realiza a criação automaticamente.

### Estrutura da tabela

- Nome: `products`
- Partition Key: `id`
- Tipo da chave: String

| Atributo | Tipo DynamoDB | Descrição |
|---|---|---|
| id | S | Identificador único |
| name | S | Nome do produto |
| description | S | Descrição do produto |
| price | N | Preço do produto |
| amount | N | Quantidade em estoque |

Os dados são armazenados em um volume Docker persistente denominado `dynamodb-data`, permitindo preservar os registros mesmo após a recriação dos containers.

### Configurações

| Propriedade | Valor padrão |
|---|---|
| app.dynamodb.endpoint | http://127.0.0.1:8000 |
| app.dynamodb.region | us-east-1 |
| app.dynamodb.table-name | products |
| app.dynamodb.access-key | local |
| app.dynamodb.secret-key | local |

No ambiente Docker, a variável `DYNAMODB_ENDPOINT` direciona a aplicação para o endereço interno:

```text
http://dynamodb:8000
```

As credenciais utilizadas são fictícias e destinadas exclusivamente ao ambiente local de desenvolvimento.

O projeto não utiliza credenciais reais da AWS e não realiza implantação na nuvem.

## 6. Endpoints da API

Base URL:

```text
http://localhost:8080
```

| Método | Endpoint | Descrição | Sucesso |
|---|---|---|---|
| POST | /products | Cadastrar produto | 201 Created |
| GET | /products | Listar produtos | 200 OK |
| GET | /products/{id} | Buscar produto por ID | 200 OK |
| PUT | /products/{id} | Atualizar produto | 200 OK |
| DELETE | /products/{id} | Excluir produto | 204 No Content |

### 6.1. Cadastrar produto

```http
POST /products
Content-Type: application/json
```

Corpo da requisição:

```json
{
  "name": "Mouse Logitech G305",
  "description": "Mouse gamer sem fio",
  "price": 199.90,
  "amount": 25
}
```

Resposta de exemplo — HTTP 201 Created:

```json
{
  "id": "363af322-58e4-409a-84f4-1bb9b39e0398",
  "name": "Mouse Logitech G305",
  "description": "Mouse gamer sem fio",
  "price": 199.90,
  "amount": 25
}
```

O identificador é gerado automaticamente pela aplicação.

A resposta também disponibiliza o cabeçalho Location com a URI do produto cadastrado.

### 6.2. Listar produtos

```http
GET /products
```

Resposta de exemplo — HTTP 200 OK:

```json
[
  {
    "id": "363af322-58e4-409a-84f4-1bb9b39e0398",
    "name": "Mouse Logitech G305",
    "description": "Mouse gamer sem fio",
    "price": 199.90,
    "amount": 25
  }
]
```

### 6.3. Buscar produto por ID

```http
GET /products/363af322-58e4-409a-84f4-1bb9b39e0398
```

Retorna os dados do produto correspondente ao identificador informado.

Caso o produto não exista, retorna HTTP 404 Not Found.

### 6.4. Atualizar produto

```http
PUT /products/363af322-58e4-409a-84f4-1bb9b39e0398
Content-Type: application/json
```

Corpo da requisição:

```json
{
  "name": "Mouse Logitech G305",
  "description": "Mouse gamer sem fio",
  "price": 209.90,
  "amount": 30
}
```

Resposta de exemplo — HTTP 200 OK:

```json
{
  "id": "363af322-58e4-409a-84f4-1bb9b39e0398",
  "name": "Mouse Logitech G305",
  "description": "Mouse gamer sem fio",
  "price": 209.90,
  "amount": 30
}
```

### 6.5. Excluir produto

```http
DELETE /products/363af322-58e4-409a-84f4-1bb9b39e0398
```

Resposta esperada:

```text
HTTP 204 No Content
```

A operação não retorna corpo na resposta.

Caso o produto não exista ou já tenha sido excluído, retorna HTTP 404 Not Found.

### Compatibilidade de campos

Além dos nomes em inglês definidos no desafio, a aplicação aceita os seguintes aliases em português nas requisições:

| Campo oficial | Alias |
|---|---|
| name | nome |
| description | descricao |
| price | preco |
| amount | quantidade |

As respostas permanecem padronizadas com os campos em inglês.

## 7. Tratamento de erros

A aplicação utiliza Bean Validation para validação dos dados e um ExceptionMapper personalizado para produtos inexistentes.

### Códigos HTTP

| Código | Significado |
|---|---|
| 200 | Operação realizada com sucesso |
| 201 | Produto criado com sucesso |
| 204 | Produto excluído com sucesso |
| 400 | Dados inválidos |
| 404 | Produto não encontrado |

### Exemplo de dados inválidos

Requisição:

```json
{
  "name": "Mouse Logitech",
  "description": "Mouse sem fio",
  "price": -100,
  "amount": 10
}
```

Resposta: HTTP 400 Bad Request.

O preço deve ser maior que zero.

### Exemplo de produto inexistente

```http
GET /products/123
```

Resposta — HTTP 404 Not Found:

```json
{
  "status": 404,
  "erro": "Produto nao encontrado",
  "mensagem": "Produto nao encontrado com o ID: 123"
}
```

## 8. Testes automatizados

O projeto possui 29 testes automatizados de integração, desenvolvidos utilizando JUnit, Quarkus e REST Assured.

| Classe de teste | Quantidade |
|---|---:|
| DynamoDbIntegrationTest | 2 |
| ProdutoResourceTest | 10 |
| ProdutoListagemTest | 2 |
| ProdutoBuscaTest | 2 |
| ProdutoAtualizacaoTest | 9 |
| ProdutoExclusaoTest | 4 |
| Total | 29 |

### Cenários validados

- Inicialização e disponibilidade do DynamoDB.
- Cadastro de produtos.
- Validação de campos obrigatórios.
- Preços negativos e iguais a zero.
- Quantidades negativas.
- Quantidade zero.
- Listagem com e sem produtos.
- Consulta por ID.
- Atualização de produtos.
- Persistência das alterações.
- Exclusão de produtos.
- Tratamento de registros inexistentes.
- Preservação dos demais registros durante a exclusão.

### Isolamento dos testes

Os testes utilizam tabelas independentes:

- `products-test`
- `products-list-test`

Dessa forma, os dados da tabela principal `products` não são utilizados pelos testes automatizados.

### Executar somente os testes

Com o DynamoDB Local disponível:

Windows:

```powershell
.\mvnw.cmd test
```

Linux ou macOS:

```bash
./mvnw test
```

### Resultado da última validação

```text
Tests run: 29
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

A suíte executada pelo Maven Surefire foi integralmente aprovada.

Também foi realizada uma validação em uma cópia independente do repositório, utilizando um novo volume Docker.

Foram confirmados:

- Compilação a partir do código versionado.
- Criação automática das tabelas.
- Execução dos 29 testes automatizados.
- Inicialização da API em container.
- Persistência após remoção e recriação dos containers.

## 9. Documentação da API

A documentação foi implementada utilizando SmallRye OpenAPI.

No ambiente Docker:

```text
http://localhost:8080/q/openapi
```

Em modo de desenvolvimento, a interface Swagger UI está disponível em:

```text
http://localhost:8080/q/swagger-ui
```

A documentação apresenta os endpoints, schemas de entrada e saída e os principais códigos HTTP da aplicação.

## 10. Versionamento

O desenvolvimento foi organizado utilizando branches específicas para configuração da infraestrutura, integração com o banco, funcionalidades CRUD e documentação.

Os commits foram realizados de forma incremental, utilizando prefixos como:

- `chore:` — configurações e infraestrutura.
- `feat:` — implementação de funcionalidades.
- `docs:` — documentação.

As funcionalidades foram integradas à branch `developer`, mantendo o histórico de desenvolvimento.

A branch `Eduardo-Taveira` é destinada à entrega final do desafio.

## 11. Considerações finais

O projeto atende aos requisitos obrigatórios do desafio técnico, contemplando o CRUD completo de produtos eletrônicos, persistência em banco de dados NoSQL e documentação da aplicação.

Como diferenciais, foram utilizados Quarkus, DynamoDB Local, Docker Compose, arquitetura em camadas, tratamento de exceções e testes automatizados.

A solução prioriza organização, simplicidade, manutenção do código e facilidade de reprodução do ambiente.

## Autor

Eduardo Alves Taveira

Desafio técnico Back-end Java — DoroTech.

- [GitHub](https://github.com/Eduardo-Taveira)
- [LinkedIn](https://www.linkedin.com/in/eduardo-taveira2006/)