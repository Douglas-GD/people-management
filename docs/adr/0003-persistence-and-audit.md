# ADR-0003 — Persistência, auditoria e controle transacional

- **Status:** Aceito
- **Data:** 2026-12-09
- **Responsável:** Douglas Deschamps

## 1. Contexto

O People Management deverá garantir a consistência dos dados, a rastreabilidade das alterações e a preservação do histórico de versões dos registros.

Conforme definido no PRD, cada inclusão ou alteração de um registro de negócio deverá gerar uma cópia integral de seu estado em uma tabela de auditoria correspondente.

O processamento da auditoria deverá ocorrer de forma assíncrona, sem comprometer a integridade dos dados em situações de falha ou indisponibilidade temporária dos componentes de mensageria.

## 2. Tecnologias adotadas

| Componente | Tecnologia |
|---|---|
| Banco de dados | PostgreSQL |
| Persistência | Jakarta Persistence API (JPA) |
| Implementação JPA | Hibernate |
| Versionamento do banco | Flyway |
| Mensageria | Apache Kafka |
| Consistência transacional | Transactional Outbox Pattern |
| Testes de integração | Testcontainers |

## 3. Alternativas consideradas

### 3.1. Auditoria síncrona

Gravar o registro principal e seu histórico diretamente na mesma transação.

**Vantagens:**

- Consistência imediata.
- Simplicidade de implementação.
- Garantia transacional entre os registros.

**Desvantagens:**

- Aumento do trabalho realizado durante a requisição.
- Acoplamento entre persistência e auditoria.
- Não atende à decisão de processamento assíncrono estabelecida no PRD.

### 3.2. Publicação direta no Kafka

Persistir o registro e publicar uma mensagem diretamente no Kafka.

**Vantagens:**

- Implementação relativamente simples.
- Processamento assíncrono.
- Desacoplamento entre produtores e consumidores.

**Desvantagens:**

- Possibilidade de perda de eventos entre a confirmação da transação e a publicação da mensagem.
- Possibilidade de publicação de eventos referentes a transações não confirmadas.
- Dificuldade de garantir atomicidade entre PostgreSQL e Kafka.

### 3.3. Transactional Outbox Pattern

Persistir os dados de negócio e os eventos pendentes de publicação na mesma transação do banco de dados.

Um componente independente será responsável por publicar posteriormente esses eventos no Kafka.

**Vantagens:**

- Atomicidade entre a alteração dos dados e o registro da intenção de publicação.
- Possibilidade de reprocessamento.
- Resiliência à indisponibilidade temporária do Kafka.
- Desacoplamento entre operações de negócio e processamento assíncrono.
- Preservação das versões intermediárias dos registros.

**Desvantagens:**

- Necessidade de uma tabela adicional.
- Necessidade de um publicador independente.
- Consistência eventual das informações de auditoria.
- Necessidade de tratamento de mensagens duplicadas.

## 4. Decisão

Adotar PostgreSQL como banco de dados principal, utilizando JPA, Hibernate e Flyway.

Utilizar o Transactional Outbox Pattern para garantir que os eventos de negócio e de auditoria não sejam perdidos entre a persistência dos dados e sua publicação no Kafka.

## 5. Convenções de persistência

| Elemento | Convenção |
|---|---|
| Nomes das tabelas | snake_case, plural |
| Nomes das colunas | snake_case |
| Identificadores principais | UUID |
| Tipo temporal no PostgreSQL | TIMESTAMP WITH TIME ZONE |
| Tipo temporal no Java | Instant |
| Referência temporal | UTC |
| Tabelas de auditoria | Sufixo _log |
| Controle de concorrência | Versionamento otimista quando aplicável |

Os identificadores UUID deverão ser gerados antes da persistência quando necessários à criação de entidades e eventos de domínio.

As entidades JPA deverão permanecer na camada de infraestrutura, sem introduzir dependências de persistência no domínio.

## 6. Estrutura inicial de tabelas

| Tabela | Responsabilidade | Auditoria |
|---|---|---|
| employees | Colaboradores | employees_log |
| departments | Departamentos | departments_log |
| positions | Cargos | positions_log |
| employee_events | Histórico de eventos de negócio | employee_events_log |
| outbox_events | Eventos pendentes de publicação | Não aplicável |
| flyway_schema_history | Controle de migrations | Não aplicável |

As tabelas de auditoria e as tabelas internas de infraestrutura não deverão gerar auditoria sobre si mesmas.

## 7. Controle temporal

Todas as tabelas gerenciadas pela aplicação deverão possuir:

