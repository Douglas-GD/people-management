# Infraestrutura e salvaguardas de qualidade

- **Data:** 2026-12-11
- **Skills utilizadas:** `automated-testing` e `engineering-review` 1.0.0.

## Alterações

- Dockerfile multi-stage com Java 21 e usuário não-root.
- Compose com aplicação, PostgreSQL 18.1 e Kafka 4.2.2 em KRaft.
- Variáveis de banco e Kafka, Actuator limitado a health, info e metrics.
- CI GitHub Actions, matriz de rastreabilidade e separação Surefire/Failsafe.
- JaCoCo configurado com limites globais de 80% linhas e 70% ramificações; Checkstyle e SpotBugs em `verify`.

## Verificações

| Comando | Resultado observado |
|---|---|
| `./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" test` | Bloqueado antes da compilação: `maven-failsafe-plugin:3.5.6` não está no cache Maven isolado. Nenhum acesso externo ou alteração do ambiente foi realizada. |

Os testes Docker continuam não executados no sandbox. Para validar fora dele após disponibilizar as dependências, executar `./mvnw clean verify`.
