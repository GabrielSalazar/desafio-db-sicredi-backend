# Desafio QE Sicredi – Testes de API

Testes automatizados da API de produtos eletrônicos do desafio técnico de QE do Sicredi, servida pela [DummyJSON](https://dummyjson.com). Os testes verificam se a API funciona **conforme a documentação do desafio**, cobrindo os fluxos principais e os de exceção. Este README traz como executar, a estratégia e o plano de testes, os bugs encontrados e as sugestões de melhoria.

| Item | Detalhe |
|------|---------|
| Linguagem / build | Java 17, Maven |
| Testes de API | REST Assured 5.5 + JUnit 5.11 |
| Relatório | Allure 2.29, com request e response anexados a cada teste |
| Pipeline | GitHub Actions (`.github/workflows/tests.yml`) |
| API testada | `https://dummyjson.com` |

## Requisitos do desafio

| Requisito | Tipo | Onde está atendido |
|-----------|------|--------------------|
| Código e documentação na branch `main` | Obrigatório | Este repositório, branch `main` |
| Linguagem Java | Obrigatório | Java 17 com REST Assured e JUnit 5 |
| Boas práticas de desenvolvimento | Obrigatório | Seções [Estrutura](#estrutura) e [Estratégia de testes](#estratégia-de-testes) |
| Cobertura funcional, incluindo fluxos de exceção | Obrigatório | Os 7 endpoints da documentação têm cenários. Os de exceção cobrem senha errada, acesso sem token, token inválido, produto inexistente e cadastro sem dados. Ver [Plano de testes](#plano-de-testes) |
| Scripts claros | Obrigatório | Um teste por intenção, id do cenário no nome (`CT-xx`, `BUG-xx`), constantes nomeadas e comentários nos pontos não óbvios |
| README com informações do projeto, como executar, plano e estratégia de testes, bugs e melhorias | Obrigatório | Este arquivo |
| Relatório automático com os resultados | Bônus | Allure, além dos relatórios do Surefire. Ver [Relatório](#relatório) |
| Pipeline de execução automática | Bônus | GitHub Actions. Ver [Pipeline](#pipeline) |
| Ferramentas Gherkin (Cucumber e similares) | Dispensável | Não usadas |
| Documentação em outro formato | Dispensável | Não há: toda a documentação está neste README |

## Pré-requisitos

- Git
- JDK 17 ou superior
- Maven 3.6.3 ou superior (testado com 3.9.11)
- Acesso à internet: os testes chamam a API pública

Não há credenciais para configurar. Como a documentação orienta, os testes pegam um usuário em `GET /users` e fazem login com ele.

## Como executar

```bash
# Todos os testes
mvn test

# Uma classe ou um cenário
mvn test -Dtest=AuthTest
mvn test -Dtest="AuthTest#shouldRejectInvalidPassword"
```

Resultado esperado hoje: **24 testes, 0 falhas, 8 ignorados**. Os 16 cenários `CT-xx` passam. Os 8 ignorados são os testes `BUG-xx`, que reproduzem os [bugs encontrados](#bugs-encontrados) e ficam desativados com `@Disabled` para não quebrar a execução (ver [Estratégia de testes](#estratégia-de-testes)).

Para confirmar que os bugs continuam acontecendo, rode também os testes desativados. Enquanto os bugs existirem, os 8 testes `BUG-xx` falham e os 16 `CT-xx` passam:

```bash
mvn test "-Djunit.jupiter.conditions.deactivate=org.junit.*DisabledCondition"
```

O `mvn test` executa a classe `GateSuite`, que roda todo o pacote `tests`. Assim cada teste roda uma única vez, e uma classe nova entra na execução sem precisar ser registrada.

### Relatório

```bash
mvn io.qameta.allure:allure-maven:2.15.0:serve    # gera e abre no navegador
mvn io.qameta.allure:allure-maven:2.15.0:report   # gera em target/site/allure-maven-plugin
```

Rode depois do `mvn test`. Cada teste aparece com o nome do cenário e com o request e a response anexados. O atalho `mvn allure:serve` não funciona com o plugin 2.15.0, por isso os comandos usam a coordenada completa. Os relatórios do Surefire ficam em `target/surefire-reports`.

### Pipeline

O workflow [`.github/workflows/tests.yml`](.github/workflows/tests.yml) roda `mvn test` com JDK 17 a cada push na `main`, a cada pull request e sob demanda. Se algum teste falhar, o job falha. O relatório Allure e os relatórios do Surefire são gerados mesmo quando há falha e ficam disponíveis como artefato da execução por 14 dias.

## Estrutura

```
src/test/java/br/com/desafio/sicredi/
├── GateSuite.java              # ponto único de execução: roda todo o pacote tests
├── client/                     # uma classe por recurso; os testes não montam requisições
│   ├── StatusClient.java       #   GET /test
│   ├── UsersClient.java        #   GET /users
│   ├── AuthClient.java         #   POST /auth/login e GET /auth/products
│   └── ProductsClient.java     #   /products: listagem, detalhe, busca, cadastro, PUT, PATCH e DELETE
└── tests/                      # cenários (CT-xx) e bugs (BUG-xx)
    ├── StatusTest.java         #   GET /test
    ├── UsersTest.java          #   GET /users
    ├── AuthTest.java           #   POST /auth/login e GET /auth/products
    ├── ProductsGetTest.java    #   GET /products, /products/{id} e /products/search
    ├── ProductsPostTest.java   #   POST /products/add
    ├── ProductsPutTest.java    #   PUT /products/{id}
    ├── ProductsPatchTest.java  #   PATCH /products/{id}
    └── ProductsDeleteTest.java #   DELETE /products/{id}
.github/workflows/tests.yml     # pipeline
```

A estrutura é enxuta de propósito: não há classe base, classes de modelo nem arquivos de schema. Os bodies são montados com `Map`, e as respostas são validadas no próprio teste, com os matchers do REST Assured e JsonPath. Cada client concentra o "como" das requisições (URL, headers, filtro do Allure), e os testes ficam só com "o que" validar.

## Estratégia de testes

**Oráculo.** A documentação do desafio define o comportamento esperado. Quando ela não diz nada, por exemplo nos erros do login ou na validação do cadastro, a referência é a semântica do HTTP e regras de negócio óbvias (um produto sem dados não deve ser criado).

**Cenários e bugs separados.** Cada cenário `CT-xx` valida o que a API faz hoje e precisa passar: é a regressão. Quando a API diverge da documentação, o CT valida o comportamento atual e um teste `BUG-xx` valida o comportamento esperado, com `@Disabled("BUG-xx: motivo")`. Com isso:

- a execução, local ou na pipeline, só falha por regressão real, e não por um bug já conhecido;
- cada bug tem um teste pronto, que mostra no código o que a documentação promete;
- o relatório lista os bugs como ignorados, com o motivo;
- quando um bug for corrigido, basta remover o `@Disabled`. Se algum CT valida o comportamento atual desse bug (CT-04 para BUG-01 e BUG-02, CT-07 para BUG-03, indicados em comentário no código), esse CT passa a falhar e precisa ser ajustado.

**Tipos de teste**

| Tipo | O que verifica |
|------|----------------|
| Funcional | Fluxo principal de cada endpoint: status, campos e valores |
| Contrato | Todos os usuários de `/users` trazem os campos do exemplo da documentação |
| Exceção | Senha errada, acesso sem token, token inválido, produto inexistente e cadastro sem dados |
| Segurança | Senha fora da resposta do login, nenhum produto devolvido sem autenticação, refreshToken recusado como token de acesso |
| Consistência | Usernames únicos, paginação coerente (`limit`, `skip`, `total`) e estoque coerente com o status de disponibilidade |

**Técnicas.** Partição de equivalência nas credenciais (válidas e senha errada) e no token (válido, ausente, inválido, com formato de JWT e refreshToken no lugar do token de acesso). No PATCH, comparação do produto antes e depois, para garantir que só o campo enviado muda.

**Dados de teste.** Nenhuma senha fica no código: o usuário vem de `GET /users`, como a documentação orienta. A API não persiste escritas (a documentação avisa), então os testes são independentes, rodam em qualquer ordem e não precisam de limpeza.

**Asserções resilientes.** A API é pública e alguns dados mudam com o tempo (preço, estoque, total de produtos). Os testes conferem identidade, estrutura e mensagens, e não valores voláteis. O CT-02 exige os campos documentados, sem proibir campos extras.

**Escopo**

- Dentro: os 7 endpoints da documentação: `/test`, `/users`, `/auth/login`, `/auth/products`, `/products`, `/products/{id}` e `/products/add`.
- Extra: busca, PUT, PATCH e DELETE de produtos (CT-11 e CT-14 a CT-16). Não estão na documentação do desafio. Entraram para cobrir o restante do CRUD da mesma API e validam o comportamento público da DummyJSON.
- Fora: performance e carga.

## Plano de testes

Todos os cenários estão automatizados. O id aparece no nome de cada teste e no relatório. Legenda: ✅ passa · 🐞 reproduz um bug (teste desativado).

### GET /test

| ID | Cenário | Tipo | Situação |
|----|---------|------|----------|
| CT-01 | Responde 200 com `status: "ok"` e `method: "GET"` | Funcional | ✅ |

### GET /users

| ID | Cenário | Tipo | Situação |
|----|---------|------|----------|
| CT-02 | Todos os usuários trazem os campos documentados, com `username` e `password` preenchidos (a documentação aponta esses dois como os importantes para o negócio) | Funcional, Contrato | ✅ |
| CT-03 | Usernames são únicos entre todos os usuários, para o login não ser ambíguo | Consistência | ✅ |

### POST /auth/login

| ID | Cenário | Tipo | Situação |
|----|---------|------|----------|
| CT-04 | Login com usuário de `/users` devolve os dados do usuário, `accessToken` e `refreshToken`, sem a senha | Funcional, Segurança | ✅ |
| CT-05 | Senha errada: 400 `Invalid credentials`, sem token | Exceção | ✅ |
| BUG-01 | Login válido responde 201, como na documentação | Documentação | 🐞 |
| BUG-02 | Login válido devolve o JWT no campo `token`, como na documentação | Documentação | 🐞 |

### GET /auth/products

| ID | Cenário | Tipo | Situação |
|----|---------|------|----------|
| CT-06 | Com token válido, devolve a primeira página de produtos (30 itens, `skip` 0, `limit` 30) | Funcional | ✅ |
| CT-07 | Sem token: 401 `Access Token is required`, sem produtos | Exceção, Segurança | ✅ |
| CT-08 | Token inválido: 401 `Invalid/Expired Token!`, sem produtos | Exceção, Segurança | ✅ |
| BUG-03 | Sem token, responde 403 `Authentication Problem`, como na documentação | Documentação | 🐞 |
| BUG-04 | Token inválido devolve o corpo documentado, com `name: "JsonWebTokenError"` | Documentação | 🐞 |
| BUG-05 | Token com formato de JWT mas conteúdo inválido é recusado com 401, e não 500 | Exceção | 🐞 |
| BUG-06 | refreshToken não serve como token de acesso | Segurança | 🐞 |

### GET /products

| ID | Cenário | Tipo | Situação |
|----|---------|------|----------|
| CT-09 | `limit=5&skip=10` devolve 5 produtos a partir do id 11, com `limit`, `skip` e `total` coerentes | Funcional, Consistência | ✅ |
| BUG-07 | `availabilityStatus` coerente com o estoque em todo o catálogo | Consistência | 🐞 |

### GET /products/{id}

| ID | Cenário | Tipo | Situação |
|----|---------|------|----------|
| CT-10 | Produto 1 existe, com título preenchido e preço positivo | Funcional | ✅ |
| CT-12 | Produto inexistente: 404 `Product with id '99999' not found` | Exceção | ✅ |

### POST /products/add

| ID | Cenário | Tipo | Situação |
|----|---------|------|----------|
| CT-13 | Cadastro responde 201 com id gerado e os dados enviados. Como a documentação avisa que o produto não é persistido, ele não é buscado depois | Funcional | ✅ |
| BUG-08 | Cadastro sem os dados do produto é recusado com 400 | Exceção | 🐞 |

### Cenários extras (fora da documentação)

| ID | Endpoint | Cenário | Situação |
|----|----------|---------|----------|
| CT-11 | `GET /products/search` | Busca por "phone" devolve só produtos com o termo no título ou na descrição | ✅ |
| CT-14 | `PUT /products/{id}` | Substitui o produto e devolve os campos enviados | ✅ |
| CT-15 | `PATCH /products/{id}` | Altera só o título e mantém os demais campos | ✅ |
| CT-16 | `DELETE /products/{id}` | Devolve `isDeleted: true` e a data de remoção (`deletedOn`) | ✅ |

## Bugs encontrados

Reproduzidos em 30/11/2026 contra `https://dummyjson.com`. Cada bug tem um teste `BUG-xx`, desativado, que passa quando o bug for corrigido.

### BUG-01 – Login responde 200, a documentação diz 201

| Item | Detalhe |
|------|---------|
| Endpoint | `POST /auth/login` |
| Severidade | Baixa |
| Passos | `POST /auth/login` com `username` e `password` de um usuário de `GET /users` |
| Esperado | `201` |
| Obtido | `200` |
| Teste | `AuthTest`, BUG-01 (o CT-04 valida o 200 atual) |

Login não cria recurso, então 200 é o status mais adequado. A correção sugerida é na documentação.

### BUG-02 – O JWT vem em `accessToken`, a documentação diz `token`

| Item | Detalhe |
|------|---------|
| Endpoint | `POST /auth/login` |
| Severidade | Alta: quem integra seguindo a documentação lê `token`, não encontra o campo e não consegue se autenticar |
| Passos | O mesmo login do BUG-01 |
| Esperado | JWT no campo `token` |
| Obtido | Não existe `token`; o JWT vem em `accessToken` |
| Teste | `AuthTest`, BUG-02 (o CT-04 valida o `accessToken` atual) |

### BUG-03 – Sem token, a resposta é 401, a documentação diz 403

| Item | Detalhe |
|------|---------|
| Endpoint | `GET /auth/products` |
| Severidade | Baixa |
| Passos | `GET /auth/products` sem o header `Authorization` |
| Esperado | `403` com `{"message": "Authentication Problem"}` |
| Obtido | `401` com `{"message": "Access Token is required"}` |
| Teste | `AuthTest`, BUG-03 (o CT-07 garante que o acesso continua negado) |

401 é o status correto para uma requisição sem credencial. A correção sugerida é na documentação.

### BUG-04 – Corpo do 401 diferente da documentação

| Item | Detalhe |
|------|---------|
| Endpoint | `GET /auth/products` |
| Severidade | Baixa |
| Passos | 1) `Authorization: Bearer token-invalido`; 2) `Authorization: Bearer <token expirado>` |
| Esperado | `401` com `{"name": "JsonWebTokenError", "message": "Invalid/Expired Token!"}` nos dois casos |
| Obtido | 1) `{"message": "Invalid/Expired Token!"}`, sem `name`; 2) `{"message": "Token Expired!"}` |
| Teste | `AuthTest`, BUG-04 (caso 1) |

### BUG-05 – Token com formato de JWT gera erro 500

| Item | Detalhe |
|------|---------|
| Endpoint | `GET /auth/products` |
| Severidade | Média: um erro do cliente vira erro do servidor (exceção não tratada), o que atrapalha monitoramento e alertas |
| Passos | `Authorization: Bearer abc.def.ghi` (três partes separadas por ponto, como um JWT) |
| Esperado | `401` |
| Obtido | `500` com `{"message": "invalid token"}` |
| Teste | `AuthTest`, BUG-05 |

Tokens sem o formato de JWT, como `token-invalido`, recebem 401 corretamente (CT-08).

### BUG-06 – refreshToken é aceito como token de acesso

| Item | Detalhe |
|------|---------|
| Endpoint | `GET /auth/products` |
| Severidade | Alta (segurança) |
| Passos | 1) Fazer login; 2) chamar `GET /auth/products` com `Authorization: Bearer <refreshToken>` |
| Esperado | `401`: o refreshToken só deve servir para renovar a sessão |
| Obtido | `200` com a lista de produtos |
| Teste | `AuthTest`, BUG-06 |