- created_at
- updated_at

O campo created_at deverá ser preenchido na criação do registro e permanecer imutável.

O campo updated_at deverá ser preenchido na criação e atualizado quando houver alteração efetiva.

Tabelas internas gerenciadas por ferramentas externas, como flyway_schema_history, ficam dispensadas dessa convenção.

## 8. Estrutura das tabelas de auditoria

Cada tabela de auditoria deverá armazenar uma cópia integral dos campos da tabela original, além dos metadados necessários à identificação da operação.

### 8.1. Metadados de auditoria

| Campo | Responsabilidade |
|---|---|
| id | Identificador único do registro de auditoria |
| original_id | Identificador do registro original |
| event_id | Identificador único do evento de auditoria |
| operation | Tipo de operação |
| original_created_at | Data de criação do registro original |
| original_updated_at | Data da alteração do registro original |
| occurred_at | Momento da operação original |
| created_at | Momento de gravação da auditoria |
| updated_at | Momento de gravação da auditoria |

O identificador original não poderá ser utilizado como chave primária da tabela de auditoria, pois um mesmo registro poderá possuir múltiplas versões.

O campo event_id deverá possuir uma restrição de unicidade para garantir a idempotência do processamento.

Os demais campos deverão reproduzir os atributos da tabela auditada.

### 8.2. Operações auditáveis

| Operação | Descrição |
|---|---|
| INSERT | Criação de um registro |
| UPDATE | Alteração efetiva de um registro |

A inativação lógica de um colaborador será considerada uma operação UPDATE.

### 8.3. Imutabilidade

As tabelas de auditoria deverão operar exclusivamente por inclusão de registros.

Não deverão ser disponibilizadas operações de alteração ou exclusão dos registros históricos pela aplicação.

Os registros de auditoria deverão possuir created_at e updated_at iguais, uma vez que não serão alterados após sua criação.

## 9. Transactional Outbox Pattern

### 9.1. Estrutura inicial da tabela outbox_events

| Campo | Responsabilidade |
|---|---|
| id | Identificador único do evento |
| aggregate_type | Tipo de agregado relacionado |
| aggregate_id | Identificador do agregado |
| event_type | Tipo de evento |
| event_version | Versão do contrato do evento |
| payload | Conteúdo necessário ao processamento |
| status | Situação da publicação |
| attempts | Quantidade de tentativas |
| next_attempt_at | Próxima tentativa de publicação |
| published_at | Momento da confirmação da publicação |
| created_at | Momento de criação |
| updated_at | Momento da última atualização |

### 9.2. Estados de publicação

| Estado | Descrição |
|---|---|
| PENDING | Aguardando publicação |
| PROCESSING | Publicação em andamento |
| PUBLISHED | Publicação confirmada pelo Kafka |
| FAILED | Falha que exige nova tentativa ou intervenção |

Eventos que permaneçam em PROCESSING após falha do publicador deverão ser recuperáveis.

### 9.3. Garantias

A alteração do registro e a criação dos respectivos eventos na tabela outbox_events deverão ocorrer dentro da mesma transação.

Caso a transação seja revertida, tanto a alteração quanto os eventos deverão ser descartados.

A publicação no Kafka deverá ocorrer somente após a confirmação da transação.

O evento somente será considerado publicado após confirmação do Kafka.

## 10. Fluxo de processamento

### 10.1. Transação principal

1. Receber a solicitação.
2. Validar os dados.
3. Executar o caso de uso.
4. Aplicar as regras de negócio.
5. Persistir o registro principal.
6. Capturar o estado resultante do registro.
7. Persistir os eventos de negócio e auditoria na tabela outbox_events, conforme aplicável.
8. Confirmar a transação.
9. Retornar o resultado da operação.

### 10.2. Publicação assíncrona

1. Consultar eventos pendentes de publicação.
2. Reservar os eventos para processamento, evitando concorrência indevida.
3. Publicar os eventos no Kafka.
4. Aguardar a confirmação da publicação.
5. Atualizar a situação dos eventos.
6. Reagendar eventos cuja publicação tenha falhado.

### 10.3. Processamento da auditoria

1. Receber o evento de auditoria.
2. Validar seu contrato.
3. Verificar se o evento já foi processado.
4. Persistir a cópia integral do registro na tabela de auditoria correspondente.
5. Confirmar a transação do consumidor.
6. Confirmar o processamento da mensagem no Kafka.

O consumidor não deverá consultar o estado atual do registro original para reconstruir o histórico.

O estado deverá estar disponível no próprio evento de auditoria, preservando inclusive versões intermediárias.

