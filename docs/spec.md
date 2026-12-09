# People Management — Especificação Técnica

- **Versão:** 1.0.0
- **Status:** Aceio
- **Data:** 2026-12-09
- **Responsável:** Douglas Deschamps

## 1. Objetivo

Implementar um serviço backend para gerenciamento de colaboradores, departamentos e cargos, contemplando comunicação assíncrona, auditoria de dados, rastreabilidade, extensibilidade e mecanismos automatizados de garantia de qualidade.

Esta especificação consolida os requisitos estabelecidos no PRD e as decisões arquiteturais aprovadas.

## 2. Documentos normativos

| Documento | Responsabilidade |
|---|---|
| docs/prd.md | Requisitos funcionais, regras de negócio e auditoria |
| ADR-0001 | Monólito modular |
| ADR-0002 | Arquitetura hexagonal |
| ADR-0003 | Persistência, auditoria e controle transacional |
| ADR-0004 | Mensageria e contratos de eventos |
| ADR-0005 | Modelagem do domínio |
| ADR-0006 | Contratos da API REST |
| ADR-0007 | Estratégia de testes e qualidade |
| ADR-0008 | Engenharia com agentes de IA |
| AGENTS.md | Instruções operacionais dos agentes |
| AI_USAGE.md | Diário de engenharia com agentes |

Inconsistências entre documentos deverão ser identificadas e submetidas à revisão humana antes da implementação dos componentes afetados.

## 3. Identificação do projeto

| Propriedade | Valor |
|---|---|
| Nome | people-management |
| Group ID | com.douglasgd |
| Artifact ID | people-management |
| Pacote raiz | com.douglasgd.peoplemanagement |
| Empacotamento | JAR |
| Gerenciamento de dependências | Maven |
| Branch principal | main |
| Idioma do código | Inglês |
| Idioma da documentação | Português |
| Convenção de commits | Conventional Commits |

## 4. Stack tecnológica

| Componente | Tecnologia |
|---|---|
| Linguagem | Java 21 LTS |
| Framework | Spring Boot 4.1.3 |
| Interface HTTP | Spring MVC |
| Persistência | Spring Data JPA / Hibernate |
| Banco de dados | PostgreSQL |
| Migrations | Flyway |
| Mensageria | Apache Kafka |
| Consistência de eventos | Transactional Outbox Pattern |
| Serialização | Jackson / JSON |
| Validação | Jakarta Bean Validation |
| Documentação da API | SpringDoc OpenAPI / Swagger UI |
| Observabilidade | Spring Boot Actuator |
| Testes unitários | JUnit Jupiter, Mockito e AssertJ |
| Testes HTTP | MockMvc |
| Testes de integração | Testcontainers |
| Testes arquiteturais | ArchUnit |
| Cobertura | JaCoCo |
| Análise estática | Checkstyle e SpotBugs |
| Containerização | Docker e Docker Compose |
| Integração contínua | GitHub Actions |
| Agente de implementação | Codex |

As versões das dependências complementares deverão ser verificadas antes de sua inclusão no projeto.

Dependências e plugins deverão possuir versões reproduzíveis, preferencialmente gerenciadas pelo Spring Boot quando aplicável.

## 5. Arquitetura

A aplicação será um monólito modular com arquitetura hexagonal e modelagem orientada ao domínio.

### 5.1. Módulos

| Módulo | Responsabilidade |
|---|---|
| employee | Gerenciamento de colaboradores |
| department | Gerenciamento de departamentos |
| position | Gerenciamento de cargos |
| audit | Histórico de versões dos registros |
| shared | Componentes genuinamente compartilhados |

### 5.2. Estrutura de referência

    src/main/java/com/douglasgd/peoplemanagement/
    ├── PeopleManagementApplication.java
    ├── employee/
    │   ├── domain/
    │   ├── application/
    │   ├── infrastructure/
    │   └── interfaces/
    ├── department/
    │   ├── domain/
    │   ├── application/
    │   ├── infrastructure/
    │   └── interfaces/
    ├── position/
    │   ├── domain/
    │   ├── application/
    │   ├── infrastructure/
    │   └── interfaces/
    ├── audit/
    └── shared/

