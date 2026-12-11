# People Management

Serviço backend para gerenciamento de colaboradores, departamentos e cargos. O projeto aplica monólito modular, arquitetura hexagonal, DDD, PostgreSQL, Kafka, Transactional Outbox e auditoria assíncrona.

## Capacidades

- Cadastro de departamentos, cargos e colaboradores.
- Inativação lógica idempotente de colaboradores.
- Listagem e busca de colaboradores com filtros, paginação e ordenação determinística.
- Persistência PostgreSQL com Flyway, integridade referencial, restrições de unicidade e concorrência otimista.
- Publicação assíncrona de eventos de colaboradores via Outbox e Kafka.
- Histórico de eventos de colaboradores e snapshots de auditoria imutáveis.
- Contratos REST versionados, aliases sem versão, Problem Details, `X-Correlation-ID` e OpenAPI.
- Actuator, métricas da Outbox, CI, análise estática, cobertura e testes de integração.

## Arquitetura

```mermaid
flowchart LR
    Client[Cliente HTTP] --> API[Interfaces REST\n/api/v1 e aliases]
    API --> App[Application\ncasos de uso e portas]
    App --> Domain[Domain\nagregados e eventos]
    App --> Ports[Portas de saída]
    Ports --> Persistence[Infraestrutura PostgreSQL\nJPA, Flyway e Outbox]
    Persistence --> DB[(PostgreSQL)]
    Persistence --> Outbox[(outbox_events)]
    Publisher[Publicador agendado] --> Outbox
    Publisher --> Kafka[(Kafka)]
    Kafka --> EventHistory[Consumidor de histórico\nemployee_events]
    Kafka --> Audit[Consumidor de auditoria\ntabelas _log]
    Kafka --> Logging[Consumidor de logs\nestruturados]
    EventHistory --> DB
    Audit --> DB
```

Os módulos `employee`, `department`, `position`, `audit` e `shared` preservam o domínio e a aplicação independentes de Spring, JPA e Kafka. Adaptadores de persistência, mensageria e HTTP ficam nas bordas.

## Pré-requisitos

- Java 21.
- Docker e Docker Compose para a execução containerizada ou para os testes de integração.
- PostgreSQL e Kafka acessíveis quando a aplicação for executada fora do Compose.

## Execução com Docker

1. Copie as variáveis ilustrativas:

   ```bash
   cp .env.example .env
   ```

2. Inicie aplicação, PostgreSQL 18.1 e Kafka 4.2.2:

   ```bash
   docker compose up --build
   ```

3. Consulte a saúde:

   ```bash
   curl http://localhost:8080/actuator/health
   ```

A aplicação fica em `http://localhost:8080`. O Compose usa credenciais exclusivamente locais e ilustrativas definidas em `.env.example`.

## Execução sem Docker da aplicação

Disponibilize PostgreSQL e Kafka e defina as variáveis de conexão. Exemplo com valores locais ilustrativos:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/people_management
export DB_USERNAME=people_management
export DB_PASSWORD=people_management
export KAFKA_BOOTSTRAP_SERVERS=localhost:9092
./mvnw spring-boot:run
```

O Flyway aplica as migrations no início e o Hibernate apenas valida o esquema. A porta HTTP padrão é `8080`; `SERVER_PORT` pode sobrescrevê-la.

## API REST e OpenAPI

Os endpoints possuem alias histórico sem versão e contrato versionado em `/api/v1`. A documentação é exposta em:

- `GET /swagger-ui/index.html`
- `GET /v3/api-docs`

Envie `X-Correlation-ID` quando precisar correlacionar uma chamada a eventos e logs; na ausência, a aplicação gera um identificador.

| Operação | Alias | Versão |
|---|---|---|
| Criar departamento | `POST /departments` | `POST /api/v1/departments` |
| Criar cargo | `POST /positions` | `POST /api/v1/positions` |
| Criar colaborador | `POST /employees` | `POST /api/v1/employees` |
| Listar colaboradores | `GET /employees` | `GET /api/v1/employees` |
| Buscar colaboradores | `GET /employees/search` | `GET /api/v1/employees/search` |
| Inativar colaborador | `DELETE /employees/{id}` | `DELETE /api/v1/employees/{id}` |

### Exemplos de uso

Os UUIDs abaixo são sintéticos. Use os identificadores retornados pelos dois primeiros cadastros ao criar um colaborador.

```bash
curl -X POST http://localhost:8080/api/v1/departments \
  -H 'Content-Type: application/json' \
  -H 'X-Correlation-ID: 10000000-0000-0000-0000-000000000001' \
  -d '{"name":"People","costCenterCode":"CC-PEOPLE"}'

curl -X POST http://localhost:8080/api/v1/positions \
  -H 'Content-Type: application/json' \
  -d '{"title":"Software Engineer","level":"MID_LEVEL"}'