## 11. Eventos de negócio e auditoria

Os eventos de negócio representam acontecimentos relevantes para o domínio.

Exemplos:

- EmployeeCreatedEvent
- EmployeeStatusChangedEvent

Os eventos de auditoria representam alterações nos registros persistidos.

Ambos deverão possuir responsabilidades distintas, mesmo quando originados pela mesma operação.

A persistência de um evento de negócio na tabela employee_events também deverá gerar sua correspondente operação de auditoria.

O registro de uma operação de auditoria não deverá produzir novos eventos de auditoria.

## 12. Consistência eventual e idempotência

A comunicação assíncrona utilizará a garantia de entrega pelo menos uma vez (At-Least-Once Delivery), admitindo a possibilidade de recebimento duplicado.

Os consumidores deverão ser idempotentes.

A garantia de idempotência deverá utilizar restrições de unicidade no banco de dados, não dependendo exclusivamente de verificações prévias realizadas pela aplicação.

A ordem lógica das alterações deverá ser preservada por registro, utilizando informações de versionamento quando necessário.

Não será assumida uma garantia global de processamento exatamente uma vez.

## 13. Versionamento do banco de dados

Todas as alterações estruturais deverão ser realizadas por migrations Flyway.

Localização:

    src/main/resources/db/migration/

Convenção:

    V1__create_departments.sql
    V2__create_positions.sql
    V3__create_employees.sql

Migrations já aplicadas em ambientes compartilhados não deverão ser modificadas.

O Hibernate deverá validar a estrutura existente, sem criar ou atualizar automaticamente o esquema do banco.

A configuração prevista será:

    spring.jpa.hibernate.ddl-auto=validate

## 14. Segurança e privacidade

Os registros históricos deverão receber o mesmo nível de proteção dos registros originais.

Eventos que contenham dados pessoais deverão ser restritos aos consumidores autorizados.

Os logs de aplicação não deverão conter o conteúdo integral dos registros de colaboradores.

Dados pessoais reais, credenciais e informações sensíveis não deverão ser incluídos nas sessões de agentes de inteligência artificial, no repositório público ou nos testes.

Os testes deverão utilizar dados sintéticos.

## 15. Verificação automatizada

Deverão ser implementados testes para verificar:

- Criação dos registros e respectivos eventos.
- Reversão de transações.
- Preservação das versões intermediárias.
- Publicação posterior à confirmação da transação.
- Indisponibilidade temporária do Kafka.
- Reprocessamento de eventos.
- Idempotência dos consumidores.
- Controle de concorrência.
- Imutabilidade dos registros históricos pela aplicação.
- Integridade das migrations.
- Controle temporal dos registros.
- Ausência de recursividade no mecanismo de auditoria.

Os testes de integração deverão utilizar PostgreSQL e Kafka reais por meio de Testcontainers.

## 16. Engenharia com agentes de IA

As skills relacionadas à persistência, mensageria e auditoria deverão incorporar as regras estabelecidas neste documento.

Agentes não deverão:

- Alterar migrations previamente aplicadas em ambientes compartilhados.
- Introduzir persistência direta no domínio.
- Publicar eventos antes da confirmação da transação.
- Ignorar a criação de registros de auditoria.
- Criar mecanismos recursivos de auditoria.
- Expor informações sensíveis.
- Remover salvaguardas transacionais para simplificar implementações.

## 17. Consequências

O sistema terá consistência transacional entre as alterações de negócio e as intenções de publicação de eventos.

A atualização das tabelas de auditoria ocorrerá de forma assíncrona, com consistência eventual.

O aumento do volume de armazenamento decorrente da manutenção das versões históricas deverá ser considerado na evolução do sistema.

A operação do sistema exigirá monitoramento dos eventos pendentes, falhas de publicação e atrasos no processamento.

Políticas definitivas de retenção, arquivamento e descarte seguro de dados deverão ser estabelecidas antes de uma implantação em produção.

## 18. Participação da inteligência artificial

O responsável pelo projeto estabeleceu a necessidade de controle temporal e manutenção de cópias integrais dos registros em tabelas de auditoria.

A inteligência artificial propôs o Transactional Outbox Pattern, os mecanismos de idempotência, as convenções de persistência e as estratégias de recuperação de falhas.

As propostas deverão ser revisadas pelo responsável pelo projeto.

## 19. Referências

- docs/prd.md
- docs/adr/0001-modular-monolith.md
- docs/adr/0002-hexagonal-architecture.md
- Especificação original do desafio técnico.