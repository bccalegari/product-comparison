# Product Comparison API

## Contexto Geral

Este projeto foi desenvolvido como parte de um teste técnico cujo objetivo é construir uma 
API backend simplificada para fornecer detalhes de produtos, de forma que possam ser 
utilizados em uma feature de comparação de itens.

O enunciado solicita:
- Um endpoint RESTful que retorne detalhes de produtos;
- Dados provenientes de arquivo local (JSON ou CSV, sem banco real);
- Boas práticas de arquitetura, testes, tratamento de erro e documentação;
- Opcionalmente, o uso de ferramentas de GenAI e IDEs inteligentes.

## Objetivo do Sistema

A API expõe informações de produtos (id, nome, descrição, imagem, preço, avaliação e especificações técnicas) 
para comparação.

Embora o teste cite apenas um endpoint, sem mencionar sobre paginação, filtros ou ordenação, a modelagem foi 
pensada para que a API possa:

- Retornar uma lista de produtos (GET /products);
    - Suporta paginação (page, size);
    - Suporta filtros (name, price_min, price_max, rating_min, specifications);
    - Suporta ordenação (sort_by: name, price, rating; sort_order: asc, desc).
- Retornar um produto específico (GET /products/{id}).

Assim, a API suporta tanto:

- Exploração e seleção de produtos via filtros, ordenação e paginação.
- O acesso direto a um produto específico. (Por exemplo, ao clicar em um produto na lista de resultados)


## Arquitetura

Foi adotada uma arquitetura em camadas, inspirada nos princípios da Clean Architecture e da 
Arquitetura Hexagonal (Ports and Adapters), porém aplicada de forma pragmática e simplificada devido ao 
escopo reduzido do projeto.
As camadas foram nomeadas de forma tradicional, Controller, Service e Repository, seguindo um estilo mais próximo 
do modelo MVC, sem perder a separação clara de responsabilidades.

### Visão Geral da Arquitetura da Aplicação

```mermaid
flowchart LR
    Client["Client"] --> Controller["Controller"]
    Controller --> Service["Service"]
    Service --> Repository["Repository"]
    Repository --> DataSource["Data Source (JSON)"]
```

### Diagrama de Sequência - Listagem de Produtos

```mermaid
sequenceDiagram
    Client->>ProductController: GET /products?page=1&size=10&sort_by=name&order=ASC
    ProductController->>ProductService: findAll(Pagination pagination, Filter filter, Sort sort)
    ProductService->>ProductRepository: findAll(Pagination pagination, Filter filter, Sort sort)
    ProductRepository->>ProductJsonRepository: findAll(Pagination pagination, Filter filter, Sort sort)
    ProductJsonRepository->>JsonLoader: execute(String path, Class<T> clazz)
    JsonLoader->>DataSource: Read JSON file
    DataSource-->>JsonLoader: Stream<Product>
    JsonLoader-->>ProductJsonRepository: Stream<Product>
    ProductJsonRepository->>ProductQueryProcessor: execute(Stream<Product>, Filter, Sort, Pagination)
    ProductQueryProcessor-->>ProductJsonRepository: "ProductQueryResult
    ProductService-->>ProductController: Page<Product>
    ProductController-->>Client: ResponseEntity<ApiResponse<List<Product>>>
```

### Diagrama de Sequência - Detalhes do Produto

```mermaid
sequenceDiagram
    Client->>ProductController: GET /product/{id}
    ProductController->>ProductService: findById(String id)
    ProductService->>ProductRepository: findById(String id)
    ProductRepository->>ProductJsonRepository: findById(String id)
    ProductJsonRepository->>JsonLoader: execute(String path, Class<T> clazz)
    JsonLoader->>DataSource: Read JSON file
    DataSource-->>JsonLoader: Stream<Product>
    JsonLoader-->>ProductJsonRepository: Stream<Product>
    ProductService-->>ProductController: Product
    ProductController-->>Client: ResponseEntity<ApiResponse<Product>>
    ProductJsonRepository-->>ProductService: Optional<Product>
```

### Diagrama de Tratamento de Erros

