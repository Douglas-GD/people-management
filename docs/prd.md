# People Management — Product Requirements Document

**Versão:** 1.0.0
**Status:** Aprovado
**Data:** 09/12/2026

## 1. Contexto

O departamento de Gente & Gestão necessita de um sistema centralizado para gerenciamento de colaboradores e da estrutura organizacional, permitindo futuras integrações com outros sistemas do banco e garantindo a rastreabilidade das alterações realizadas nos dados.

## 2. Objetivos

- Gerenciar colaboradores.
- Gerenciar departamentos e cargos.
- Registrar o histórico de mudanças dos colaboradores.
- Disponibilizar eventos assíncronos para integração com outros sistemas.
- Garantir a rastreabilidade e o histórico de versões dos registros.
- Permitir a evolução do sistema com baixo acoplamento.

## 3. Entidades de negócio

### 3.1. Employee — Colaborador

| Atributo | Descrição |
|---|---|
| id | Identificador do colaborador |
| name | Nome |
| email | Endereço de e-mail |
| departmentId | Departamento associado |
| positionId | Cargo associado |
| status | Situação do colaborador |
| createdAt | Data e hora de criação |
| updatedAt | Data e hora da última alteração |

### 3.2. Department — Departamento

| Atributo | Descrição |
|---|---|
| id | Identificador do departamento |
| name | Nome do departamento |
| costCenterCode | Código do centro de custo |
| createdAt | Data e hora de criação |
| updatedAt | Data e hora da última alteração |

### 3.3. Position — Cargo

| Atributo | Descrição |
|---|---|
| id | Identificador do cargo |
| title | Título do cargo |
| level | Nível de senioridade |
| createdAt | Data e hora de criação |
| updatedAt | Data e hora da última alteração |

## 4. Requisitos funcionais

| ID | Requisito | Endpoint |
|---|---|---|
| RF-001 | Listar colaboradores | GET /employees |
| RF-002 | Cadastrar colaborador | POST /employees |
| RF-003 | Inativar colaborador | DELETE /employees/{id} |
| RF-004 | Buscar colaboradores por departamento | GET /employees/search?department=RH |
| RF-005 | Cadastrar departamento | POST /departments |
| RF-006 | Cadastrar cargo | POST /positions |
| RF-007 | Publicar evento de criação de colaborador | — |
| RF-008 | Publicar evento de alteração de status | — |
| RF-009 | Registrar histórico de eventos dos colaboradores | — |
| RF-010 | Gerar logs personalizados dos eventos consumidos | — |
| RF-011 | Registrar o histórico de versões dos registros | — |
| RF-012 | Processar registros de auditoria de forma assíncrona | — |

## 5. Eventos de negócio

| Evento | Condição de publicação |
|---|---|
| EmployeeCreatedEvent | Cadastro de um colaborador |
| EmployeeStatusChangedEvent | Alteração do status de um colaborador |

## 6. Regras de negócio

| ID | Regra |
|---|---|
| RN-001 | Todo colaborador deve estar associado a um departamento existente. |
| RN-002 | Todo colaborador deve estar associado a um cargo existente. |
| RN-003 | O e-mail do colaborador deve ser válido, normalizado para letras minúsculas, sem espaços nas extremidades e único, independentemente de maiúsculas e minúsculas, inclusive entre colaboradores inativos. |
| RN-004 | Um colaborador deve ser cadastrado inicialmente como ativo. |
| RN-005 | A exclusão de um colaborador deve ocorrer por inativação lógica. |
| RN-006 | A inativação repetida de um colaborador não deve gerar novos eventos de alteração de status. |
| RN-007 | Os status permitidos são ACTIVE e INACTIVE. |
| RN-008 | A listagem de colaboradores deve retornar registros ativos e inativos. |
| RN-009 | O nome do departamento deve ser único, independentemente de maiúsculas e minúsculas. |
| RN-010 | O código do centro de custo deve ser único entre departamentos. |
| RN-011 | Cargos podem possuir o mesmo título, desde que tenham níveis de senioridade diferentes. |
| RN-012 | Os níveis de senioridade permitidos são JUNIOR, MID_LEVEL e SENIOR. |
| RN-013 | O histórico de eventos não poderá ser alterado ou excluído pela API. |

