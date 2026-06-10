# Pet Friends - Gestão de Veterinários

Projeto acadêmico de Domain-Driven Design em Java 21 e Spring Boot 3.5. O foco é
o bounded context de Gestão de Veterinários, implementado como monólito modular
com arquitetura hexagonal.

## Arquitetura

- `domain`: agregados e regras puras, sem Spring, JPA, REST, SOAP ou gRPC.
- `application`: casos de uso e portas de entrada/saída.
- `interfaces`: adapters REST e gRPC.
- `infrastructure`: PostgreSQL/JPA, cliente REST de lojas, SOAP/ACL e eventos.

O [Context Map](docs/context-map.md) apresenta:

- a lista hipotética de Bounded Contexts da Pet Friends;
- a classificação e justificativa dos subdomínios principais, de suporte e
  genéricos;
- os relacionamentos Customer-Supplier, Partnership e Anticorruption Layer;
- as estratégias de comunicação REST, gRPC, SOAP e eventos.

Gestão de Veterinários fornece disponibilidade e aptidão para Agendamento via
gRPC, consome Lojas e Franquias via REST e protege o domínio do modelo externo
do CFMV por uma Anticorruption Layer SOAP.

## Executar

Pré-requisitos: Java 21, Maven Wrapper e Docker.

```bash
docker compose up -d
SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run
```

O perfil `dev` usa adapters simulados para lojas e Conselho, mantendo PostgreSQL
real. Sem esse perfil, configure:

- `LOJAS_BASE_URL`
- `CONSELHO_SOAP_URL`
- `DATABASE_URL`, `DATABASE_USER` e `DATABASE_PASSWORD`

Serviços:

- REST: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui.html`
- OpenAPI: `http://localhost:8080/v3/api-docs`
- Health: `http://localhost:8080/actuator/health`
- gRPC: `localhost:9090`

## API REST

```bash
curl -X POST http://localhost:8080/api/v1/veterinarios \
  -H 'Content-Type: application/json' \
  -d '{
    "nome": "Ana Souza",
    "emailProfissional": "ana@petfriends.com",
    "telefone": "21999999999",
    "numeroCrmv": "12345",
    "ufCrmv": "RJ",
    "especialidades": ["Clínica geral"],
    "lojaPrincipalId": "f31bdbd9-38cb-4d7e-9c91-862024db1381"
  }'
```

Principais operações:

- `GET /api/v1/veterinarios/{id}`
- `PATCH /api/v1/veterinarios/{id}/status`
- `POST /api/v1/veterinarios/{id}/validacoes-conselho`
- `PUT /api/v1/veterinarios/{id}/especialidades`
- `POST|GET /api/v1/veterinarios/{id}/disponibilidades`
- `DELETE /api/v1/veterinarios/{id}/disponibilidades/{disponibilidadeId}`
- `GET /api/v1/veterinarios/disponiveis`

Erros REST seguem RFC 9457 `ProblemDetail`. O cabeçalho `X-Correlation-Id` é
propagado ou gerado em cada requisição.

## Integrações

O contrato gRPC versionado está em `src/main/proto/veterinarios.proto` e expõe
obtenção, listagem de disponíveis e validação de aptidão. O WSDL acadêmico está
em `src/main/resources/wsdl/conselho-veterinaria.wsdl`. Classes e códigos SOAP
não atravessam a porta `ValidacaoProfissionalPort`.

Mudanças relevantes geram eventos internos estruturados. Nesta entrega, o
adapter registra eventos em log; broker e Outbox Pattern ficam fora do escopo.

## Testes

```bash
./mvnw test
./mvnw verify
```

Há testes unitários do domínio e aplicação, MockMvc, gRPC, WireMock para REST e
SOAP e Testcontainers com PostgreSQL. Quando Docker não está disponível, apenas
o teste Testcontainers é ignorado; o carregamento básico usa H2 em modo
PostgreSQL.