### 5.3. Organização interna dos módulos de negócio

    domain/
    ├── model/
    ├── valueobject/
    ├── event/
    ├── service/
    └── exception/

    application/
    ├── port/
    │   ├── in/
    │   └── out/
    ├── usecase/
    ├── command/
    └── query/

    infrastructure/
    ├── persistence/
    ├── messaging/
    └── configuration/

    interfaces/
    ├── rest/
    └── messaging/

Os pacotes deverão ser criados conforme a necessidade efetiva de implementação.

### 5.4. Restrições

- O domínio deverá permanecer independente de frameworks.
- Os casos de uso deverão permanecer independentes de frameworks.
- Adaptadores deverão implementar ou utilizar portas.
- Entidades JPA deverão permanecer na infraestrutura.
- Controllers não deverão acessar diretamente a persistência.
- Módulos não deverão acessar detalhes internos de outros módulos.
- Dependências circulares serão proibidas.
- Regras de negócio não deverão ser duplicadas entre camadas.

As restrições detalhadas estão estabelecidas nos ADRs 0001 e 0002.

## 6. Modelo de domínio

### 6.1. Agregados

| Agregado | Identificador |
|---|---|
| Employee | EmployeeId |
| Department | DepartmentId |
| Position | PositionId |

Os identificadores deverão encapsular UUIDs.

Os agregados deverão possuir comportamentos explícitos, protegendo suas próprias invariantes.

### 6.2. Employee

| Atributo | Tipo |
|---|---|
| id | EmployeeId |
| name | EmployeeName |
| email | EmailAddress |
| departmentId | DepartmentId |
| positionId | PositionId |
| status | EmployeeStatus |
| createdAt | Instant |
| updatedAt | Instant |

Comportamentos iniciais:

- create
- deactivate
- isActive

Status permitidos:

- ACTIVE
- INACTIVE

### 6.3. Department

| Atributo | Tipo |
|---|---|
| id | DepartmentId |
| name | DepartmentName |
| costCenterCode | CostCenterCode |
| createdAt | Instant |
| updatedAt | Instant |

Comportamento inicial:

- create

### 6.4. Position

| Atributo | Tipo |
|---|---|
| id | PositionId |
| title | PositionTitle |
| level | PositionLevel |
| createdAt | Instant |
| updatedAt | Instant |

Comportamento inicial:

- create

Níveis permitidos:

- JUNIOR
- MID_LEVEL
- SENIOR

### 6.5. Objetos de valor

Deverão ser imutáveis, validar seus próprios valores e utilizar Java Records quando apropriado.

O objeto EmailAddress deverá remover espaços das extremidades, normalizar o endereço utilizando Locale.ROOT e validar o formato resultante.

Comparações de endereços de e-mail deverão utilizar o valor normalizado.

### 6.6. Serviços de domínio

Serviços de domínio inicialmente previstos:

- EmployeeRegistrationPolicy
- DepartmentUniquenessPolicy
- PositionUniquenessPolicy

Os serviços deverão representar políticas de negócio que não pertençam naturalmente a uma única entidade.

### 6.7. Controle temporal

O instante atual deverá ser fornecido aos comportamentos por meio de uma fonte de tempo controlável.

A criação e a reconstituição de entidades deverão possuir fluxos distintos, evitando a geração indevida de eventos durante o carregamento de registros existentes.

As demais invariantes estão estabelecidas no PRD e no ADR-0005.

## 7. Casos de uso

### 7.1. Casos de uso iniciais

| Caso de uso | Requisito |
|---|---|
| ListEmployeesUseCase | RF-001 |
| CreateEmployeeUseCase | RF-002 |
| DeactivateEmployeeUseCase | RF-003 |
| SearchEmployeesUseCase | RF-004 |
| CreateDepartmentUseCase | RF-005 |
| CreatePositionUseCase | RF-006 |

