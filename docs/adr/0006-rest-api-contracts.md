# ADR-0006 — Contratos da API REST

- **Status:** Aceito
- **Data:** 2026-12-09
- **Responsável:** Douglas Deschamps

## 1. Contexto

O People Management deverá disponibilizar uma API REST para gerenciamento de colaboradores, departamentos e cargos.

Os contratos deverão ser consistentes, documentados, previsíveis e independentes dos modelos internos de domínio e persistência.

A API deverá atender aos requisitos estabelecidos no PRD e permitir a evolução de suas funcionalidades sem introduzir incompatibilidades desnecessárias.

## 2. Tecnologias adotadas

| Componente | Tecnologia |
|---|---|
| Framework HTTP | Spring MVC |
| Formato de comunicação | JSON |
| Serialização | Jackson |
| Validação de entrada | Jakarta Bean Validation |
| Documentação | OpenAPI |
| Interface de documentação | Swagger UI |
| Padronização de erros | RFC 9457 — Problem Details for HTTP APIs |

## 3. Convenções gerais

- Os recursos deverão utilizar substantivos em inglês, no plural.
- Os atributos JSON deverão utilizar camelCase.
- Os identificadores deverão utilizar UUID.
- Datas e horários deverão utilizar ISO 8601, com referência UTC.
- Os contratos não deverão expor entidades de domínio ou persistência diretamente.
- Os métodos HTTP deverão respeitar suas respectivas semânticas.
- Os códigos de resposta HTTP deverão representar corretamente o resultado das operações.

## 4. Versionamento da API

A API deverá utilizar versionamento por URI.

Prefixo inicial:

    /api/v1

Os endpoints originais exigidos pelo desafio também deverão permanecer acessíveis sem o prefixo, funcionando como aliases da versão inicial.

As duas formas de acesso deverão utilizar os mesmos casos de uso, sem duplicação de regras de negócio.

Exemplo:

    GET /employees
    GET /api/v1/employees

Alterações incompatíveis nos contratos deverão resultar em uma nova versão principal da API.

## 5. Endpoints iniciais

| Método | Endpoint | Finalidade | Sucesso |
|---|---|---|---|
| GET | /api/v1/employees | Listar colaboradores | 200 |
| POST | /api/v1/employees | Cadastrar colaborador | 201 |
| DELETE | /api/v1/employees/{id} | Inativar colaborador | 204 |
| GET | /api/v1/employees/search | Buscar colaboradores | 200 |
| POST | /api/v1/departments | Cadastrar departamento | 201 |
| POST | /api/v1/positions | Cadastrar cargo | 201 |

Novos endpoints deverão ser introduzidos mediante necessidade funcional documentada.

## 6. Cadastro de colaboradores

### 6.1. Requisição

    POST /api/v1/employees
    Content-Type: application/json

    {
      "name": "Example Employee",
      "email": "Employee@Example.com",
      "departmentId": "550e8400-e29b-41d4-a716-446655440001",
      "positionId": "550e8400-e29b-41d4-a716-446655440002"
    }

### 6.2. Resposta

    HTTP/1.1 201 Created
    Content-Type: application/json

    {
      "id": "550e8400-e29b-41d4-a716-446655440003",
      "name": "Example Employee",
      "email": "employee@example.com",
      "departmentId": "550e8400-e29b-41d4-a716-446655440001",
      "positionId": "550e8400-e29b-41d4-a716-446655440002",
      "status": "ACTIVE",
      "createdAt": "2026-12-09T15:00:00Z",
      "updatedAt": "2026-12-09T15:00:00Z"
    }

### 6.3. Regras

- O identificador será gerado pela aplicação.
- O status inicial será ACTIVE.
- O endereço de e-mail será normalizado pelo domínio.
- A unicidade do endereço de e-mail será case-insensitive.
- O departamento e o cargo deverão existir.
- Os atributos temporais serão definidos pela aplicação.
- A criação deverá produzir o EmployeeCreatedEvent.
- A criação deverá produzir o evento de auditoria correspondente.
- A resposta de sucesso dependerá da confirmação da transação principal, não da conclusão do processamento assíncrono.

## 7. Cadastro de departamentos

### 7.1. Requisição

    POST /api/v1/departments

    {
      "name": "RH",
      "costCenterCode": "CC-001"
    }

### 7.2. Resposta

    HTTP/1.1 201 Created

    {
      "id": "550e8400-e29b-41d4-a716-446655440001",
      "name": "RH",
      "costCenterCode": "CC-001",
      "createdAt": "2026-12-09T15:00:00Z",
      "updatedAt": "2026-12-09T15:00:00Z"
    }

