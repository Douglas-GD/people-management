# ADR-0004 — Mensageria e contratos de eventos

- **Status:** Aceito
- **Data:** 2026-12-09
- **Responsável:** Douglas Deschamps

## 1. Contexto

O People Management deverá disponibilizar mecanismos de comunicação assíncrona para processamento interno e integração futura com outros sistemas.

A especificação original estabelece a publicação obrigatória dos eventos EmployeeCreatedEvent e EmployeeStatusChangedEvent, indicando Apache Kafka como tecnologia preferencial.

Adicionalmente, o PRD estabelece a necessidade de processamento assíncrono das operações de auditoria.

A comunicação deverá preservar os limites da arquitetura hexagonal, garantindo que o domínio e os casos de uso permaneçam independentes da tecnologia de mensageria.

## 2. Alternativas consideradas

### 2.1. Spring Events com @Async

**Vantagens:**

- Simplicidade de implementação.
- Menor necessidade de infraestrutura.

**Desvantagens:**

- Comunicação predominantemente interna.
- Ausência de persistência durável nativa das mensagens.
- Limitações para integração com sistemas externos.

### 2.2. RabbitMQ

**Vantagens:**

- Mensageria consolidada.
- Flexibilidade no roteamento de mensagens.
- Suporte a confirmações e reprocessamento.

**Desvantagens:**

- Menor adequação ao modelo de retenção e reprodução de eventos pretendido.
- Não corresponde à preferência tecnológica expressa no desafio.

### 2.3. Apache Kafka

**Vantagens:**

- Persistência e retenção configurável de eventos.
- Possibilidade de reprocessamento.
- Escalabilidade por particionamento.
- Ordenação dentro de uma partição.
- Múltiplos grupos de consumidores independentes.
- Adequação à integração entre sistemas.

**Desvantagens:**

- Maior complexidade operacional.
- Necessidade de gerenciamento de tópicos, partições e consumidores.
- Necessidade de tratamento explícito de duplicidade e ordenação.

## 3. Decisão

Adotar Apache Kafka como plataforma de mensageria, utilizando Spring for Apache Kafka na implementação dos adaptadores.

A publicação de eventos deverá respeitar o Transactional Outbox Pattern estabelecido no ADR-0003.

O domínio não deverá conhecer tópicos, partições, produtores, consumidores ou outras particularidades do Kafka.

## 4. Classificação dos eventos

### 4.1. Eventos de domínio

Representam acontecimentos relevantes para as regras de negócio.

Exemplos:

- EmployeeCreatedEvent
- EmployeeStatusChangedEvent

São produzidos pelo domínio e independentes dos contratos tecnológicos utilizados na comunicação externa.

### 4.2. Eventos de integração

Representam contratos de comunicação entre módulos e sistemas.

São construídos a partir dos acontecimentos de negócio e disponibilizados por meio da infraestrutura de mensageria.

### 4.3. Eventos de auditoria

Representam alterações efetivamente realizadas nos registros persistidos.

Deverão conter o estado integral do registro no momento da operação.

Não deverão depender de consultas posteriores ao registro original para reconstruir seu estado histórico.

## 5. Organização dos tópicos

Os tópicos deverão utilizar nomes em inglês, letras minúsculas e componentes separados por pontos.

Convenção:

    people-management.<context>.<category>.v<major-version>

Tópicos iniciais:

| Tópico | Finalidade |
|---|---|
| people-management.employee.events.v1 | Eventos de negócio dos colaboradores |
| people-management.audit.records.v1 | Eventos de auditoria |
| people-management.employee.events.v1.dlt | Eventos de colaboradores com falha de processamento |
| people-management.audit.records.v1.dlt | Eventos de auditoria com falha de processamento |

Novos tópicos deverão ser criados quando houver necessidade concreta de isolamento, segurança, escalabilidade ou diferentes políticas de retenção.

Não será criado automaticamente um tópico para cada entidade ou operação.

