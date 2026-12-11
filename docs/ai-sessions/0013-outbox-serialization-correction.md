# Correção da serialização da Outbox

- **Data:** 2026-12-10
- **Classificação:** evidência original de correção
- **Skills utilizadas:** `persistence-and-migrations` 1.0.0, `messaging-and-outbox` 1.0.0 e `automated-testing` 1.0.0.
- **Escopo:** serialização do envelope ADR-0004, classificação de falhas e testes unitários sem Docker.

## Regressão informada

O responsável informou falha externa com SQLState `22P02`:

    invalid input syntax for type json — Token "%" is invalid

O payload JSONB da Outbox continha marcadores `%s` não substituídos.

## Causa raiz

O envelope era montado por concatenação de literais e uma única chamada a `.formatted(...)`. Pela precedência da linguagem, somente o último fragmento era formatado; os marcadores presentes nos fragmentos anteriores eram persistidos literalmente. O banco corretamente rejeitou o texto como JSON inválido.

## Correções

- `com.fasterxml.jackson.core:jackson-databind` foi declarado como dependência de produção, com versão gerenciada pelo Spring Boot e disponível no cache Maven isolado.
- `EmployeeOutboxEnvelopeSerializer` usa `ObjectMapper` para serializar um envelope tipado, sem interpolação manual.
- O envelope contém todos os metadados mandatórios do ADR-0004: `eventId`, `eventType`, `eventVersion`, `source`, `aggregateType`, `aggregateId`, `aggregateVersion`, `occurredAt`, `correlationId`, `causationId` e `payload`.
- O `eventId` no envelope é o mesmo UUID usado na linha da Outbox. Esse identificador permanecerá estável quando a atividade de publicação implementar tentativas posteriores.
- A serialização ocorre antes do bloco que converte conflitos de persistência. `PersistenceExceptionMapper` passou a converter somente lock otimista e `DataIntegrityViolationException`; falhas de serialização são propagadas sem classificação como conflito de negócio.

## Testes adicionados

- `EmployeeOutboxEnvelopeSerializerTest` serializa `EmployeeCreatedEvent` e `EmployeeStatusChangedEvent`, desserializa o resultado com Jackson e verifica cada metadado e payload do contrato.
- `PersistenceExceptionMapperTest` verifica que uma falha de serialização é preservada como exceção interna.

## Verificações

| Comando | Resultado observado |
|---|---|
| `./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" -Dtest=EmployeeOutboxEnvelopeSerializerTest,PersistenceExceptionMapperTest,CreateDepartmentServiceTest,CreatePositionServiceTest,EmployeeApplicationServiceTest,EmployeeQueryServiceTest,DomainArchitectureTest test` | Aprovado: 32 testes, 0 falhas, 0 erros e 0 ignorados. Compilou 79 fontes principais e 25 de teste. |
| Testes PostgreSQL/Testcontainers | Não executados no sandbox por instrução. A validação externa deverá reexecutar `PersistenceIntegrationTest`. |

## Lição aprendida

Não construir JSON estrutural por concatenação ou interpolação manual. Para contratos de eventos, a serialização deve ser delegada a biblioteca compatível e a verificação deve desserializar a saída, validando todos os campos mandatórios em vez de somente procurar texto gerado.

Nenhuma migration existente foi modificada, nenhuma publicação Kafka foi implementada e nenhum commit foi criado.