### 7.2. Cadastro de colaborador

1. Receber o comando de criação.
2. Construir e validar os objetos de valor.
3. Verificar a existência do departamento.
4. Verificar a existência do cargo.
5. Verificar a disponibilidade do e-mail.
6. Aplicar a política de cadastro.
7. Criar o agregado Employee.
8. Persistir o agregado.
9. Persistir o evento EmployeeCreatedEvent na Outbox.
10. Persistir o evento de auditoria na Outbox.
11. Confirmar a transação.
12. Retornar o resultado.

A gravação do colaborador e dos eventos deverá ser atômica.

### 7.3. Inativação de colaborador

1. Receber o identificador.
2. Localizar o colaborador.
3. Executar o comportamento de inativação.
4. Identificar se ocorreu alteração efetiva.
5. Persistir a alteração, quando aplicável.
6. Persistir EmployeeStatusChangedEvent na Outbox, quando aplicável.
7. Persistir o evento de auditoria correspondente, quando aplicável.
8. Confirmar a transação.
9. Retornar o resultado.

A repetição da operação sobre um colaborador inativo não deverá produzir efeitos persistentes adicionais.

### 7.4. Cadastro de departamentos e cargos

Os casos de uso deverão aplicar as políticas de domínio, verificar unicidade, persistir os agregados e registrar os eventos de auditoria na mesma transação.

### 7.5. Consultas

Os casos de uso de consulta deverão respeitar os contratos de paginação, ordenação e filtros estabelecidos no ADR-0006.

As consultas não deverão produzir eventos de alteração ou auditoria.

## 8. Persistência

### 8.1. Convenções

- PostgreSQL como banco de dados padrão.
- Tabelas e colunas em snake_case.
- Tabelas nomeadas no plural.
- UUID como identificador.
- TIMESTAMP WITH TIME ZONE para atributos temporais.
- JSONB para payloads de eventos.
- Controle otimista de concorrência quando aplicável.
- Flyway como responsável pela evolução do esquema.
- Hibernate configurado para validar o esquema.

### 8.2. Tabelas principais

| Tabela | Responsabilidade |
|---|---|
| departments | Departamentos |
| positions | Cargos |
| employees | Colaboradores |
| employee_events | Histórico de eventos de colaboradores |
| outbox_events | Controle de publicação de eventos |
| departments_log | Histórico de departamentos |
| positions_log | Histórico de cargos |
| employees_log | Histórico de colaboradores |
| employee_events_log | Histórico dos registros de eventos |

Tabelas adicionais de infraestrutura poderão ser introduzidas mediante necessidade justificada.

### 8.3. departments

| Coluna | Tipo |
|---|---|
| id | UUID |
| name | VARCHAR(100) |
| cost_center_code | VARCHAR(50) |
| created_at | TIMESTAMPTZ |
| updated_at | TIMESTAMPTZ |
| version | BIGINT |

Restrições:

- Chave primária em id.
- Nome obrigatório.
- Unicidade case-insensitive do nome.
- Código de centro de custo obrigatório e único.

### 8.4. positions

| Coluna | Tipo |
|---|---|
| id | UUID |
| title | VARCHAR(100) |
| level | VARCHAR |
| created_at | TIMESTAMPTZ |
| updated_at | TIMESTAMPTZ |
| version | BIGINT |

Restrições:

- Chave primária em id.
- Título obrigatório.
- Nível pertencente aos valores permitidos.
- Unicidade da combinação entre título e nível.

### 8.5. employees

| Coluna | Tipo |
|---|---|
| id | UUID |
| name | VARCHAR(150) |
| email | VARCHAR(254) |
| department_id | UUID |
| position_id | UUID |
| status | VARCHAR |
| created_at | TIMESTAMPTZ |
| updated_at | TIMESTAMPTZ |
| version | BIGINT |

