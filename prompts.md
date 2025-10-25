# Prompts Utilizados no Desenvolvimento

Este documento lista alguns exemplos de prompts que foram utilizados 
durante o desenvolvimento deste projeto.

Além disso, também foi utilizado ferramentas como GitHub Copilot em seu modo autocompletar
para auxiliar na escrita de código, testes e documentação.

## Prompt 1: Geração do arquivo `products.json`

O prompt utilizado para gerar o arquivo `products.json` com 50 produtos foi o seguinte:

```
Gere um JSON contendo uma lista de 50 produtos eletrônicos e gadgets para e-commerce, de tipos variados. Cada produto deve ter o seguinte formato:

- "id": UUID único (formato xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx)
- "name": nome do produto
- "image_url": URL fictícia de imagem representativa (ex.: "https://example.com/images/product.jpg")
- "description": descrição detalhada e realista do produto
- "price": preço em ponto flutuante (ex.: 79.99)
- "rating": avaliação média de 1.0 a 5.0
- "specifications": objeto contendo atributos relevantes e coerentes com o tipo de produto

Inclua produtos de categorias variadas.

As "specifications" devem conter atributos realistas de acordo com o tipo do produto.

O JSON deve ser uma lista completa de objetos seguindo exatamente o esquema acima, garantindo diversidade e coerência.
```

O resultado necessitou de algumas edições manuais para corrigir pequenos erros e garantir a coerência dos dados.

## Prompt 2: Geração do Dockerfile com Multistage Build
O prompt utilizado para gerar o `Dockerfile` com multistage build foi o seguinte:

```
Crie um Dockerfile para uma aplicação Java 25 usando Maven, com multi-stage build. No stage de build, 
compile e rode todos os testes. No stage de runtime, use JRE leve, copie o jar gerado, exponha a porta 8080 e 
configure o entrypoint para executar o jar. Inclua um health check baseado no endpoint do 
Spring Actuator (/actuator/health). O Dockerfile deve ser profissional, simples e o mais enxuto possível.
```

O resultado gerado atendeu bem às necessidades do projeto.

## Prompt 3: Auxílio na Construção da classe `JsonLoader`

O prompt utilizado para auxiliar na construção da classe `JsonLoader` foi o seguinte:

```
Preciso escrever um método Java que leia um arquivo JSON grande de forma incremental, sem carregar tudo na memória, 
realizando o parse com Jackson Object Mapper a medida que vai sendo carregado, e devolva uma Stream do tipo parseado.
```

O resultado gerado foi bastante útil, mas exigiu algumas adaptações para se adequar ao contexto específico do projeto.

## Prompt 4: Geração dos diagramas Mermaid.js
Os prompts utilizados para gerar os diagramas em Mermaid.js foram os seguintes:

### Visão Geral da Arquitetura da Aplicação

```
Crie um diagrama de fluxo em Mermaid mostrando a arquitetura de uma API de produtos. 
Inclua os seguintes componentes: Client, Controller, Service, Repository e Data Source (JSON). 
Mostre o fluxo de chamadas do cliente até a leitura do JSON. 
Use a sintaxe Mermaid para flowchart LR.

```
### Diagrama de Sequência - Listagem de Produtos

```
Crie um diagrama de sequência em Mermaid mostrando o fluxo de requisição GET /products em uma API de produtos. 
Inclua os seguintes atores e componentes: Client, ProductController, ProductService, ProductRepository, ProductJsonRepository, JsonLoader e DataSource. 
Mostre as interações de paginação, filtro, ordenação e a devolução de Stream<Product> e Page<Product> ao cliente. 
Use a sintaxe Mermaid sequenceDiagram.

```

### Diagrama de Sequência - Detalhes do Produto

```
Crie um diagrama de sequência em Mermaid mostrando o fluxo de requisição GET /product/{id} em uma API de produtos. 
Inclua Client, ProductController, ProductService, ProductRepository (Port), ProductJsonRepository (Adapter) e JsonLoader. 
Mostre como o produto é buscado, convertido em Stream e retornado como Optional<Product> até o cliente. 
Use a sintaxe Mermaid sequenceDiagram ou flowchart BT.
```

### Diagrama de Tratamento de Erros

```
Crie um diagrama de fluxo em Mermaid mostrando o tratamento de erros em uma API de produtos. 
Inclua ProductController, ProductService, ProductRepository, ProductJsonRepository, JsonLoader, ProductQueryProcessor e GlobalExceptionHandler. 
Mostre que todas as camadas podem lançar exceções que são capturadas pelo GlobalExceptionHandler e retornam ApiResponse.error(...) ao cliente. 
Use a sintaxe Mermaid graph TD.
```
O resultado gerado foi bastante satisfatório, necessitando apenas de pequenas correções manuais para ajustar detalhes específicos.

## Conclusão
Os prompts acima foram fundamentais para acelerar o desenvolvimento do projeto. Porém, é importante ressaltar que
os resultados gerados por IA geralmente requerem revisão e ajustes para garantir a qualidade e adequação ao contexto específico.

É muito importante utilizar IA como uma ferramenta de apoio, e não como substituto do conhecimento e julgamento humano,
portanto, é de suma importância a revisão crítica dos resultados gerados, assim como o conhecimento técnico para saber o que e como pedir à IA.

> Devemos sempre buscar fontes confiáveis e validar as informações geradas por IA, especialmente em contextos técnicos e profissionais.
> Como também entender o que está sendo gerado e como aquilo funciona, para evitar a dependência excessiva e garantir a qualidade do trabalho final.

Também foram utilizados outros prompts menores e específicos ao longo do desenvolvimento, mas os listados acima são os mais relevantes.

> A ferramenta mais utilizada foi o GitHub Copilot no modo autocompletar, que auxiliou na escrita de código, testes e documentação.