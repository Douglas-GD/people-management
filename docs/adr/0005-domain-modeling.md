# ADR-0005 — Modelagem do domínio com Domain-Driven Design

- **Status:** Aceito
- **Data:** 2026-12-09
- **Responsável:** Douglas Deschamps

## 1. Contexto

O People Management deverá representar explicitamente as regras de negócio relacionadas aos colaboradores, departamentos e cargos.

A especificação original exige a aplicação de Domain-Driven Design (DDD), utilizando entidades ricas, agregados, objetos de valor e serviços de domínio.

A modelagem deverá respeitar os limites arquiteturais estabelecidos nos ADRs anteriores, mantendo o domínio independente de frameworks e mecanismos de persistência.

## 2. Alternativas consideradas

### 2.1. Modelo de domínio anêmico

Entidades utilizadas principalmente como estruturas de dados, com regras de negócio concentradas em serviços externos.

**Vantagens:**

- Implementação inicial simplificada.
- Menor quantidade de comportamentos nas entidades.
- Facilidade de implementação de operações básicas de cadastro.

**Desvantagens:**

- Dispersão das regras de negócio.
- Maior risco de inconsistência dos estados.
- Dependência dos serviços para garantir invariantes.
- Dificuldade de evolução de regras complexas.
- Não atende adequadamente à proposta de DDD do desafio.

### 2.2. Modelo de domínio rico

Entidades responsáveis por seus próprios comportamentos, estados e invariantes, utilizando objetos de valor e serviços de domínio quando necessário.

**Vantagens:**

- Encapsulamento das regras de negócio.
- Maior expressividade do código.
- Proteção contra estados inválidos.
- Facilidade de testes unitários.
- Independência tecnológica.
- Clareza das responsabilidades para desenvolvedores e agentes.

**Desvantagens:**

- Maior esforço inicial de modelagem.
- Necessidade de conversão entre modelos de domínio e persistência.
- Necessidade de disciplina para evitar abstrações desnecessárias.

## 3. Decisão

Adotar um modelo de domínio rico, utilizando Domain-Driven Design.

As regras de negócio deverão ser representadas por comportamentos explícitos das entidades, objetos de valor e serviços de domínio.

A implementação deverá evitar tanto modelos anêmicos quanto complexidade desproporcional aos requisitos existentes.

## 4. Linguagem ubíqua

Os conceitos de negócio deverão possuir nomenclaturas consistentes na documentação, no código, nos testes e nos contratos de comunicação.

| Termo em português | Termo no código | Significado |
|---|---|---|
| Colaborador | Employee | Pessoa vinculada à organização |
| Departamento | Department | Unidade da estrutura organizacional |
| Cargo | Position | Função profissional |
| Senioridade | PositionLevel | Nível profissional associado ao cargo |
| Situação do colaborador | EmployeeStatus | Estado atual do colaborador |
| Inativação | Deactivation | Alteração do colaborador para o estado inativo |
| Centro de custo | CostCenterCode | Identificador do centro de custo |
| Evento de domínio | DomainEvent | Acontecimento relevante para o negócio |
| Histórico de auditoria | AuditHistory | Registro das versões anteriores dos dados |

O código-fonte deverá utilizar nomenclaturas em inglês.

A documentação destinada à equipe avaliadora será mantida em português.

## 5. Agregados

Os agregados deverão estabelecer limites de consistência e responsabilidade sobre as alterações dos dados.

Inicialmente, serão utilizados três agregados independentes:

| Agregado | Raiz do agregado |
|---|---|
| Employee | Employee |
| Department | Department |
| Position | Position |

Cada agregado será responsável por preservar suas próprias invariantes.

Os agregados deverão possuir identidade própria e não depender diretamente das implementações internas de outros agregados.

## 6. Agregado Employee

### 6.1. Atributos

| Atributo | Tipo conceitual |
|---|---|
| id | EmployeeId |
| name | EmployeeName |
| email | EmailAddress |
| departmentId | DepartmentId |
| positionId | PositionId |
| status | EmployeeStatus |
| createdAt | Instant |
| updatedAt | Instant |

### 6.2. Comportamentos iniciais

