# Instruções para Executar o Projeto

O projeto utiliza Docker e Docker Compose para facilitar a configuração do ambiente. 
Siga as instruções abaixo para executar o projeto localmente.

> Observação: Como foi enviado o projeto no formato zip, apenas navegue até o diretório raiz do projeto
e siga a partir do passo 3.

## Requisitos
Antes de executar o projeto, certifique-se de ter os seguintes requisitos instalados:
- Docker
- Docker Compose

## Passos para Executar
1. Clone o repositório do projeto:
```bash
   git clone git@github.com:bccalegari/product-comparison.git
```

2. Navegue até o diretório do projeto:
```bash
   cd product-comparison
```

3. Suba o ambiente com Docker Compose:
```bash
   docker-compose up
```

4. Verifique o status da aplicação utilizando o endpoint de health check:
```
    http://localhost:8080/actuator/health
```

5. Acesse a documentação da API via Swagger UI:
```
   http://localhost:8080/swagger-ui.html
```