```mermaid
graph TD
  subgraph Main Flow
    B[ProductController] -.->|throws| X[GlobalExceptionHandler]
    C[ProductService] -.->|throws| X
    D[ProductRepository] -.->|throws| X
    E[ProductJsonRepository] -.->|throws| X
    F[JsonLoader] -.->|throws| X
    G[ProductQueryProcessor] -.->|throws| X
  end
  X -->|"ApiResponse.error(...)"| A[Client]
```

## Decisões Técnicas

Pelo tamanho e escopo reduzido do projeto, algumas decisões arquiteturais foram tomadas com foco em simplicidade e 
objetividade, evitando complexidade desnecessária. Entre elas:

- Arquitetura limpa (Clean Architecture) e padrões complexos: não foram aplicados, pois o sistema possui apenas um fluxo 
principal e uma entidade central, tornando desnecessário o uso de camadas adicionais, casos de uso ou abstrações genéricas.

- DDD (Domain-Driven Design): não foi adotado, já que o domínio é simples e composto basicamente pela entidade 
`Product`, sem regras de negócio complexas que justifiquem o modelo.

- DTOs (Data Transfer Objects): foram dispensados, uma vez que não há necessidade de mapeamento entre camadas ou 
transformação de dados — os modelos de domínio são simples e podem ser expostos diretamente na API de forma 
segura e clara.

Embora o projeto seja simples, muitos conceitos de arquitetura limpa foram aplicados de forma pragmática, 
priorizando clareza e manutenibilidade. Houve uma separação lógica entre as camadas de domínio, 
aplicação e infraestrutura, porém com uma estrutura de pastas mais enxuta e direta, inspirada no modelo MVC tradicional.

Também foram incorporados conceitos da Arquitetura Hexagonal (Ports and Adapters), por exemplo, a interface 
`ProductRepository` atua como o `Port`, enquanto sua implementação concreta `ProductJsonRepository` funciona como o 
`Adapter` responsável por ler os dados do arquivo JSON. Essa abordagem facilita a troca futura da fonte de 
dados (por exemplo, migrar de JSON para banco de dados relacional) sem impactar as demais camadas.

Além disso, o projeto segue princípios de boas práticas de código e design, como:

- **SRP (Single Responsibility Principle):** cada classe tem uma função clara e única.
- **DIP (Dependency Inversion):** serviços dependem de abstrações, não implementações concretas.
- **KISS & YAGNI:** prioriza simplicidade e evita abstrações desnecessárias.
- **Clean Code:** nomes claros, métodos curtos e responsabilidades bem definidas.

## Requisitos Funcionais Implementados

- **Listagem de produtos RESTful**
    - Suporte a paginação, filtros e ordenação diretamente na API.

- **Detalhes de produto específico**
    - Endpoint para retornar informações de um produto pelo seu ID.


- **Leitura eficiente dos dados**
    - Os produtos são carregados de um arquivo JSON local.
    - Utiliza **Stream API** para leitura sob demanda, evitando carregar todo o arquivo na memória e permitindo 
    paginação, filtros e ordenação diretamente durante a leitura.


- **Respostas padronizadas em JSON**
    - Estrutura consistente utilizando a classe `ApiResponse`, que encapsula:
        - Dados retornados (`data`)
        - Metadados da resposta (`meta`)
        - Informações de erro (`error`)


- **Tratamento de erros**
    - Exceções customizadas herdam de `ApiException`, definindo status HTTP e mensagem de erro padrão.
    - Exceções específicas, como `ProductNotFoundException`, sobrescrevem o status e mensagem quando necessário.
    - `GlobalExceptionHandler` captura todas as exceções e formata a resposta JSON de erro.


- **Validação de parâmetros de consulta**
    - Query parameters de paginação, filtros e ordenação são validados utilizando **Bean Validation**.
    - Garante que entradas inválidas sejam rejeitadas antes de processar a requisição.


## Requisitos Não Funcionais Implementados

- **Maturidade REST (Richardson Level 2)**
    - Uso de recursos (endpoints) bem definidos e estruturados.
    - Métodos HTTP adequados (GET) para cada operação.
    - Códigos de status HTTP apropriados para indicar sucesso ou falha das operações.
    - HATEOAS não implementado, pois o escopo do teste não exige navegação entre recursos e a simplicidade da API não justifica o nível 3.