| Comportamento | Responsabilidade |
|---|---|
| create | Criar um colaborador em estado válido |
| deactivate | Inativar um colaborador ativo |
| isActive | Consultar se o colaborador está ativo |

Outros comportamentos deverão ser adicionados somente quando necessários aos requisitos de negócio.

### 6.3. Invariantes

- O colaborador deverá possuir uma identidade válida.
- O nome não poderá ser vazio.
- O endereço de e-mail deverá possuir formato válido.
- O departamento e o cargo deverão ser identificados.
- O status inicial deverá ser ACTIVE.
- A data de criação deverá permanecer imutável.
- A data de atualização deverá ser igual ou posterior à data de criação.
- A inativação deverá representar uma alteração efetiva de estado.
- Um colaborador inativo não deverá produzir novos eventos de inativação quando submetido novamente à mesma operação.

### 6.4. Eventos de domínio

| Operação | Evento |
|---|---|
| Criação | EmployeeCreatedEvent |
| Inativação efetiva | EmployeeStatusChangedEvent |

Eventos deverão ser produzidos somente quando houver uma operação de negócio válida.

A entidade não deverá publicar mensagens diretamente em mecanismos externos.

## 7. Agregado Department

### 7.1. Atributos

| Atributo | Tipo conceitual |
|---|---|
| id | DepartmentId |
| name | DepartmentName |
| costCenterCode | CostCenterCode |
| createdAt | Instant |
| updatedAt | Instant |

### 7.2. Comportamentos iniciais

| Comportamento | Responsabilidade |
|---|---|
| create | Criar um departamento em estado válido |

### 7.3. Invariantes

- O departamento deverá possuir uma identidade válida.
- O nome não poderá ser vazio.
- O código do centro de custo não poderá ser vazio.
- A data de criação deverá permanecer imutável.
- A data de atualização deverá ser igual ou posterior à data de criação.

A unicidade do nome e do código do centro de custo deverá ser garantida por políticas de domínio e restrições de persistência.

## 8. Agregado Position

### 8.1. Atributos

| Atributo | Tipo conceitual |
|---|---|
| id | PositionId |
| title | PositionTitle |
| level | PositionLevel |
| createdAt | Instant |
| updatedAt | Instant |

### 8.2. Comportamentos iniciais

| Comportamento | Responsabilidade |
|---|---|
| create | Criar um cargo em estado válido |

### 8.3. Invariantes

- O cargo deverá possuir uma identidade válida.
- O título não poderá ser vazio.
- O nível de senioridade deverá pertencer ao conjunto de valores permitidos.
- A combinação entre título e senioridade deverá ser única.
- A data de criação deverá permanecer imutável.
- A data de atualização deverá ser igual ou posterior à data de criação.

## 9. Objetos de valor — Value Objects

Objetos de valor deverão representar conceitos de negócio que não possuem identidade independente.

Deverão ser imutáveis e garantir a validade dos valores que representam.

### 9.1. Objetos de valor iniciais

| Objeto | Responsabilidade |
|---|---|
| EmployeeId | Representar a identidade de um colaborador |
| DepartmentId | Representar a identidade de um departamento |
| PositionId | Representar a identidade de um cargo |
| EmployeeName | Representar um nome válido de colaborador |
| EmailAddress | Representar um endereço de e-mail válido |
| DepartmentName | Representar um nome válido de departamento |
| CostCenterCode | Representar um código válido de centro de custo |
| PositionTitle | Representar um título válido de cargo |

Sempre que apropriado, objetos de valor poderão ser implementados utilizando Java Records.

Novos objetos de valor deverão ser introduzidos quando representarem um conceito relevante, protegerem invariantes ou evitarem ambiguidades entre tipos.

Não deverão ser criados exclusivamente para aumentar a quantidade de abstrações.

### 9.2. Normalização de endereços de e-mail

O objeto de valor EmailAddress deverá garantir:

- Remoção de espaços em branco nas extremidades.
- Conversão para letras minúsculas utilizando Locale.ROOT.
- Validação do formato após a normalização.
- Comparação baseada no valor normalizado.
- Imutabilidade do valor normalizado.

Endereços equivalentes, independentemente de maiúsculas
e minúsculas, deverão representar o mesmo valor de domínio.

