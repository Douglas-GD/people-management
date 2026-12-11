# Matriz de rastreabilidade

Esta matriz relaciona os requisitos do PRD e as garantias dos ADRs às evidências automatizadas existentes. A ausência de teste dedicado é declarada; ela não é inferida como cobertura.

| Requisito | Evidência automatizada |
|---|---|
| RF-001, RN-008 | `PeopleManagementRestApiTest.shouldListAndSearchWithPaginationFiltersAndAliases`; `PersistenceIntegrationTest.shouldApplyFiltersPaginationAndDeterministicOrdering` |
| RF-002, RN-001–RN-004 | `PeopleManagementRestApiTest.shouldCreateEmployeeThroughVersionedAlias`; `EmployeeApplicationServiceTest`; `EmployeeRegistrationPolicyTest` |
| RF-003, RN-005–RN-007 | `PeopleManagementRestApiTest.shouldDeactivateIdempotently`; `EmployeeApplicationServiceTest.shouldNotPersistOrStoreEventsWhenEmployeeIsAlreadyInactive`; `EmployeeTest` |
| RF-004 | `PeopleManagementRestApiTest.shouldListAndSearchWithPaginationFiltersAndAliases`; `EmployeeQueryServiceTest` |
| RF-005, RN-009–RN-010 | `PeopleManagementRestApiTest.shouldCreateDepartmentAndPositionThroughAliases`; `DepartmentUniquenessPolicyTest`; `PersistenceIntegrationTest.shouldEnforceApprovedUniquenessRulesInPostgreSql` |
| RF-006, RN-011–RN-012 | `PeopleManagementRestApiTest.shouldCreateDepartmentAndPositionThroughAliases`; `PositionUniquenessPolicyTest`; `PositionTest` |
| RF-007, RF-008 | `EmployeeDomainEventTest`; `EmployeeOutboxEnvelopeSerializerTest`; `MessagingAuditIntegrationTest.shouldPublishEmployeeEventAndPersistItsImmutableAuditHistory` |
| RF-009 | `MessagingAuditIntegrationTest.shouldPublishEmployeeEventAndPersistItsImmutableAuditHistory`; `PersistenceIntegrationTest.shouldApplyAllFlywayMigrationsIncludingAuditStructures` |
| RF-010 | `EmployeeEventLoggingConsumerTest.shouldLogStructuredMetadataWithoutEmployeePersonalData` |
| RF-011, RF-012, RA-005–RA-015 | `AuditOutboxEnvelopeSerializerTest`; `MessagingAuditIntegrationTest`; `PersistenceIntegrationTest.shouldApplyAllFlywayMigrationsIncludingAuditStructures` |
| RA-001–RA-004 | Testes dos agregados `DepartmentTest`, `PositionTest` e `EmployeeTest`; migrations V1–V3 |
| Integridade, unicidade, referências e concorrência | `PersistenceIntegrationTest.shouldEnforceApprovedUniquenessRulesInPostgreSql`; `shouldEnforceEmailUniquenessAndReferencesInPostgreSql`; `shouldDetectOptimisticLockingConflict` |
| Atomicidade e idempotência da Outbox | `PersistenceIntegrationTest.shouldPersistEmployeeAndOutboxEventWithPersistedVersionAndCorrelation`; `shouldRollBackEmployeeAndOutboxTogetherWhenOutboxStoreFails`; `shouldPersistOneStatusChangeAndOutboxEventForIdempotentDeactivation` |
| Contratos HTTP, aliases, Problem Details e correlação | `PeopleManagementRestApiTest` |
| ADR-0002 e salvaguardas arquiteturais | `DomainArchitectureTest` |
| Envelope ADR-0004 e configuração Jackson | `EmployeeOutboxEnvelopeSerializerTest`; `AuditOutboxEnvelopeSerializerTest`; `OutboxSerializationContextTest` |
| Tópicos Kafka | `KafkaTestcontainersConfigurationTest.shouldDeclareAllContractTopicsForTheIntegrationEnvironment` |
| Qualidade, cobertura e análise estática | Relatórios da validação externa de 11/12/2026 às 11:11:49, preservados em `docs/ai-sessions/0018-spotbugs-quality-review.md` |
| Validação operacional dos endpoints, Outbox e auditoria | Validação humana Docker Compose de 11/12/2026, preservada em `docs/ai-sessions/0021-compose-operational-validation.md` |

## Evidência de privacidade de logs

`EmployeeEventLoggingConsumerTest` captura o log real de um envelope sintético. Ele verifica `eventId`, `correlationId` e `eventType` e rejeita a presença do nome e e-mail inseridos no payload.