## 6. Contrato das mensagens

As mensagens deverão utilizar JSON como formato de serialização inicial.

Todos os eventos de integração e auditoria deverão possuir um envelope padronizado.

### 6.1. Metadados obrigatórios

| Campo | Descrição |
|---|---|
| eventId | Identificador único do evento |
| eventType | Tipo do evento |
| eventVersion | Versão do contrato |
| source | Módulo produtor |
| aggregateType | Tipo do agregado |
| aggregateId | Identificador do agregado |
| aggregateVersion | Versão do agregado, quando aplicável |
| occurredAt | Momento da ocorrência |
| correlationId | Identificador de correlação |
| causationId | Identificador do evento causador, quando aplicável |
| payload | Dados específicos do evento |

Identificadores deverão utilizar UUID quando aplicável.

Datas e horários deverão utilizar UTC e representação compatível com ISO 8601.

### 6.2. Exemplo de evento de criação de colaborador

    {
      "eventId": "550e8400-e29b-41d4-a716-446655440000",
      "eventType": "EmployeeCreatedEvent",
      "eventVersion": 1,
      "source": "employee",
      "aggregateType": "Employee",
      "aggregateId": "550e8400-e29b-41d4-a716-446655440001",
      "aggregateVersion": 1,
      "occurredAt": "2026-12-09T15:00:00Z",
      "correlationId": "550e8400-e29b-41d4-a716-446655440002",
      "causationId": null,
      "payload": {
        "employeeId": "550e8400-e29b-41d4-a716-446655440001",
        "departmentId": "550e8400-e29b-41d4-a716-446655440003",
        "positionId": "550e8400-e29b-41d4-a716-446655440004",
        "status": "ACTIVE"
      }
    }

Os dados apresentados são exclusivamente ilustrativos.

Eventos de integração deverão conter apenas as informações necessárias aos consumidores.

## 7. Contratos dos eventos obrigatórios

### 7.1. EmployeeCreatedEvent

Publicado após a criação bem-sucedida de um colaborador.

Informações mínimas:

- employeeId
- departmentId
- positionId
- status

### 7.2. EmployeeStatusChangedEvent

Publicado após uma alteração efetiva do status de um colaborador.

Informações mínimas:

- employeeId
- previousStatus
- currentStatus

A inativação repetida de um colaborador já inativo não deverá produzir novos eventos.

### 7.3. RecordChangedEvent

Evento técnico destinado ao processamento de auditoria.

Informações mínimas:

- entityType
- entityId
- entityVersion
- operation
- snapshot

O atributo snapshot deverá conter uma cópia integral do estado persistido do registro auditado.

Os eventos de auditoria deverão utilizar tópicos e permissões compatíveis com a sensibilidade dos dados transportados.

## 8. Versionamento dos contratos

Os contratos deverão possuir versionamento explícito.

Alterações compatíveis poderão ser introduzidas dentro da mesma versão principal.

Alterações compatíveis incluem:

- Inclusão de campos opcionais.
- Inclusão de metadados não obrigatórios.

Alterações incompatíveis incluem:

- Remoção de campos obrigatórios.
- Alteração do tipo de um campo.
- Alteração da semântica de um campo.
- Inclusão de novos campos obrigatórios sem valores padrão.

Alterações incompatíveis deverão resultar em uma nova versão principal do contrato e, quando necessário, em um novo tópico.

A substituição de versões deverá considerar a compatibilidade com os consumidores existentes.

## 9. Particionamento e ordenação

A chave das mensagens de negócio deverá utilizar o identificador do agregado.

Eventos de auditoria deverão utilizar uma chave composta pelo tipo da entidade e seu identificador.

Exemplo:

    Employee:550e8400-e29b-41d4-a716-446655440001

Eventos com a mesma chave deverão ser direcionados para a mesma partição, considerando uma configuração estável de particionamento.