A normalização deverá ser uma responsabilidade do domínio,
independentemente do mecanismo de entrada ou persistência.

## 10. Enumerações de domínio

### 10.1. EmployeeStatus

Valores permitidos:

    ACTIVE
    INACTIVE

Transição inicialmente permitida:

    ACTIVE -> INACTIVE

A reativação de colaboradores não faz parte do escopo funcional inicial.

### 10.2. PositionLevel

Valores permitidos:

    JUNIOR
    MID_LEVEL
    SENIOR

Novos níveis deverão ser introduzidos mediante evolução dos requisitos de negócio.

## 11. Relacionamentos entre agregados

O agregado Employee deverá referenciar Department e Position exclusivamente por seus respectivos identificadores.

Representação conceitual:

    Department 1 -------- N Employee
    Position   1 -------- N Employee

O agregado Employee não deverá incorporar diretamente objetos Department ou Position.

A existência dos departamentos e cargos deverá ser verificada durante o processo de criação do colaborador.

Os relacionamentos deverão ser protegidos adicionalmente por chaves estrangeiras no banco de dados.

Essa abordagem evita o carregamento desnecessário de agregados e reduz o acoplamento entre módulos.

## 12. Serviços de domínio

Serviços de domínio deverão representar regras de negócio que não pertencem naturalmente a uma única entidade ou objeto de valor.

Exemplos iniciais:

| Serviço | Responsabilidade |
|---|---|
| EmployeeRegistrationPolicy | Validar as condições de negócio necessárias ao cadastro de colaboradores |
| DepartmentUniquenessPolicy | Validar a unicidade do departamento |
| PositionUniquenessPolicy | Validar a unicidade da combinação entre título e senioridade |

A EmployeeRegistrationPolicy deverá avaliar:

- Disponibilidade do endereço de e-mail.
- Existência do departamento.
- Existência do cargo.

As políticas poderão receber informações previamente consultadas pela camada de aplicação ou utilizar abstrações de domínio quando justificável.

Não deverão depender de Spring Boot, JPA, Kafka ou implementações concretas de infraestrutura.

Os serviços de domínio não deverão substituir comportamentos que pertencem naturalmente às entidades.

## 13. Invariantes e concorrência

Validações de domínio não deverão ser consideradas suficientes para garantir unicidade em operações concorrentes.

Regras relacionadas à unicidade e integridade referencial deverão possuir garantias adicionais na persistência.

| Regra | Garantia adicional |
|---|---|
| E-mail único | Restrição de unicidade case-insensitive e restrição de armazenamento em lowercase no banco de dados |
| Nome de departamento único | Restrição de unicidade case-insensitive |
| Centro de custo único | Restrição de unicidade no banco |
| Título e senioridade únicos | Restrição de unicidade composta |
| Departamento existente | Chave estrangeira |
| Cargo existente | Chave estrangeira |
| Alterações concorrentes | Versionamento otimista quando aplicável |

Falhas de integridade deverão ser convertidas em erros de aplicação apropriados, sem exposição de detalhes internos do banco de dados.

## 14. Encapsulamento

As entidades deverão proteger seus próprios estados.

Não deverão disponibilizar setters públicos genéricos para alteração de atributos de negócio.

Alterações deverão ocorrer por métodos que expressem a intenção da operação.

Exemplo conceitual:

    employee.deactivate(...)

Em substituição a:

    employee.setStatus(INACTIVE)

Os construtores e métodos de criação deverão impedir a formação de entidades em estados inválidos.

Deverá existir uma estratégia explícita de reconstituição das entidades a partir da persistência, sem gerar indevidamente novos eventos de domínio.

## 15. Controle temporal

As entidades deverão utilizar Instant para representação de datas e horários.

O instante atual deverá ser fornecido por uma fonte de tempo controlável, permitindo testes determinísticos.

Deverá ser evitada a dependência direta de chamadas ao relógio do sistema dentro das regras de negócio.

O createdAt deverá permanecer imutável.

O updatedAt deverá ser atualizado exclusivamente quando houver uma alteração efetiva do estado.

## 16. Eventos de domínio

Eventos de domínio deverão representar fatos ocorridos, utilizando nomenclaturas que expressem acontecimentos concluídos.

