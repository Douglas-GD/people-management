# Correção da integração PostgreSQL e revisão da Outbox

- **Data:** 2026-12-10
- **Classificação:** evidência original de revisão e correção
- **Skills utilizadas:** `engineering-review` 1.0.0, `persistence-and-migrations` 1.0.0 e `automated-testing` 1.0.0.
- **Escopo:** corrigir a falha externa de integração e revisar a conformidade da serialização da Outbox com ADR-0004.

## Evidência humana recebida

O responsável informou a execução externa de 87 testes, com uma única falha:

    PersistenceIntegrationTest.shouldEnforceEmailUniquenessAndReferencesInPostgreSql:105

O teste esperava `DataIntegrityViolationException`, mas recebeu `BadSqlGrammarException`.

## Causa raiz confirmada

Os relatórios em `target/surefire-reports` mostram a causa interna do driver PostgreSQL:

    Can't infer the SQL type to use for an instance of java.time.Instant.

O `JdbcTemplate` tentava inserir um registro sintético para alcançar as constraints de e-mail e referência, mas o binding de `Instant` falhava antes da execução da instrução. Portanto, a falha não demonstrava comportamento incorreto de unicidade ou chave estrangeira.

## Correções realizadas

- O teste passou a usar `Timestamp.from(Instant.now())` nas inserções JDBC diretas. A expectativa continua sendo `DataIntegrityViolationException`; nenhuma asserção foi enfraquecida ou substituída.
- A revisão do ADR-0004 identificou que a Outbox não tinha persistência dos campos obrigatórios `source`, `occurredAt` e `causationId`.
- Foi adicionada a migration imutável `V7__complete_outbox_event_envelope.sql`. Ela adiciona as três colunas, preenche `source` e `occurred_at` para linhas existentes e torna esses campos obrigatórios; `causation_id` permanece anulável conforme o ADR.
- O JSONB da Outbox passou a armazenar o envelope completo: `eventId`, `eventType`, `eventVersion`, `source`, `aggregateType`, `aggregateId`, `aggregateVersion`, `occurredAt`, `correlationId`, `causationId` e `payload`.
- O teste de integração passou a conferir que o `eventId` do envelope é o próprio UUID persistido na Outbox e que `source` e `aggregateVersion` permanecem consistentes com as colunas estruturadas.

## Verificações

| Comando | Resultado observado |
|---|---|
| Análise dos relatórios Surefire | Aprovada; causa raiz confirmada pelo `PSQLException` encadeado. |
| `./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" -Dtest=CreateDepartmentServiceTest,CreatePositionServiceTest,EmployeeApplicationServiceTest,EmployeeQueryServiceTest,DomainArchitectureTest test` | Aprovado: 29 testes, 0 falhas, 0 erros e 0 ignorados. Compilou 78 fontes principais e 23 de teste. |
| Teste PostgreSQL/Testcontainers corrigido | Não executado no sandbox, por instrução expressa de não acionar Docker. Requer validação humana externa. |

Nenhuma dependência, ambiente ou publicação Kafka foi adicionada. Nenhum commit foi criado.
