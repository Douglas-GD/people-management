# Mensageria, Outbox e auditoria assíncrona

- **Data:** 2026-12-10
- **Classificação:** evidência original de implementação
- **Skills utilizadas:** `messaging-and-outbox`, `audit-history`, `persistence-and-migrations`, `automated-testing` e `engineering-review` 1.0.0.
- **Escopo:** publicação Kafka da Outbox, consumidores, histórico de eventos, auditoria assíncrona e idempotência persistente.

## Implementação

- Migration V8 cria `processed_events`, com unicidade por grupo consumidor e evento.
- O publicador reserva com token, recupera reservas expiradas, aguarda a confirmação Kafka fora da transação de banco e condiciona a atualização de estado ao token original.
- A consulta de reserva não seleciona uma versão posterior quando existir versão anterior não publicada para o mesmo agregado e tópico.
- Falhas de publicação são reprogramadas com backoff configurável; eventos permanecem recuperáveis na Outbox.
- Consumidores de histórico, auditoria e logs retornam somente após o `TransactionTemplate` confirmar seus efeitos; a confirmação padrão do Kafka ocorre após esse retorno. O `DefaultErrorHandler` reenvia falhas permanentes aos DLTs aprovados antes de confirmar a mensagem original.
- Snapshots de Department, Position, Employee e EmployeeEvent são serializados com Jackson 3 após a persistência efetiva, sem consultas posteriores pelo consumidor de auditoria.
- A auditoria insere exclusivamente nas tabelas `_log`; Outbox, logs históricos e `processed_events` não são auditados recursivamente.
- Logs operacionais incluem somente `eventId`, `correlationId` e tipo de evento.

## Revisão e correção

O ArchUnit identificou ciclo entre os módulos `employee`, `audit` e `messaging`, pois a Outbox e o controle de processamento haviam sido colocados em módulos de funcionalidade. Os componentes técnicos foram transferidos para `shared.infrastructure`, removendo o ciclo. A regra `modulesShouldBeFreeOfCycles` passou após a correção.

## Verificações

| Comando | Resultado observado |
|---|---|
| `./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" -Dtest=AuditOutboxEnvelopeSerializerTest,OutboxPropertiesTest,EmployeeOutboxEnvelopeSerializerTest,OutboxSerializationContextTest,PersistenceExceptionMapperTest,CreateDepartmentServiceTest,CreatePositionServiceTest,EmployeeApplicationServiceTest,EmployeeQueryServiceTest,DomainArchitectureTest test` | Aprovado: 36 testes, 0 falhas, 0 erros e 0 ignorados. |
| `./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" -DskipTests test` | Aprovado: 91 fontes principais e 30 fontes de teste compiladas; testes não executados por opção explícita. |
| `MessagingAuditIntegrationTest` com PostgreSQL/Kafka Testcontainers | Não executado no sandbox por depender de Docker. Usa exclusivamente dados sintéticos, PostgreSQL 18 e `apache/kafka:4.2.2`. |

## Correção posterior à validação externa

A validação externa executou 95 testes em 7min03s e encontrou uma falha, dois erros e o encerramento forçado da JVM pelo Surefire após 30 segundos. Os relatórios completos indicaram dois grupos de causas:

- `PersistenceIntegrationTest` contava todas as linhas da Outbox de um agregado. A nova auditoria registra também `RecordChangedEvent` no tópico `people-management.audit.records.v1`; portanto, a consulta anterior misturava evento de negócio e evento de auditoria. O teste agora filtra o tópico de negócio e verifica separadamente o incremento de exatamente um evento de auditoria na primeira inativação, preservando a asserção de idempotência.
- Os três grupos Kafka entraram em retentativa porque os caminhos comuns de `JdbcTemplate` recebiam `Instant`, sem tipo JDBC que o PostgreSQL 18 pudesse inferir. `processed_events` afeta os três grupos, e as inserções nas tabelas `_log` repetiam o mesmo binding inválido. Esses valores agora são enviados como `Timestamp`. Os consumidores também foram alinhados ao modo padrão: o retorno só ocorre após o commit da transação, e o container confirma o registro então. Depois das tentativas, o relatório mostrou ainda que os DLTs não existiam no broker de teste; a configuração de Testcontainers passou a declarar explicitamente os dois tópicos principais e os dois DLTs do ADR-0004, sem criar tópicos em produção.

O dump do Surefire identificou a causa do encerramento lento: `scheduling-1` estava bloqueada em `KafkaProducer.waitOnMetadata`, chamada pelo publicador da Outbox enquanto o broker era encerrado. Não foi aumentado nenhum timeout. A configuração do produtor limita `max.block.ms` a 5000, para que a indisponibilidade do broker seja convertida em falha recuperável da Outbox e não impeça o término do agendador.

| Comando | Resultado observado |
|---|---|
| `./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" -Dtest=KafkaTestcontainersConfigurationTest,OutboxPropertiesTest,AuditOutboxEnvelopeSerializerTest,AuditHistoryConsumerTest,EmployeeOutboxEnvelopeSerializerTest,OutboxSerializationContextTest,ProcessedEventStoreTest test` | Aprovado: 9 testes, 0 falhas, 0 erros e 0 ignorados; 8,473 segundos. |

Na primeira tentativa dos novos testes houve erro de importação no teste, corrigido antes da reexecução. A segunda foi bloqueada pela impossibilidade de o Mockito anexar seu agente na JVM do sandbox; os dublês locais substituíram Mockito, sem alterar a JVM ou o ambiente. Os testes de integração não foram reexecutados no sandbox, conforme a restrição de não acionar Docker. A validação externa pendente deve executar `PersistenceIntegrationTest` e `MessagingAuditIntegrationTest` com PostgreSQL e Kafka.

## Validação humana e ajustes finais

O responsável executou externamente os testes de integração afetados: `BUILD SUCCESS`, 9 testes aprovados, zero falhas, zero erros, zero ignorados, em 1min23s.

Para manter os testes de persistência restritos ao PostgreSQL, a propriedade `people-management.messaging.enabled=false` desabilita os listeners Kafka, o `DefaultErrorHandler` e o agendamento do publicador nesse contexto, sem desabilitar a gravação transacional da Outbox. `MessagingAuditIntegrationTest` declara explicitamente a mesma propriedade como `true`, preservando a mensageria integralmente habilitada. O `LoggingProducerListener` fornecido ao `KafkaTemplate` agora utiliza `includeContents=false`, evitando que payloads sejam exibidos em falhas de publicação.

| Comando | Resultado observado |
|---|---|
| `./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" -Dtest=KafkaTestcontainersConfigurationTest,OutboxPropertiesTest,AuditOutboxEnvelopeSerializerTest,AuditHistoryConsumerTest,EmployeeOutboxEnvelopeSerializerTest,OutboxSerializationContextTest,ProcessedEventStoreTest test` | Aprovado: 9 testes, 0 falhas, 0 erros e 0 ignorados; 8,824 segundos. |

## Limitações

As integrações reais com PostgreSQL e Kafka, incluindo DLT, concorrência e recuperação após indisponibilidade, exigem Docker e permanecem pendentes de validação humana externa. Nenhum controller REST ou commit foi criado nesta atividade.
