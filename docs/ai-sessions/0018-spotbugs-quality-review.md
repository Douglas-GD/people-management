# Revisão SpotBugs e verificação de qualidade

- **Data:** 2026-12-11
- **Objetivo:** corrigir as 14 ocorrências `EI_EXPOSE_REP2` identificadas na validação externa e revisar os relatórios de qualidade já disponíveis.
- **Skills utilizadas:** `engineering-review` e `automated-testing` 1.0.0.

## Decisão sobre as ocorrências SpotBugs

Cada ocorrência foi inspecionada no relatório `target/spotbugsXml.xml` e no respectivo componente. Todos os campos abaixo são colaboradores gerenciados pelo Spring, recebidos por construtor, mantidos `private final` e sem método que os exponha. O alerta genérico de referência mutável não representa exposição de estado do componente nesse contexto; criar cópias de `JsonMapper`, `JdbcTemplate`, `TransactionTemplate`, `KafkaTemplate` ou `MeterRegistry` alteraria a configuração e o ciclo de vida gerenciados pelo contêiner.

| Componente | Campo | Conclusão individual |
|---|---|---|
| `AuditHistoryConsumer` | `jsonMapper` | Falso positivo: colaborador Spring de serialização. |
| `AuditHistoryConsumer` | `jdbcTemplate` | Falso positivo: colaborador Spring de acesso JDBC. |
| `AuditHistoryConsumer` | `transactionTemplate` | Falso positivo: colaborador Spring de transação. |
| `AuditOutboxEnvelopeSerializer` | `jsonMapper` | Falso positivo: colaborador Spring de serialização. |
| `EmployeeEventLoggingConsumer` | `jsonMapper` | Falso positivo: colaborador Spring de serialização. |
| `EmployeeEventLoggingConsumer` | `transactionTemplate` | Falso positivo: colaborador Spring de transação. |
| `EmployeeHistoryConsumer` | `jsonMapper` | Falso positivo: colaborador Spring de serialização. |
| `EmployeeHistoryConsumer` | `transactionTemplate` | Falso positivo: colaborador Spring de transação. |
| `EmployeeOutboxEnvelopeSerializer` | `jsonMapper` | Falso positivo: colaborador Spring de serialização. |
| `TransactionalOutboxPublisher` | `kafkaTemplate` | Falso positivo: colaborador Spring de publicação Kafka. |
| `TransactionalOutboxPublisher` | `transactionTemplate` | Falso positivo: colaborador Spring de transação. |
| `TransactionalOutboxPublisher` | `meterRegistry` | Falso positivo: colaborador Spring de métricas. |
| `ProcessedEventStore` | `jdbcTemplate` | Falso positivo: colaborador Spring de acesso JDBC. |
| `SpringTransactionRunner` | `transactionTemplate` | Falso positivo: colaborador Spring de transação. |

As anotações Java genéricas não foram reconhecidas pelo detector nessa regra. Foram substituídas somente nesses 14 campos por `@SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "...")`, e foi incluída `spotbugs-annotations` 4.9.3 com escopo `provided`. A categoria `EI_EXPOSE_REP2` continua habilitada para os demais componentes.

## Correções adicionais encontradas

`PeopleManagementApplicationTests` importa `TestcontainersConfiguration` e, portanto, é um teste de integração PostgreSQL. Ele ainda era selecionado pelo Surefire, causando uma falha local quando o Docker não está disponível. A configuração foi corrigida para excluí-lo do Surefire e incluí-lo explicitamente no Failsafe; o teste permanece obrigatório na validação externa com Docker.

O relatório JaCoCo existente demonstrava 69,2% de ramificações na camada de aplicação, abaixo dos 85% definidos no ADR-0007, apesar de o agregado global passar. Os ramos não cobertos eram validações de limites em `PageRequest` e `EmployeePage`, e a aplicação de valor padrão em `SearchEmployeesQuery`. Foram adicionados testes comportamentais para essas garantias e os limites passaram a ser aplicados por pacote de domínio e aplicação, além do agregado global. Nenhum limite foi reduzido.

