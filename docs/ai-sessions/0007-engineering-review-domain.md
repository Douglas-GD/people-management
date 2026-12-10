# Revisão independente da camada de domínio

- **Data:** 2026-12-10
- **Classificação:** evidência original de revisão técnica
- **Skill utilizada:** `engineering-review` 1.0.0.
- **Escopo:** agregados, objetos de valor, eventos, políticas, testes unitários, independência arquitetural e evidências da implementação de domínio.

## Evidência externa informada pelo responsável

O responsável informou a execução externa de `./mvnw clean verify` com `BUILD SUCCESS`, 46 testes aprovados, zero falhas, zero erros, zero ignorados e duração de 56,403 segundos. Essa execução não foi repetida nesta revisão.

## Achados

| Gravidade | Localização | Problema | Evidência e impacto |
|---|---|---|---|
| Média | `employee/domain/event/EmployeeCreatedEvent.java` e `EmployeeStatusChangedEvent.java` | Os construtores públicos validam apenas nulidade. `EmployeeCreatedEvent` aceita `INACTIVE`; `EmployeeStatusChangedEvent` aceita o mesmo status anterior/atual e a transição `INACTIVE` para `ACTIVE`. | Contradiz RN-004, RN-006, RN-007 e a transição `ACTIVE -> INACTIVE` do ADR-0005 quando os eventos forem construídos fora de `Employee`. Os testes cobrem a produção pelo agregado, mas não rejeitam esses eventos inválidos diretamente. |
| Média | `src/test/java/.../architecture` inexistente | Não há teste ArchUnit configurado para ARCH-001 a ARCH-004. | ADR-0007 exige salvaguarda automática para impedir dependências de Spring, JPA, Kafka e camadas externas no domínio. A inspeção desta revisão não encontrou tais imports, mas não substitui a verificação automatizada obrigatória. |

## Limites da revisão

Não houve alteração de código, testes, configuração ou dependências. Não foram propostos ajustes cosméticos. A garantia de unicidade concorrente, persistência, Outbox, auditoria e contratos de integração permanece fora do escopo desta implementação de domínio.