### 7.3. Regras

- O nome deverá ser único, independentemente de maiúsculas e minúsculas.
- O código do centro de custo deverá ser único.
- Os campos obrigatórios não poderão ser vazios.
- A criação deverá produzir o evento de auditoria correspondente.

## 8. Cadastro de cargos

### 8.1. Requisição

    POST /api/v1/positions

    {
      "title": "Software Engineer",
      "level": "SENIOR"
    }

### 8.2. Resposta

    HTTP/1.1 201 Created

    {
      "id": "550e8400-e29b-41d4-a716-446655440002",
      "title": "Software Engineer",
      "level": "SENIOR",
      "createdAt": "2026-12-09T15:00:00Z",
      "updatedAt": "2026-12-09T15:00:00Z"
    }

### 8.3. Regras

- O título deverá ser informado.
- O nível deverá pertencer aos valores definidos no domínio.
- A combinação entre título e nível deverá ser única.
- A criação deverá produzir o evento de auditoria correspondente.

## 9. Inativação de colaboradores

### 9.1. Requisição

    DELETE /api/v1/employees/{id}

### 9.2. Resposta

    HTTP/1.1 204 No Content

### 9.3. Comportamentos

| Situação | Código HTTP | Resultado |
|---|---|---|
| Colaborador ativo | 204 | Colaborador inativado |
| Colaborador já inativo | 204 | Nenhuma alteração |
| Colaborador inexistente | 404 | Recurso não encontrado |
| Identificador inválido | 400 | Requisição inválida |

A operação deverá ser idempotente.

A repetição da solicitação para um colaborador já inativo não deverá:

- Alterar updatedAt.
- Produzir novos eventos de domínio.
- Produzir novos registros de auditoria.

Não deverá ocorrer exclusão física do colaborador.

## 10. Listagem de colaboradores

    GET /api/v1/employees

A listagem deverá retornar colaboradores ativos e inativos por padrão.

### 10.1. Paginação e ordenação

| Parâmetro | Tipo | Valor padrão |
|---|---|---|
| page | Inteiro | 0 |
| size | Inteiro | 20 |
| sort | String | createdAt,desc |

O tamanho máximo da página será inicialmente limitado a 100 registros.

A ordenação deverá aceitar somente atributos previamente autorizados.

Campos inicialmente permitidos:

- id
- name
- email
- status
- createdAt
- updatedAt

A ordenação deverá possuir um critério secundário determinístico baseado no identificador, evitando ambiguidades quando registros possuírem valores iguais.

### 10.2. Exemplo de resposta

    {
      "content": [
        {
          "id": "550e8400-e29b-41d4-a716-446655440003",
          "name": "Example Employee",
          "email": "employee@example.com",
          "departmentId": "550e8400-e29b-41d4-a716-446655440001",
          "positionId": "550e8400-e29b-41d4-a716-446655440002",
          "status": "ACTIVE",
          "createdAt": "2026-12-09T15:00:00Z",
          "updatedAt": "2026-12-09T15:00:00Z"
        }
      ],
      "pagination": {
        "page": 0,
        "size": 20,
        "totalElements": 1,
        "totalPages": 1
      }
    }

A estrutura de paginação será um contrato próprio da aplicação, independente das classes internas de paginação do Spring Data.

Uma consulta sem resultados deverá retornar HTTP 200 com content vazio.

## 11. Busca de colaboradores

    GET /api/v1/employees/search?department=RH

### 11.1. Filtros inicialmente disponíveis

| Parâmetro | Comportamento |
|---|---|
| department | Nome do departamento, com comparação exata case-insensitive |
| departmentId | Identificador do departamento |
| positionId | Identificador do cargo |
| status | Situação do colaborador |
| email | Endereço de e-mail, com comparação exata case-insensitive |
| name | Busca parcial pelo nome, case-insensitive |

Os filtros informados simultaneamente deverão ser combinados utilizando o operador lógico AND.

A busca deverá utilizar as mesmas convenções de paginação, ordenação e resposta da listagem.

A ausência de resultados deverá retornar HTTP 200 com content vazio.

Parâmetros inválidos deverão retornar HTTP 400.

## 12. Validação de entrada

A validação deverá ocorrer em diferentes níveis.

### 12.1. Interfaces

Responsável pela validação estrutural da requisição:

- Formato JSON.
- Tipos de dados.
- Campos obrigatórios.
- Limites de tamanho.
- Formatos de identificadores.
- Valores permitidos nos parâmetros de consulta.

