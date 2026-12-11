# Teste dedicado de log estruturado — RF-010

- **Data:** 2026-12-11
- **Objetivo:** verificar o log do consumidor de eventos de colaboradores e a ausência de dados pessoais do payload.
- **Skill utilizada:** `automated-testing` 1.0.0.

## Implementação

Foi criado `EmployeeEventLoggingConsumerTest.shouldLogStructuredMetadataWithoutEmployeePersonalData`. O teste usa um envelope sintético contendo nome e e-mail, captura o evento produzido pelo logger do consumidor e verifica:

- presença de `eventId`, `correlationId` e `eventType`;
- ausência do nome e do e-mail inseridos no payload;
- uma única emissão para um evento novo.

## Verificação

| Comando | Resultado observado |
|---|---|
| `./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" -Dtest=EmployeeEventLoggingConsumerTest test` | `BUILD SUCCESS`; 1 teste aprovado, zero falhas, erros ou ignorados, em 9,748 s. |

Nenhuma suíte completa, teste de integração Docker ou commit foi executado nesta atividade.