- **Logging e rastreabilidade**
    - Logging estruturado com Trace-ID e Span-ID nos logs.
    - Rastreio de requisições via `X-Request-ID` nos headers HTTP, que corresponde ao Trace-ID dos logs.
    - Facilita monitoramento, depuração e futura integração com sistemas de tracing distribuído.


- **Monitoramento**
    - Uso do Spring Boot Actuator para health checks e métricas básicas da aplicação.


- **Contêineres**
    - Dockerfile e Docker Compose para facilitar implantação e execução da aplicação em contêineres.


- **Testes**
    - Testes unitários cobrindo os principais componentes do sistema.
    - Testes de integração para validar o funcionamento completo dos endpoints.


- **Documentação**
    - Documentação via Swagger/OpenAPI, permitindo fácil exploração e entendimento da API.


- **Configuração**
    - Path do arquivo JSON configurável via `application.properties`, sem necessidade de alterar código.
    - Configuração de build e dependências utilizando Maven.


- **Código e arquitetura**
    - Código limpo, modular e organizado, seguindo boas práticas de desenvolvimento.
    - Estrutura de projeto simples e direta, facilitando manutenção e evolução futura.

## Estrutura de Pastas

```
src/
├── main/java/com/mercadolivre/productcomparison/
│   ├── config/                 # Configurações da aplicação (GlobalExceptionHandler)
│   ├── controller/             # Controladores REST (endpoints)
│   ├── exception/              # Exceções customizadas
│   ├── model/                  # Modelos de domínio (Product, ApiResponse, Pagination, etc.)
│   ├── repository/             # Repositórios (interfaces, implementações, etc.)
│   ├── service/                # Serviços de negócio (ProductService)
│   └── ProductComparisonApplication.java  # Classe principal da aplicação
├── main/resources/
│   ├── application.properties  # Configurações da aplicação
│   └── products.json           # Arquivo JSON com dados de produtos
├── test/java/com/mercadolivre/productcomparison/
│   ├── controller/             # Testes de integração dos controladores REST
│   ├── repository/             # Testes dos repositórios
│   └── service/                # Testes dos serviços de negócio
└── test/resources/
    ├── invalid-products.json   # Arquivo JSON com dados inválidos para testes
    └── test-products.json      # Arquivo JSON com dados de produtos para testes
```

## Tecnologias Utilizadas

- Java 25
- Spring Boot 3.5.7
- Spring Web
- Spring Validation
- Spring Boot Actuator
- Spring Test
- Jackson
- Swagger/OpenAPI
- Micrometer Tracing
- SLF4J e Logback
- JUnit 5
- Mockito
- Docker
- Docker Compose
- Lombok
- Maven

## API

Por padrão, a API sobe na porta `8080` e o path base é `/`.

### Health Check
A API expõe um endpoint de health check via Spring Boot Actuator:
``` bash
curl -X GET http://localhost:8080/actuator/health
```

### Documentação Swagger/OpenAPI
A API está documentada via Swagger/OpenAPI e pode ser acessada em:
```
http://localhost:8080/swagger-ui.html
```

### Padrão de Resposta

Todas as respostas da API seguem o padrão definido pela classe genérica `ApiResponse<T>`, que encapsula:
- `data`: o payload da resposta (do tipo genérico T), podendo ser um objeto, lista ou nulo.
- `meta`: metadados adicionais, como paginação
- `error`: informações de erro, se houver

```json
{
  "data": null,
  "meta": {
    "page": 0,
    "size": 0,
    "total_filtered_items": 0,
    "total_items": 0,
    "total_pages": 0
  },
  "error": {
    "status": 0,
    "message": "string",
    "timestamp": "2025-10-24T22:19:18.490Z"
  }
}
```

### Documentação dos Endpoints

#### 1. Listar Produtos

- **Endpoint:** `GET /products`

*Query Parameters**