Restrições:

- Chave primária em id.
- Nome obrigatório.
- E-mail obrigatório.
- E-mail armazenado em lowercase.
- Unicidade case-insensitive do e-mail.
- Chave estrangeira para departments.
- Chave estrangeira para positions.
- Status pertencente aos valores permitidos.
- Integridade dos atributos temporais.

Os identificadores dos departamentos e cargos deverão possuir índices adequados às consultas previstas.

### 8.6. employee_events

| Coluna | Tipo |
|---|---|
| id | UUID |
| event_id | UUID |
| employee_id | UUID |
| event_type | VARCHAR |
| event_version | INTEGER |
| aggregate_version | BIGINT |
| payload | JSONB |
| correlation_id | UUID |
| occurred_at | TIMESTAMPTZ |
| created_at | TIMESTAMPTZ |
| updated_at | TIMESTAMPTZ |

O event_id deverá possuir restrição de unicidade.

O histórico deverá permitir consultar os eventos associados ao colaborador sem depender dos registros mantidos pelo Kafka.

### 8.7. outbox_events

| Coluna | Tipo |
|---|---|
| id | UUID |
| aggregate_type | VARCHAR |
| aggregate_id | UUID |
| aggregate_version | BIGINT |
| event_type | VARCHAR |
| event_version | INTEGER |
| topic | VARCHAR |
| message_key | VARCHAR |
| payload | JSONB |
| status | VARCHAR |
| attempts | INTEGER |
| next_attempt_at | TIMESTAMPTZ |
| processing_started_at | TIMESTAMPTZ |
| processing_token | UUID |
| published_at | TIMESTAMPTZ |
| created_at | TIMESTAMPTZ |
| updated_at | TIMESTAMPTZ |

Deverão existir índices apropriados para recuperação dos eventos pendentes e recuperação de reservas expiradas.

### 8.8. Tabelas de auditoria

Cada tabela auditada deverá possuir uma contraparte com sufixo _log.

Cada registro histórico deverá conter:

- Identificador próprio.
- Identificador do registro original.
- Identificador único do evento de auditoria.
- Tipo de operação.
- Versão do registro original, quando aplicável.
- Cópia integral dos atributos do registro original.
- Datas originais de criação e atualização.
- Momento da ocorrência.
- Datas de criação e atualização do próprio registro histórico.

As tabelas históricas deverão utilizar restrições que impeçam duplicidade de eventos.

As tabelas de auditoria não deverão ser auditadas novamente.

## 9. Migrations

Localização:

    src/main/resources/db/migration/

Sequência inicial proposta:

| Migration | Responsabilidade |
|---|---|
| V1__create_departments.sql | Departamentos |
| V2__create_positions.sql | Cargos |
| V3__create_employees.sql | Colaboradores |
| V4__create_employee_events.sql | Histórico de eventos |
| V5__create_outbox_events.sql | Outbox |
| V6__create_audit_tables.sql | Tabelas de auditoria |

As migrations deverão conter as restrições, índices e garantias de integridade correspondentes.

Migrations aplicadas em ambientes compartilhados não deverão ser modificadas.

O agente deverá verificar a necessidade de módulos adicionais do Flyway para PostgreSQL antes da configuração definitiva do Maven.

## 10. Controle transacional

A infraestrutura deverá estabelecer limites transacionais ao redor dos casos de uso de escrita.

Os casos de uso e o domínio deverão permanecer independentes das anotações transacionais do Spring.

A implementação deverá garantir:

- Atomicidade entre alterações de negócio e registros da Outbox.
- Reversão integral em caso de falha.
- Ausência de publicação de eventos relativos a transações revertidas.
- Proteção contra sobrescritas concorrentes.
- Conversão apropriada de violações de integridade.

A configuração transacional poderá utilizar decoradores, proxies ou mecanismos programáticos do Spring, desde que preserve as fronteiras arquiteturais.