O publicador da Outbox deverá preservar a ordem de publicação dos eventos pertencentes ao mesmo agregado.

O Kafka garante ordenação dentro de uma partição, mas não entre diferentes partições ou tópicos.

Os consumidores deverão utilizar a versão do agregado ou do registro para identificar inconsistências de ordenação quando aplicável.

O histórico de auditoria deverá preservar todas as versões, inclusive quando uma versão anterior for processada posteriormente.

## 10. Garantias de entrega

Será adotado o modelo At-Least-Once Delivery, ou seja, entrega pelo menos uma vez.

A aplicação deverá considerar a possibilidade de:

- Publicação duplicada.
- Recebimento duplicado.
- Reprocessamento.
- Interrupção durante o processamento.
- Indisponibilidade temporária do Kafka.
- Indisponibilidade temporária do banco de dados.

Não será assumida uma garantia global de processamento exatamente uma vez.

## 11. Idempotência dos consumidores

Cada consumidor deverá utilizar eventId como identificador do evento processado.

A proteção contra duplicidade deverá ser garantida por restrições de unicidade ou registros de processamento persistidos no banco de dados.

Quando o consumidor possuir múltiplos efeitos persistentes, o registro de processamento e os respectivos efeitos deverão ocorrer na mesma transação.

A confirmação do processamento da mensagem no Kafka deverá ocorrer somente após a confirmação da transação correspondente.

## 12. Tratamento de falhas

### 12.1. Falhas temporárias

Exemplos:

- Banco de dados temporariamente indisponível.
- Falhas transitórias de comunicação.
- Recursos temporariamente indisponíveis.

Deverão ser realizadas novas tentativas utilizando intervalos progressivos entre as execuções.

### 12.2. Falhas permanentes

Exemplos:

- Contrato inválido.
- Versão de evento não suportada.
- Conteúdo incompatível com o processamento esperado.

Mensagens cuja execução não possa ser concluída deverão ser encaminhadas ao Dead Letter Topic correspondente.

### 12.3. Configuração inicial proposta

| Parâmetro | Valor inicial |
|---|---|
| Novas tentativas | 3 |
| Intervalo inicial | 1 segundo |
| Multiplicador do intervalo | 2 |
| Destino após esgotamento | Dead Letter Topic |

Esses parâmetros deverão ser configuráveis.

A política de tentativas dos consumidores será independente da política de publicação da Outbox.

## 13. Dead Letter Topic

O Dead Letter Topic (DLT) será utilizado para preservar mensagens cujo processamento não foi concluído.

As mensagens encaminhadas deverão manter informações suficientes para investigação e recuperação:

- Evento original.
- Tópico original.
- Partição original.
- Identificador do evento.
- Motivo da falha, sem exposição de informações sensíveis.
- Momento da falha.
- Quantidade de tentativas realizadas.

A confirmação da mensagem original deverá ocorrer somente após a confirmação de seu encaminhamento ao DLT.

Mensagens armazenadas no DLT deverão permanecer disponíveis para investigação e reprocessamento controlado.

O reprocessamento deverá preservar o identificador original do evento.

Nenhuma mensagem de auditoria deverá ser considerada definitivamente processada apenas por ter sido encaminhada ao DLT.

## 14. Grupos de consumidores

Cada responsabilidade de processamento deverá possuir seu próprio grupo de consumidores.

Grupos iniciais:

| Grupo | Responsabilidade |
|---|---|
| people-management-employee-history | Registro do histórico de eventos dos colaboradores |
| people-management-employee-logging | Geração de logs estruturados dos eventos |
| people-management-audit | Persistência do histórico de versões dos registros |

A independência entre grupos permitirá que novos consumidores sejam adicionados sem interferir no processamento dos consumidores existentes.

Os logs operacionais poderão apresentar duplicidade durante reprocessamentos e deverão incluir eventId para correlação.

## 15. Segurança e privacidade