O refreshToken costuma valer bem mais que o token de acesso. Aceitá-lo como acesso aumenta o tempo em que um token vazado pode ser usado.

### BUG-07 – Mesmo estoque com status de disponibilidade diferentes

| Item | Detalhe |
|------|---------|
| Endpoint | `GET /products` |
| Severidade | Baixa (dados) |
| Passos | `GET /products?limit=0` e comparar `stock` com `availabilityStatus` |
| Esperado | Todo produto "Low Stock" com estoque menor que qualquer produto "In Stock" |
| Obtido | Estoque 7 aparece como "Low Stock" nos produtos 15, 64 e 189 e como "In Stock" nos produtos 58, 88 e 136 |
| Teste | `ProductsGetTest`, BUG-07 |

### BUG-08 – Cadastro de produto não valida o body

| Item | Detalhe |
|------|---------|
| Endpoint | `POST /products/add` |
| Severidade | Média |
| Passos | Enviar `{}` ou `{"title": "", "price": -10}` |
| Esperado | `400` indicando o campo inválido |
| Obtido | `201`, devolvendo o "produto" como se tivesse sido criado: `{"id": 195}` para o body vazio e `{"id": 195, "title": "", "price": -10}` para o segundo |
| Teste | `ProductsPostTest`, BUG-08 (body vazio) |

## Divergências na documentação

Diferenças sem impacto funcional, mas que confundem quem usa a documentação:

- **`GET /users`:** o campo `domain` do exemplo não existe mais na API. Por isso o CT-02 não o exige.
- **Exemplos desatualizados:** o exemplo de `GET /auth/products` mostra `total: 100` e o de `POST /products/add` devolve `id: 101`, mas o catálogo tem 194 produtos, como o próprio exemplo de `GET /products` mostra.
- **`GET /products/{id}`:** o exemplo de 404 cita o id `'0'`, mas a chamada de exemplo usa o id 1.
- **`GET /auth/products`:** o exemplo de resposta 403 não é um JSON válido (a chave `message` está sem aspas).
- **Respostas de erro não documentadas:** o login responde 400 para credenciais inválidas (`Invalid credentials`) e para campos ausentes (`Username and password required`).
- **Parâmetros não documentados:** a paginação (`limit` e `skip`) aparece nas respostas, mas não está descrita.
- **Exemplos de `curl` sem `https://`:** funcionam só porque a API redireciona (301) para `https`.