# Implementação da camada de aplicação

- **Data:** 2026-12-10
- **Classificação:** evidência original de implementação
- **Objetivo:** implementar os casos de uso, as portas e os modelos de aplicação aprovados para Department, Position e Employee, sem adaptadores de infraestrutura, mensageria, auditoria ou REST.
- **Skills utilizadas:** `application-use-case` 1.0.0 e `automated-testing` 1.0.0.

## Escopo implementado

- `CreateDepartmentUseCase` e `CreatePositionUseCase`, com comandos, resultados, portas de persistência e distinção de conflito de negócio.
- `CreateEmployeeUseCase` e `DeactivateEmployeeUseCase`, com portas de persistência, consulta de referências e Outbox.
- `ListEmployeesUseCase` e `SearchEmployeesUseCase`, com paginação padrão `page=0`, `size=20`, limite de 100 itens, ordenação por campos permitidos e filtros combinados por AND.
- `TransactionRunner`, `UuidGenerator` e `CurrentTimeProvider` como portas de aplicação independentes de framework.
- Exceções de aplicação distintas para recurso inexistente, referência inválida e conflito de negócio, para futuro mapeamento HTTP 404, 422 e 409.

## Decisões dentro do escopo aprovado

As operações de escrita executam por `TransactionRunner`. Na criação e inativação efetiva de Employee, a persistência do agregado e o armazenamento dos eventos de domínio na Outbox pertencem à mesma operação fornecida ao runner. A implementação futura do adaptador transacional deverá materializar essa fronteira como uma transação de infraestrutura; sua atomicidade física será comprovada por testes de integração na atividade correspondente.

Inativar Employee já inativo permanece idempotente: não aciona a porta de persistência nem a porta da Outbox. Eventos de auditoria foram deliberadamente omitidos, sem fechar a fronteira transacional contra sua inclusão futura.

## Testes implementados

Os testes unitários usam portas gravadoras em memória e um `TransactionRunner` imediato de teste. Eles cobrem:

- persistência e evento de criação de Employee;
- ausência de gravações e eventos em conflito de email e referência inválida;
- recurso inexistente na inativação;
- inativação efetiva e inativação idempotente;
- criação e conflito de Department e Position;
- paginação padrão, limites, ordenação e encaminhamento de todos os filtros de busca.

## Verificações

| Comando | Resultado observado |
|---|---|
| `./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" -Dtest=CreateDepartmentServiceTest,CreatePositionServiceTest,EmployeeApplicationServiceTest,EmployeeQueryServiceTest test` | Aprovado: 14 testes, 0 falhas, 0 erros e 0 ignorados. |
| `./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" test` | Parcialmente executado: 68 testes, 0 falhas, 1 erro e 0 ignorados. Os 67 testes unitários e arquiteturais foram aprovados; `PeopleManagementApplicationTests` falhou antes de executar por indisponibilidade do socket Docker para o Testcontainers no sandbox. |
| `git diff --check` | Aprovado, sem erros de espaços em branco. |

## Limitações

Não foram implementados adaptadores de persistência, Kafka, Outbox física, auditoria ou interfaces REST. Logo, a atomicidade efetiva entre banco e Outbox ainda não possui validação de integração e depende do adaptador transacional futuro. O bloqueio do teste de contexto é limitação conhecida do sandbox; nenhuma alteração de ambiente foi realizada para contorná-lo. Nenhum commit foi criado nesta atividade.