A comunicação assíncrona deverá respeitar o princípio do menor privilégio.

Em ambientes produtivos, produtores e consumidores deverão possuir acesso apenas aos tópicos necessários às suas responsabilidades.

Eventos de negócio deverão transportar apenas os dados necessários aos respectivos consumidores.

Eventos de auditoria, por conterem cópias integrais dos registros, deverão possuir controles de acesso mais restritivos.

Os mesmos controles deverão ser aplicados aos respectivos Dead Letter Topics.

Não deverão ser registrados em logs operacionais:

- Conteúdo integral dos eventos de auditoria.
- Dados pessoais desnecessários.
- Credenciais.
- Tokens de acesso.
- Informações bancárias sensíveis.

Os ambientes locais e de testes deverão utilizar exclusivamente dados sintéticos.

As configurações definitivas de autenticação, criptografia e retenção deverão ser estabelecidas antes de uma implantação em produção.

## 16. Observabilidade

Deverão ser disponibilizadas métricas e informações operacionais relacionadas a:

- Eventos pendentes na Outbox.
- Eventos publicados.
- Falhas de publicação.
- Tentativas de reprocessamento.
- Tempo entre ocorrência e publicação.
- Atraso dos consumidores.
- Mensagens encaminhadas ao DLT.
- Eventos duplicados identificados.
- Tempo entre a alteração original e a persistência da auditoria.

Os logs estruturados deverão utilizar identificadores de eventos e correlação para permitir o acompanhamento das operações.

## 17. Verificação automatizada

Deverão ser implementados testes para verificar:

- Serialização e desserialização dos contratos.
- Publicação dos eventos obrigatórios.
- Consumo dos eventos obrigatórios.
- Compatibilidade dos contratos.
- Preservação da chave de particionamento.
- Ordenação dos eventos de um mesmo agregado.
- Identificação de mensagens duplicadas.
- Reprocessamento idempotente.
- Recuperação após indisponibilidade do Kafka.
- Recuperação após falhas dos consumidores.
- Encaminhamento de mensagens ao DLT.
- Preservação das versões históricas.
- Ausência de dados sensíveis nos logs operacionais.

Os testes de integração deverão utilizar Apache Kafka e PostgreSQL por meio do Testcontainers.

## 18. Engenharia com agentes de IA

As skills responsáveis por mensageria deverão incorporar as convenções estabelecidas neste documento.

Os agentes deverão:

- Reutilizar os contratos de eventos existentes.
- Respeitar as convenções de nomenclatura dos tópicos.
- Preservar a compatibilidade dos contratos.
- Implementar consumidores idempotentes.
- Respeitar os limites transacionais.
- Implementar testes de publicação e consumo.
- Evitar exposição de dados pessoais.
- Documentar alterações incompatíveis.

Os agentes não deverão introduzir novos contratos ou tópicos sem justificar sua necessidade e verificar possíveis impactos sobre os consumidores existentes.

## 19. Consequências

A aplicação possuirá comunicação assíncrona desacoplada das regras de negócio.

Novos consumidores poderão ser adicionados sem modificar os produtores existentes, desde que utilizem contratos compatíveis.

A adoção do Kafka exigirá mecanismos de monitoramento, recuperação de falhas, gerenciamento de contratos e controle de acesso.

A consistência eventual deverá ser considerada no comportamento dos consumidores e das funcionalidades dependentes de eventos.

## 20. Participação da inteligência artificial

A inteligência artificial auxiliou na avaliação das alternativas, na organização dos tópicos, na definição dos contratos de eventos e nas estratégias de idempotência, ordenação e recuperação de falhas.

As decisões propostas deverão ser revisadas pelo responsável pelo projeto.

## 21. Referências

- docs/prd.md
- docs/adr/0001-modular-monolith.md
- docs/adr/0002-hexagonal-architecture.md
- docs/adr/0003-persistence-and-audit.md
- Especificação original do desafio técnico.