### 12.2. Domínio

Responsável pelas invariantes e normalizações de negócio:

- Validade dos objetos de valor.
- Normalização dos endereços de e-mail.
- Transições de estado.
- Consistência das entidades.

### 12.3. Aplicação

Responsável pela coordenação das verificações necessárias ao caso de uso:

- Existência dos recursos relacionados.
- Verificação de unicidade.
- Aplicação das políticas de domínio.

### 12.4. Persistência

Responsável pelas garantias definitivas de integridade dos dados:

- Restrições de unicidade.
- Chaves estrangeiras.
- Restrições de nulidade.
- Restrições de valores.
- Controle de concorrência.

As validações não deverão depender exclusivamente da camada HTTP.

## 13. Limites iniciais dos campos

| Campo | Limite máximo |
|---|---|
| Employee.name | 150 caracteres |
| Employee.email | 254 caracteres |
| Department.name | 100 caracteres |
| Department.costCenterCode | 50 caracteres |
| Position.title | 100 caracteres |

Os limites deverão permanecer consistentes entre os contratos da API, objetos de valor e estrutura do banco de dados.

Alterações nesses limites deverão ser documentadas.

## 14. Códigos HTTP

| Código | Significado | Aplicação |
|---|---|---|
| 200 | OK | Consultas executadas com sucesso |
| 201 | Created | Recursos criados com sucesso |
| 204 | No Content | Inativação concluída |
| 400 | Bad Request | Requisição estruturalmente inválida |
| 404 | Not Found | Recurso diretamente solicitado não encontrado |
| 409 | Conflict | Duplicidade ou conflito de concorrência |
| 415 | Unsupported Media Type | Formato de conteúdo não suportado |
| 422 | Unprocessable Content | Requisição válida que viola uma regra de negócio |
| 500 | Internal Server Error | Falha interna inesperada |
| 503 | Service Unavailable | Dependência indispensável temporariamente indisponível |

A indisponibilidade temporária do Kafka não deverá impedir operações cuja transação principal e Outbox possam ser persistidas corretamente.

## 15. Padronização das respostas de erro

As respostas de erro deverão utilizar o formato Problem Details, conforme RFC 9457.

Tipo de conteúdo:

    application/problem+json

### 15.1. Exemplo de conflito

    {
      "type": "urn:people-management:problem:employee-email-already-exists",
      "title": "Employee email already exists",
      "status": 409,
      "detail": "An employee with the informed email already exists.",
      "instance": "/api/v1/employees",
      "code": "EMPLOYEE_EMAIL_ALREADY_EXISTS",
      "correlationId": "550e8400-e29b-41d4-a716-446655440004"
    }

### 15.2. Exemplo de erro de validação

    {
      "type": "urn:people-management:problem:validation-error",
      "title": "Validation error",
      "status": 400,
      "detail": "One or more fields are invalid.",
      "instance": "/api/v1/employees",
      "code": "VALIDATION_ERROR",
      "correlationId": "550e8400-e29b-41d4-a716-446655440004",
      "errors": [
        {
          "field": "name",
          "code": "REQUIRED",
          "message": "Name is required."
        }
      ]
    }

Os atributos code, correlationId e errors serão extensões do contrato Problem Details.

O campo errors será utilizado quando aplicável.

## 16. Códigos de erro da aplicação

| Código | HTTP | Condição |
|---|---|---|
| VALIDATION_ERROR | 400 | Dados de entrada inválidos |
| EMPLOYEE_NOT_FOUND | 404 | Colaborador inexistente |
| EMPLOYEE_EMAIL_ALREADY_EXISTS | 409 | E-mail duplicado |
| DEPARTMENT_NAME_ALREADY_EXISTS | 409 | Nome de departamento duplicado |
| COST_CENTER_CODE_ALREADY_EXISTS | 409 | Centro de custo duplicado |
| POSITION_ALREADY_EXISTS | 409 | Combinação de título e senioridade duplicada |
| DEPARTMENT_NOT_FOUND | 422 | Departamento associado inexistente |
| POSITION_NOT_FOUND | 422 | Cargo associado inexistente |
| CONCURRENT_MODIFICATION | 409 | Conflito de concorrência |
| INTERNAL_ERROR | 500 | Falha inesperada |
| SERVICE_UNAVAILABLE | 503 | Indisponibilidade de recurso indispensável |

Os códigos deverão permanecer estáveis para permitir tratamento programático pelos consumidores da API.

## 17. Correlação de requisições