## 11. Transactional Outbox

### 11.1. Estados

- PENDING
- PROCESSING
- PUBLISHED
- FAILED

### 11.2. Publicação

O publicador deverá:

1. Identificar eventos elegíveis.
2. Reservar os eventos de maneira atômica.
3. Confirmar a transação de reserva.
4. Publicar os eventos no Kafka.
5. Aguardar confirmação do broker.
6. Atualizar a situação do registro em uma nova transação.
7. Reagendar falhas recuperáveis.

A transação de banco de dados não deverá permanecer aberta durante a comunicação com o Kafka.

### 11.3. Concorrência

A seleção e reserva de eventos poderão utilizar mecanismos como SELECT FOR UPDATE SKIP LOCKED.

A estratégia deverá impedir que publicadores concorrentes processem simultaneamente o mesmo evento enquanto sua reserva estiver válida.

Deverá preservar a ordem lógica dos eventos de um mesmo agregado, inclusive quando houver novas tentativas de publicação.

### 11.4. Recuperação

Reservas expiradas deverão ser recuperáveis.

A atualização do estado de publicação deverá verificar se o publicador ainda possui a reserva correspondente.

Eventos não publicados não deverão ser descartados silenciosamente.

A ocorrência de duplicidade deverá ser considerada possível.

### 11.5. Configurações

Valores iniciais propostos:

| Propriedade | Valor |
|---|---|
| Intervalo de consulta | 1 segundo |
| Tamanho do lote | 50 eventos |
| Validade da reserva | 60 segundos |
| Intervalo inicial de nova tentativa | 1 segundo |
| Multiplicador do intervalo | 2 |
| Intervalo máximo de nova tentativa | 5 minutos |

Os valores deverão ser configuráveis e validados durante os testes.

Não deverá haver descarte automático de eventos de auditoria após o esgotamento de tentativas.

## 12. Mensageria

### 12.1. Tópicos

    people-management.employee.events.v1
    people-management.audit.records.v1
    people-management.employee.events.v1.dlt
    people-management.audit.records.v1.dlt

### 12.2. Eventos

| Evento | Finalidade |
|---|---|
| EmployeeCreatedEvent | Comunicar a criação de um colaborador |
| EmployeeStatusChangedEvent | Comunicar alteração efetiva de status |
| RecordChangedEvent | Transportar o estado integral de um registro auditável |

### 12.3. Contratos

Os eventos deverão utilizar os envelopes, metadados, contratos e convenções definidos no ADR-0004.

### 12.4. Grupos de consumidores

    people-management-employee-history
    people-management-employee-logging
    people-management-audit

### 12.5. Garantias

- Entrega pelo menos uma vez.
- Idempotência dos consumidores.
- Ordenação por chave dentro das garantias definidas.
- Confirmação da mensagem após confirmação dos efeitos persistentes.
- Preservação do identificador original durante reprocessamentos.
- Encaminhamento de falhas permanentes ao Dead Letter Topic.
- Proteção dos dados pessoais contidos nos eventos.

## 13. Auditoria

### 13.1. Captura

Toda inclusão ou alteração efetiva de um registro auditável deverá produzir um evento contendo seu estado resultante.

O estado deverá ser capturado após a obtenção dos valores efetivamente persistidos, incluindo os atributos temporais e a versão do registro.

O evento deverá ser persistido na Outbox antes da confirmação da transação original.

### 13.2. Processamento

O consumidor de auditoria deverá:

1. Receber RecordChangedEvent.
2. Validar o contrato.
3. Identificar o tipo de registro auditado.
4. Persistir a cópia integral na tabela correspondente.
5. Garantir idempotência mediante restrição de unicidade.
6. Confirmar a transação.
7. Confirmar o processamento da mensagem.

### 13.3. Registro de eventos de colaboradores

O consumidor responsável pelo histórico de eventos deverá persistir EmployeeCreatedEvent e EmployeeStatusChangedEvent na tabela employee_events.