curl -X POST http://localhost:8080/api/v1/employees \
  -H 'Content-Type: application/json' \
  -d '{"name":"Ana Example","email":"ana@example.test","departmentId":"10000000-0000-0000-0000-000000000010","positionId":"10000000-0000-0000-0000-000000000020"}'

curl 'http://localhost:8080/api/v1/employees?page=0&size=20&sort=createdAt,desc'

curl 'http://localhost:8080/api/v1/employees/search?department=People&status=ACTIVE&name=Ana&page=0&size=20&sort=name,asc'

curl -X DELETE http://localhost:8080/api/v1/employees/10000000-0000-0000-0000-000000000030
```

Respostas de validação, recurso inexistente, referência inválida e conflito usam RFC 9457 Problem Details. Os códigos HTTP previstos são 400, 404, 409 e 422; a resposta inclui `code` estável e `correlationId`, sem detalhes internos.

## Fluxo assíncrono, Outbox e auditoria

1. Um caso de uso de escrita valida o domínio e persiste o agregado em uma transação.
2. Na mesma transação, persiste o evento de negócio e o snapshot de auditoria na `outbox_events`.
3. O publicador reserva eventos pendentes com token, preserva a ordem por agregado e confirma a publicação Kafka antes de marcar o registro como publicado.
4. Falhas conservam o evento para nova tentativa com backoff; reservas expiradas podem ser recuperadas. A indisponibilidade temporária do Kafka não impede a escrita que já conseguiu gravar a Outbox.
5. Os consumidores processam ao menos uma vez e registram idempotência em `processed_events` na mesma transação de seus efeitos.
6. O consumidor de histórico grava eventos de colaboradores em `employee_events`; o consumidor de auditoria grava snapshots integrais nas tabelas `departments_log`, `positions_log`, `employees_log` e `employee_events_log`.

Os tópicos são `people-management.employee.events.v1` e `people-management.audit.records.v1`; os respectivos DLTs terminam em `.dlt`. O envelope JSON contém `eventId`, `eventType`, `eventVersion`, `source`, `aggregateType`, `aggregateId`, `aggregateVersion`, `occurredAt`, `correlationId`, `causationId` e `payload`, conforme ADR-0004. Payloads e snapshots não são registrados integralmente em logs operacionais.

## Operação e qualidade

Actuator expõe somente `health`, `info` e `metrics`. As métricas da Outbox incluem publicações, falhas e recuperações. A automação CI executa `./mvnw -B clean verify` com Java 21 e publica `target` como artefato.

| Comando | Finalidade |
|---|---|
| `./mvnw test` | Testes unitários e arquiteturais. |
| `./mvnw clean verify` | Verificação completa, incluindo Failsafe, JaCoCo, Checkstyle e SpotBugs. |
| `./mvnw package` | Geração do JAR executável. |

A validação humana externa de 11/12/2026 às 11:11:49 obteve `BUILD SUCCESS` em 1min54s: 107 testes aprovados, metas JaCoCo atingidas, zero violações bloqueantes Checkstyle e zero ocorrências SpotBugs. As métricas extraídas estão em `docs/ai-sessions/0018-spotbugs-quality-review.md`.

### Validação operacional em Docker Compose

Em 11/12/2026, a validação humana do ambiente Docker Compose confirmou `UP` em `/actuator/health` e exercitou manualmente os seis endpoints obrigatórios: criação de departamento, cargo e colaborador (HTTP 201); listagem e pesquisa (HTTP 200); e inativação (HTTP 204). A exclusão lógica e a atualização de `updatedAt` foram confirmadas.

Após o fluxo, foram observados 1 registro em `departments_log`, 1 em `positions_log`, 2 em `employees_log`, 2 em `employee_events` e 2 em `employee_events_log`. A Outbox continha 8 eventos `PUBLISHED` e nenhum pendente. A evidência detalhada está em `docs/ai-sessions/0021-compose-operational-validation.md`.

## Documentação e rastreabilidade

- [PRD](docs/prd.md), [especificação](docs/spec.md) e [ADRs](docs/adr/) são as fontes normativas.
- [Matriz de rastreabilidade](docs/testing/requirements-traceability.md) relaciona requisitos a testes.
- [Catálogo das skills](docs/skills/README.md) consolida propósito, utilização e evolução das oito skills.
- [Sessões de engenharia com agentes](docs/ai-sessions/) e [AI_USAGE.md](AI_USAGE.md) preservam evidências verificáveis.

## Limitações conhecidas

- Os avisos não bloqueantes do Checkstyle permanecem documentados nos relatórios; não foram suprimidos globalmente.
- A verificação completa requer Docker para PostgreSQL e Kafka nos testes Failsafe.
- No Compose, o Kafka anuncia `kafka:9092` para a rede interna; para executar a aplicação fora do Compose, use um broker configurado com endereço alcançável pelo host.
- Não há autenticação ou autorização HTTP implementada, pois não fazem parte do escopo aprovado.