| Parâmetro        | Tipo      | Obrigatório | Descrição                                                        |
|------------------|-----------|-------------|------------------------------------------------------------------|
| `page`           | integer   | Não         | Número da página (padrão: 1)                                     |
| `size`           | integer   | Não         | Tamanho da página (padrão: 10)                                   |
| `price_min`      | double    | Não         | Preço mínimo para filtrar                                        |
| `price_max`      | double    | Não         | Preço máximo para filtrar                                        |
| `rating_min`     | double    | Não         | Avaliação mínima para filtrar                                    |
| `specifications` | string    | Não         | Filtro por especificações, formato `key1=value1,key2=value2`     |
| `sort_by`        | string    | Não         | Campo para ordenação (`name`, `price`, `rating`, padrão: `name`) |
| `sort_order`     | string    | Não         | Ordem de ordenação (`asc`, `desc`, padrão: `asc`)                |

#### Respostas Possíveis

- `200 OK` – Lista de produtos retornada com sucesso.
- `400 Bad Request` – Parâmetros inválidos.
- `500 Internal Server Error` – Erro interno do servidor (ex.: falha ao ler o arquivo).

#### Exemplo de Resposta

```json
{
  "data": [
    {
      "id": "123",
      "name": "Notebook Gamer",
      "image_url": "https://example.com/images/notebook.jpg",
      "description": "Notebook de alto desempenho",
      "price": 5999.90,
      "rating": 4.5,
      "specifications": {
        "cpu": "Intel i7",
        "ram": "16GB",
        "storage": "512GB SSD"
      }
    }
  ],
  "meta": {
    "page": 1,
    "size": 10,
    "total_filtered_items": 1,
    "total_items": 50,
    "total_pages": 5
  },
  "error": null
}
```

### 2. Obter Detalhes do Produto

- **Endpoint:** `GET /products/{id}`

#### Path Parameter

| Parâmetro | Tipo   | Obrigatório | Descrição                  |
|-----------|--------|-------------|----------------------------|
| `id`      | string | Sim         | ID do produto a ser obtido |

#### Respostas Possíveis

- `200 OK` – Produto encontrado.
- `404 Not Found` – Produto não encontrado.
- `500 Internal Server Error` – Erro interno do servidor (ex.: falha ao ler o arquivo).

#### Exemplo de Resposta

```json
{
  "data": {
    "id": "123",
    "name": "Notebook Gamer",
    "image_url": "https://example.com/images/notebook.jpg",
    "description": "Notebook de alto desempenho",
    "price": 5999.90,
    "rating": 4.5,
    "specifications": {
      "cpu": "Intel i7",
      "ram": "16GB",
      "storage": "512GB SSD"
    }
  },
  "meta": null,
  "error": null
}
```

## Ferramentas de Produtividade
Durante o desenvolvimento, foram utilizadas ferramentas de GenAI para:
- Auxiliar na escrita dos testes e da documentação.
- Criar diagramas arquiteturais com mermaid.js.
- Gerar sugestões de código e refatorações.
- Escrita de códigos para componentes específicos, tais como:
  - `JsonLoader`: para leitura eficiente do arquivo JSON utilizando Stream API, sem carregar tudo na memória.
- Sugerir boas práticas de arquitetura.

> Observação: Todo o código gerado por ferramentas de GenAI foi revisado, adaptado e 
testado manualmente para garantir qualidade, aderência aos requisitos e boas práticas.

**Exemplos de prompts utilizados:** veja `prompts.md`.

## Executando a Aplicação

Para executar a aplicação localmente, siga as instruções abaixo.

> Observação: Como foi enviado o projeto no formato zip, apenas navegue até o diretório raiz do projeto
e siga a partir do passo 3.

### Pré-requisitos
- Docker e Docker Compose instalados.

### Passos para Executar
1. Clone o repositório:
 ```bash
    git clone git@github.com:bccalegari/product-comparison.git
```

2. Navegue até o diretório do projeto:
 ```bash
  cd product-comparison
```

3. Suba o ambiente com Docker Compose:

> Observação: A porta padrão é `8080`. Caso queira alterar, modifique o arquivo `compose.yml`.

 ```bash
  docker compose up
```

Para instruções mais detalhadas, veja o arquivo `run.md`.

## Considerações Finais
Este projeto foi desenvolvido com foco em simplicidade, clareza e boas práticas de arquitetura,
visando atender aos requisitos do teste técnico de forma eficiente e profissional. A estrutura modular
e o código limpo facilitam a manutenção e evolução futura da aplicação.