Essa persistência deverá produzir seu respectivo evento de auditoria na mesma transação.

O recebimento duplicado de um evento de colaborador não deverá criar registros adicionais de histórico ou auditoria.

### 13.4. Restrições

- Não consultar o registro atual para reconstruir versões históricas.
- Não alterar registros de auditoria existentes.
- Não excluir registros históricos pela aplicação.
- Não produzir auditoria das próprias tabelas históricas.
- Não produzir versões em operações sem alteração efetiva.
- Não registrar snapshots completos nos logs operacionais.

## 14. API REST

### 14.1. Endpoints

| Método | Endpoint versionado |
|---|---|
| GET | /api/v1/employees |
| POST | /api/v1/employees |
| DELETE | /api/v1/employees/{id} |
| GET | /api/v1/employees/search |
| POST | /api/v1/departments |
| POST | /api/v1/positions |

Os endpoints originais sem prefixo deverão permanecer acessíveis.

### 14.2. Contratos

Os formatos de entrada, saída, filtros, limites dos campos, paginação e códigos HTTP deverão seguir o ADR-0006.

### 14.3. Tratamento de erros

Utilizar Problem Details, conforme RFC 9457.

As respostas deverão utilizar códigos de erro estáveis, sem exposição de detalhes internos.

### 14.4. Correlação

Utilizar o cabeçalho:

    X-Correlation-ID

O identificador deverá ser propagado entre requisições, eventos e logs.

### 14.5. Documentação

Endpoints previstos:

    /swagger-ui/index.html
    /v3/api-docs

Os contratos deverão permanecer consistentes com a documentação OpenAPI.

## 15. Configuração da aplicação

Utilizar arquivos YAML e variáveis de ambiente.

Estrutura prevista:

    src/main/resources/
    ├── application.yaml
    ├── application-local.yaml
    └── db/
        └── migration/

Configurações específicas dos testes deverão permanecer em src/test/resources quando necessárias.

Variáveis de ambiente previstas:

| Variável | Responsabilidade |
|---|---|
| SERVER_PORT | Porta HTTP |
| DB_HOST | Endereço do PostgreSQL |
| DB_PORT | Porta do PostgreSQL |
| DB_NAME | Nome do banco |
| DB_USERNAME | Usuário do banco |
| DB_PASSWORD | Senha do banco |
| KAFKA_BOOTSTRAP_SERVERS | Endereços dos brokers Kafka |

Configuração inicial de execução local:

| Componente | Valor |
|---|---|
| Aplicação | Porta 8080 |
| PostgreSQL | Porta 5432 |
| Kafka | Porta 9092 |
| Banco de dados | people_management |

Credenciais locais deverão ser específicas para desenvolvimento e não deverão representar credenciais reais de produção.

O repositório poderá disponibilizar um arquivo .env.example contendo valores exclusivamente ilustrativos.

## 16. Containerização

A aplicação deverá possuir:

    Dockerfile
    docker-compose.yml
    .dockerignore
    .env.example

### 16.1. Dockerfile

Deverá utilizar:

- Construção em múltiplos estágios.
- Java 21.
- Artefato executável JAR.
- Usuário sem privilégios administrativos.
- Imagem de execução compatível com os requisitos da aplicação.

### 16.2. Docker Compose

Serviços inicialmente previstos:

| Serviço | Responsabilidade |
|---|---|
| app | People Management |
| postgres | Banco de dados |
| kafka | Mensageria |

O Kafka deverá utilizar KRaft, evitando a necessidade de um serviço ZooKeeper adicional.

As imagens deverão possuir versões explícitas.

Deverão ser configurados mecanismos de verificação de saúde e persistência dos dados quando aplicável.

A aplicação deverá poder ser executada diretamente pelo Java ou pelo Maven, utilizando PostgreSQL e Kafka locais ou disponibilizados em containers.

## 17. Observabilidade

### 17.1. Actuator