## 7. Auditoria e histórico de dados

### 7.1. Controle temporal

| ID | Regra |
|---|---|
| RA-001 | Todas as tabelas da aplicação devem possuir os campos createdAt e updatedAt. |
| RA-002 | O campo createdAt deve ser preenchido automaticamente na criação do registro e permanecer imutável. |
| RA-003 | O campo updatedAt deve ser preenchido na criação e atualizado sempre que houver alteração efetiva no registro. |
| RA-004 | Todas as datas e horários devem utilizar UTC como referência. |

### 7.2. Histórico de versões

| ID | Regra |
|---|---|
| RA-005 | Cada tabela de dados de negócio deve possuir uma tabela correspondente de auditoria, identificada pelo sufixo _log. |
| RA-006 | Toda inclusão ou alteração de um registro deve gerar uma cópia integral do seu estado na tabela de auditoria correspondente. |
| RA-007 | A auditoria deve ser processada de forma assíncrona, após a confirmação da transação original. |
| RA-008 | O estado do registro deve ser capturado no momento da operação, preservando todas as versões intermediárias. |
| RA-009 | Os registros de auditoria devem ser imutáveis. |
| RA-010 | Cada registro de auditoria deve identificar o registro original, o tipo de operação e o momento em que ocorreu. |
| RA-011 | Falhas temporárias no processamento da auditoria não devem resultar na perda do histórico. |
| RA-012 | O reprocessamento de uma operação de auditoria não deve gerar registros duplicados. |
| RA-013 | Operações que não alterem efetivamente o estado do registro não devem gerar novas versões de auditoria. |
| RA-014 | As tabelas de auditoria não devem gerar novas operações de auditoria sobre si mesmas. |
| RA-015 | Tabelas estritamente internas de infraestrutura ficam fora do mecanismo de auditoria de negócio. |

### 7.3. Tabelas previstas

| Tabela principal | Tabela de auditoria |
|---|---|
| employees | employees_log |
| departments | departments_log |
| positions | positions_log |
| employee_events | employee_events_log |

Novas tabelas de dados de negócio deverão seguir o mesmo padrão.

As tabelas de auditoria deverão preservar os valores originais de createdAt e updatedAt dos registros auditados, além de possuir seus próprios identificadores e informações temporais.

### 7.4. Segurança e privacidade

Os dados de auditoria devem receber o mesmo nível de proteção dos dados originais.

Informações pessoais e dados sensíveis não devem ser expostos em logs de aplicação, sessões de agentes de inteligência artificial ou evidências públicas do desenvolvimento.

## 8. Requisitos não funcionais

| ID | Requisito |
|---|---|
| RNF-001 | Manutenibilidade |
| RNF-002 | Extensibilidade |
| RNF-003 | Baixo acoplamento |
| RNF-004 | Testabilidade |
| RNF-005 | Rastreabilidade das alterações |
| RNF-006 | Consistência dos dados |
| RNF-007 | Comunicação assíncrona |
| RNF-008 | Integridade do histórico de auditoria |
| RNF-009 | Idempotência no processamento de eventos |
| RNF-010 | Resiliência a falhas temporárias |
| RNF-011 | Proteção de dados pessoais |
| RNF-012 | Preservação das versões históricas |

## 9. Fora do escopo inicial

- Interface gráfica.
- Folha de pagamento.
- Controle de jornada.
- Gestão de benefícios.
- Avaliação de desempenho.

## 10. Origem dos requisitos

Os requisitos originais são provenientes do desafio técnico. As regras complementares de negócio, controle temporal e auditoria representam decisões adicionais adotadas durante o planejamento do projeto.

## 11. Referência

Desafio Técnico para Engenheiro(a) de Software Sênior — Banco, publicado em 04/12/2026.

https://gist.github.com/soamazyng/077201ba7c10a549f37419d308dbb0a2