## Verificações observadas

| Verificação | Evidência | Resultado |
|---|---|---|
| SpotBugs inicial | relatório externo e `target/spotbugsXml.xml` | 14 `EI_EXPOSE_REP2`; todos analisados individualmente acima. |
| `./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" test` (tentativa anterior) | Surefire | Reprovado com 1 erro: `PeopleManagementApplicationTests` tentou iniciar Testcontainers sem Docker. A causa foi corrigida pela separação Surefire/Failsafe. |
| `./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" test` | Surefire | Aprovado: 95 testes, zero falhas, erros ou ignorados, em 17,828 s. |
| `./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" compile spotbugs:check` | SpotBugs | Aprovado: zero ocorrências. |
| `./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" spotbugs:check` | SpotBugs | Aprovado: zero ocorrências, em 13,232 s. |
| `./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" verify -DskipITs` | Surefire, JaCoCo, Checkstyle e SpotBugs | Aprovado: 97 testes, zero falhas, erros ou ignorados; limites globais e por pacote JaCoCo atendidos; SpotBugs sem ocorrências; integrações Failsafe deliberadamente não executadas. Tempo: 33,928 s. |
| `target/failsafe-reports/failsafe-summary.xml` | Failsafe existente | 9 concluídos, zero falhas, erros ou ignorados. Não reexecutado, pois requer Docker. |
| `target/site/jacoco/jacoco.xml` | JaCoCo | O relatório após a verificação registra os limites atendidos. Houve advertência em cinco classes de infraestrutura porque `jacoco.exec` preservara dados de uma compilação anterior, sem `clean`; a advertência não atingiu os pacotes de domínio/aplicação avaliados, mas impede tratar esta execução incremental como evidência final de cobertura. |
| `target/checkstyle-result.xml` e `checkstyle:check` | Checkstyle | O relatório existente contém 3.212 ocorrências, todas `warning` e zero `error`, sobretudo Javadoc, indentação e ordem de imports do perfil Google. A execução `check` informou zero violações porque o limiar atual considera `error`; portanto, os avisos permanecem uma lacuna de qualidade, não uma aprovação material. Não foram suprimidos, desabilitados ou reclassificados. |

## Limitações e pendências

- A suíte Failsafe e o `verify` completo não foram executados no sandbox porque dependem de Docker; a separação corrigida deve ser validada externamente.
- A evidência final de cobertura requer `clean verify` externo para evitar a mescla de dados JaCoCo de execuções incrementais.
- Os 3.212 avisos do Checkstyle são uma pendência de qualidade preexistente e extensa. A configuração atual não os reprova porque o limiar é `error`; elevá-lo sem primeiro corrigir o código apenas deslocaria a falha para uma dívida existente. Eles não foram ocultados nem o critério de análise foi reduzido.
- Nenhum commit foi realizado.

## Validação humana externa posterior

Em 2026-12-11 às 11:11:49, o responsável executou externamente a verificação completa. O resultado informado foi `BUILD SUCCESS` em 1min54s. Os relatórios gerados pela execução registram 97 testes Surefire e 10 testes Failsafe, todos aprovados, totalizando 107 testes com zero falhas, erros ou ignorados. As metas JaCoCo foram atingidas, não houve violações bloqueantes do Checkstyle e o SpotBugs não encontrou ocorrências.

Os números extraídos dos relatórios finais são:

| Escopo | Linhas | Ramificações |
|---|---:|---:|
| Global | 819/889 (92,13%) | 164/213 (76,99%) |
| Domínio | 201/203 (99,01%) | 87/90 (96,67%) |
| Aplicação | 154/154 (100,00%) | 26/26 (100,00%) |

O relatório Checkstyle contém 3.258 avisos de severidade `warning`; a validação externa confirmou que não há violações bloqueantes. Esses avisos permanecem documentados como limitação conhecida, sem supressão global.