Endpoints inicialmente previstos:

    /actuator/health
    /actuator/info
    /actuator/metrics

A exposição deverá ser limitada aos endpoints necessários.

### 17.2. Logs

Utilizar logs estruturados contendo, quando aplicável:

- Timestamp.
- Nível.
- Componente.
- Mensagem.
- correlationId.
- eventId.
- aggregateId.
- eventType.
- Resultado da operação.

### 17.3. Métricas

Monitorar:

- Eventos pendentes na Outbox.
- Eventos publicados.
- Falhas de publicação.
- Tentativas de reprocessamento.
- Reservas expiradas.
- Eventos duplicados.
- Atraso dos consumidores.
- Mensagens encaminhadas ao Dead Letter Topic.
- Tempo de processamento da auditoria.

A indisponibilidade temporária do Kafka não deverá impedir operações de escrita que possam persistir seus eventos na Outbox.

As verificações de saúde deverão distinguir dependências indispensáveis à execução daquelas cuja indisponibilidade pode ser temporariamente tolerada.

## 18. Testes e qualidade

Aplicar integralmente a estratégia estabelecida no ADR-0007.

### 18.1. Cobertura mínima

| Escopo | Linhas | Ramificações |
|---|---:|---:|
| Domínio | 95% | 90% |
| Aplicação | 90% | 85% |
| Global | 80% | 70% |

### 18.2. Comandos

Testes unitários e arquiteturais:

    ./mvnw test

Verificação completa:

    ./mvnw clean verify

Construção do artefato:

    ./mvnw package

### 18.3. Rastreabilidade

Manter a matriz de requisitos e testes em:

    docs/testing/requirements-traceability.md

### 18.4. Salvaguardas

As verificações deverão contemplar:

- Integridade arquitetural.
- Regras de negócio.
- Contratos HTTP.
- Persistência.
- Migrations.
- Concorrência.
- Atomicidade.
- Idempotência.
- Mensageria.
- Auditoria.
- Privacidade.
- Análise estática.
- Cobertura.
- Detecção de segredos.

## 19. Engenharia com agentes

Aplicar as regras estabelecidas no ADR-0008.

### 19.1. Skills previstas

    .agents/skills/domain-modeling/
    .agents/skills/application-use-case/
    .agents/skills/persistence-and-migrations/
    .agents/skills/rest-api/
    .agents/skills/messaging-and-outbox/
    .agents/skills/audit-history/
    .agents/skills/automated-testing/
    .agents/skills/engineering-review/

### 19.2. Documentação

    AGENTS.md
    AI_USAGE.md
    docs/skills/README.md
    docs/skills/evaluation/
    docs/ai-sessions/

### 19.3. Restrições

Os agentes deverão operar dentro do escopo aprovado.

Alterações de requisitos, arquitetura, permissões ou critérios de qualidade deverão ser submetidas à aprovação humana.

Resultados de testes, intervenções, sessões e evidências não deverão ser inventados.

## 20. Integração contínua

Localização prevista:

    .github/workflows/ci.yml

A integração contínua deverá executar a verificação completa do Maven e disponibilizar os relatórios produzidos.

As alterações deverão utilizar branches específicas e pull requests após a preparação inicial do projeto.

## 21. Plano de implementação

### Fase 1 — Preparação da engenharia

- Consolidar PRD, ADRs e especificação técnica.
- Inicializar AI_USAGE.md.
- Configurar AGENTS.md.
- Validar o ambiente Codex.
- Criar as primeiras skills.
- Definir seus cenários de avaliação.
- Preparar o repositório remoto.
- Configurar as salvaguardas iniciais.

### Fase 2 — Domínio

- Implementar objetos de valor.
- Implementar identificadores.
- Implementar enumerações.
- Implementar agregados.
- Implementar serviços de domínio.
- Implementar eventos de domínio.
- Implementar testes unitários.

### Fase 3 — Aplicação