Deverão ser imutáveis e possuir as informações necessárias à representação do acontecimento.

O domínio poderá registrar internamente os eventos produzidos durante uma operação.

A camada de aplicação deverá recuperar esses eventos e coordenar sua persistência transacional na Outbox.

O domínio não deverá conhecer:

- Apache Kafka.
- Tópicos de mensageria.
- Serialização JSON.
- Contratos de integração.
- Tabelas de auditoria.
- Implementações da Outbox.

A conversão entre eventos de domínio e eventos de integração deverá ocorrer fora do domínio.

## 17. Auditoria

O mecanismo de auditoria deverá permanecer separado das regras de negócio.

As entidades de domínio não deverão possuir responsabilidades relacionadas à geração de registros nas tabelas de auditoria.

O mecanismo de persistência e a coordenação da aplicação deverão assegurar que toda alteração efetiva produza o evento de auditoria correspondente, conforme estabelecido no ADR-0003.

A auditoria deverá preservar o estado integral do registro persistido, sem exigir que as entidades conheçam detalhes do banco de dados.

## 18. Estrutura de referência

    employee/
    └── domain/
        ├── model/
        ├── valueobject/
        ├── event/
        ├── service/
        └── exception/

    department/
    └── domain/
        ├── model/
        ├── valueobject/
        ├── service/
        └── exception/

    position/
    └── domain/
        ├── model/
        ├── valueobject/
        ├── service/
        └── exception/

Os diretórios deverão ser criados conforme a necessidade de implementação.

Não deverão ser introduzidos pacotes ou classes vazias exclusivamente para reproduzir uma estrutura arquitetural.

## 19. Testes de domínio

Os testes unitários deverão executar independentemente do Spring Boot, do PostgreSQL e do Kafka.

Deverão verificar:

- Criação válida dos agregados.
- Rejeição de valores inválidos.
- Proteção das invariantes.
- Transições permitidas de status.
- Idempotência da inativação.
- Produção dos eventos de domínio.
- Imutabilidade dos objetos de valor.
- Consistência dos atributos temporais.
- Reconstituição sem produção indevida de eventos.
- Comportamento das políticas de domínio.

Os testes deverão priorizar comportamentos observáveis e regras de negócio, evitando dependência excessiva de detalhes internos de implementação.

## 20. Engenharia com agentes de IA

As skills responsáveis pela implementação do domínio deverão incorporar as regras estabelecidas neste documento.

Os agentes deverão:

- Identificar o agregado responsável por cada regra.
- Preservar as invariantes existentes.
- Utilizar objetos de valor quando apropriado.
- Implementar comportamentos explícitos.
- Manter o domínio independente de frameworks.
- Criar testes unitários para regras novas ou alteradas.
- Evitar introduzir abstrações sem justificativa.
- Consultar o PRD antes de introduzir novas regras de negócio.

Os agentes não deverão decidir autonomamente sobre mudanças nas regras de negócio.

Alterações relevantes deverão ser propostas ao responsável pelo projeto e registradas na documentação correspondente.

## 21. Consequências

As regras de negócio estarão explicitamente representadas no núcleo da aplicação.

O domínio poderá ser testado independentemente das tecnologias externas.

A evolução das regras deverá ocorrer por meio de comportamentos, invariantes e serviços claramente identificados.

A separação entre agregados facilitará a evolução independente dos módulos, preservando seus limites de responsabilidade.

A implementação exigirá conversões entre modelos de domínio, aplicação, persistência e comunicação externa.

## 22. Participação da inteligência artificial

A inteligência artificial auxiliou na definição dos agregados, objetos de valor, serviços de domínio, invariantes e estratégias de encapsulamento.

As regras de negócio foram fundamentadas no PRD anteriormente aprovado.

As decisões complementares de modelagem deverão ser revisadas pelo responsável pelo projeto.

## 23. Referências

- docs/prd.md
- docs/adr/0001-modular-monolith.md
- docs/adr/0002-hexagonal-architecture.md
- docs/adr/0003-persistence-and-audit.md
- docs/adr/0004-messaging-and-event-contracts.md
- Especificação original do desafio técnico.