A aplicação deverá atribuir um identificador de correlação a cada requisição.

Cabeçalho utilizado:

    X-Correlation-ID

Quando fornecido pelo cliente, o identificador deverá ser validado.

Na ausência de um identificador válido, a aplicação deverá gerar um novo UUID.

O identificador deverá ser propagado para:

- Respostas HTTP.
- Logs estruturados.
- Eventos de integração.
- Eventos de auditoria.
- Registros de falhas.

O identificador de correlação não deverá conter informações pessoais.

## 18. Segurança e privacidade

Os contratos deverão disponibilizar apenas os dados necessários ao cumprimento dos requisitos funcionais.

Não deverão ser expostos nas respostas:

- Stack traces.
- Consultas SQL.
- Credenciais.
- Detalhes internos de infraestrutura.
- Identificadores técnicos desnecessários.
- Conteúdo de registros da Outbox.
- Informações internas sobre falhas de mensageria.

Autenticação e autorização não fazem parte dos requisitos funcionais originais do desafio.

A execução local deverá utilizar exclusivamente dados sintéticos.

A disponibilização pública de uma instância contendo dados reais exigirá a implementação prévia dos controles de segurança apropriados.

O repositório público não deverá conter credenciais ou configurações sensíveis.

## 19. Documentação OpenAPI

Todos os endpoints deverão possuir documentação OpenAPI contendo:

- Descrição da operação.
- Parâmetros disponíveis.
- Estruturas de requisição.
- Estruturas de resposta.
- Exemplos de utilização.
- Códigos HTTP.
- Respostas de erro.
- Campos obrigatórios.
- Restrições aplicáveis.
- Valores permitidos.

A documentação deverá estar disponível por meio do Swagger UI.

Endpoints inicialmente previstos:

    /swagger-ui/index.html
    /v3/api-docs

A documentação deverá permanecer consistente com os contratos efetivamente implementados.

## 20. Verificação automatizada

Deverão ser implementados testes para verificar:

- Contratos dos endpoints obrigatórios.
- Compatibilidade dos endpoints sem prefixo.
- Códigos HTTP.
- Estruturas JSON.
- Paginação e ordenação.
- Aplicação dos filtros.
- Validação de campos obrigatórios.
- Limites dos campos.
- Normalização de e-mails.
- Comparações case-insensitive.
- Tratamento de duplicidade.
- Inativação idempotente.
- Tratamento de recursos inexistentes.
- Padronização das respostas de erro.
- Propagação do identificador de correlação.
- Ausência de detalhes internos nas respostas de erro.

Os testes deverão verificar o comportamento externo da API, evitando dependência desnecessária de detalhes internos da implementação.

## 21. Engenharia com agentes de IA

As skills responsáveis pela implementação de interfaces HTTP deverão incorporar as regras deste documento.

Os agentes deverão:

- Consultar os contratos existentes antes de criar endpoints.
- Reutilizar os padrões de validação e tratamento de erros.
- Utilizar os casos de uso da camada de aplicação.
- Preservar os limites arquiteturais.
- Documentar os endpoints implementados.
- Criar testes dos contratos.
- Preservar a compatibilidade das versões existentes.

Os agentes não deverão:

- Expor entidades JPA diretamente.
- Implementar regras de negócio nos controllers.
- Acessar diretamente repositórios.
- Retornar códigos HTTP incompatíveis com o resultado da operação.
- Expor informações sensíveis.
- Alterar contratos existentes sem autorização.

## 22. Consequências

A aplicação possuirá contratos externos previsíveis e documentados.

Consumidores poderão integrar-se ao sistema sem depender de detalhes da implementação interna.

A separação entre contratos externos e modelos internos facilitará a evolução da arquitetura.

O versionamento e os testes automatizados reduzirão o risco de incompatibilidades introduzidas por desenvolvedores ou agentes.

## 23. Participação da inteligência artificial

A inteligência artificial auxiliou na definição dos contratos HTTP, estratégias de versionamento, paginação, filtros, validações, tratamento de erros e mecanismos de correlação.

As decisões complementares deverão ser revisadas pelo responsável pelo projeto.

## 24. Referências

- docs/prd.md
- docs/adr/0001-modular-monolith.md
- docs/adr/0002-hexagonal-architecture.md
- docs/adr/0003-persistence-and-audit.md
- docs/adr/0004-messaging-and-event-contracts.md
- docs/adr/0005-domain-modeling.md
- RFC 9110 — HTTP Semantics
- RFC 9457 — Problem Details for HTTP APIs
- Especificação original do desafio técnico.