- Implementar portas de entrada.
- Implementar portas de saída.
- Implementar comandos e consultas.
- Implementar casos de uso.
- Implementar testes de aplicação.

### Fase 4 — Persistência

- Configurar PostgreSQL.
- Implementar migrations.
- Implementar modelos JPA.
- Implementar adaptadores de persistência.
- Implementar controle temporal e concorrência.
- Implementar testes de integração.

### Fase 5 — Mensageria e auditoria

- Configurar Kafka.
- Implementar contratos de eventos.
- Implementar Outbox.
- Implementar publicadores.
- Implementar consumidores.
- Implementar histórico de eventos.
- Implementar auditoria.
- Implementar tratamento de falhas e reprocessamento.

### Fase 6 — API REST

- Implementar controllers.
- Implementar contratos HTTP.
- Implementar validação.
- Implementar paginação e filtros.
- Implementar tratamento de erros.
- Implementar correlação.
- Configurar OpenAPI.

### Fase 7 — Containerização e integração

- Implementar Dockerfile.
- Implementar Docker Compose.
- Configurar observabilidade.
- Configurar integração contínua.
- Executar testes de ponta a ponta.

### Fase 8 — Revisão e entrega

- Revisar requisitos.
- Verificar cobertura.
- Executar salvaguardas.
- Avaliar a eficácia das skills.
- Consolidar evidências reais.
- Finalizar AI_USAGE.md.
- Finalizar README.md.
- Elaborar diagrama arquitetural.
- Revisar segurança e privacidade.
- Preparar a defesa técnica.

A ordem poderá ser refinada para favorecer entregas incrementais e validação antecipada de riscos, sem comprometer os requisitos aprovados.

## 22. Critérios de aceitação da entrega

A entrega deverá:

- Implementar todos os endpoints obrigatórios.
- Preservar as regras de negócio.
- Publicar e consumir os eventos obrigatórios.
- Registrar o histórico de eventos.
- Preservar integralmente as versões dos registros auditados.
- Garantir consistência transacional.
- Tratar duplicidade de mensagens.
- Executar localmente com ou sem containerização da aplicação.
- Disponibilizar documentação OpenAPI.
- Atender aos critérios de qualidade.
- Possuir documentação técnica atualizada.
- Possuir skills efetivamente utilizadas e avaliadas.
- Preservar evidências reais de desenvolvimento.
- Possuir pelo menos cinco intervenções humanas reais documentadas.
- Possuir histórico Git e pull requests preservados.
- Permitir que outro desenvolvedor evolua o sistema utilizando a documentação e o kit de engenharia.

## 23. Limitações de escopo

A entrega representa uma solução técnica de avaliação, não um sistema bancário homologado para produção.

Não fazem parte do escopo inicial:

- Interface gráfica.
- Autenticação corporativa.
- Autorização baseada em perfis.
- Integração com sistemas bancários reais.
- Infraestrutura de alta disponibilidade.
- Recuperação de desastres em ambiente produtivo.
- Políticas definitivas de retenção de dados pessoais.
- Implantação em produção.

Essas necessidades deverão ser avaliadas antes de uma eventual utilização real.

## 24. Evolução da especificação

Alterações deverão ser versionadas e justificadas.

Mudanças de requisitos deverão ser registradas no PRD.

Mudanças arquiteturais deverão ser registradas nos ADRs correspondentes ou em novos ADRs.

As skills e os testes afetados deverão ser revisados.

A implementação não deverá substituir silenciosamente as decisões aprovadas.

## 25. Referências

- Especificação original do desafio técnico.
- docs/prd.md
- docs/adr/0001-modular-monolith.md
- docs/adr/0002-hexagonal-architecture.md
- docs/adr/0003-persistence-and-audit.md
- docs/adr/0004-messaging-and-event-contracts.md
- docs/adr/0005-domain-modeling.md
- docs/adr/0006-rest-api-contracts.md
- docs/adr/0007-testing-and-quality.md
- docs/adr/0008-ai-agent-engineering.md