# Implementação completa da camada de domínio

- **Data:** 2026-12-10
- **Classificação:** evidência original de implementação
- **Objetivo:** implementar o domínio de Department, Position e Employee, preservando `EmailAddress` e sem criar infraestrutura, aplicação, mensageria ou API.
- **Skills utilizadas:** `domain-modeling` 1.1.0 e `automated-testing` 1.0.0.

## Decisões humanas aprovadas

- Objetos de valor textuais aplicam `strip()`, preservam maiúsculas e minúsculas e rejeitam valor vazio após normalização.
- A unicidade de Position é composta por título com comparação exata e nível de senioridade.
- A inativação não aceita instante anterior a `updatedAt`, mas aceita igualdade.

## Alterações realizadas

Foram implementados identificadores UUID tipados compartilhados, objetos de valor de texto, `EmployeeStatus`, `PositionLevel`, os três agregados, eventos imutáveis de Employee e políticas puras que recebem fatos já consultados. Criação e reconstituição são fluxos distintos; reconstituição não registra eventos. `Employee` registra evento na criação e apenas na inativação efetiva, mantendo a inativação repetida sem alteração de tempo ou novo evento.

Os testes unitários usam somente JUnit e dados sintéticos. Eles cobrem IDs, limites e normalização dos objetos de valor, agregados, consistência temporal, eventos, idempotência, reconstituição e políticas. `EmailAddress` e seus testes permaneceram sem alteração.

## Verificações

| Comando | Resultado observado |
|---|---|
| `./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" clean compile` | Aprovado; 20 arquivos principais compilados. |
| Testes unitários de domínio direcionados | Aprovado; 45 testes, 0 falhas, 0 erros e 0 ignorados. |
| `./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" test` | Bloqueado no teste preexistente de contexto: Docker/Testcontainers indisponível no sandbox. Naquela execução, 39 testes unitários de domínio foram aprovados antes da reorganização posterior dos testes. |
| `./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" clean verify` | Bloqueado pela mesma indisponibilidade de Docker antes das fases posteriores do Maven. A execução final compilou 20 arquivos principais e 14 de teste, e executou os 45 testes unitários de domínio com sucesso antes do bloqueio. |

## Limitações

Não há teste arquitetural configurado para comprovar automaticamente a independência de framework do domínio. A garantia concorrente de unicidade, chaves estrangeiras, persistência de eventos e auditoria pertence às atividades posteriores de aplicação, persistência, mensageria e auditoria. Nenhuma dependência, ambiente, configuração de Docker ou teste preexistente foi alterado; nenhum commit foi criado.
