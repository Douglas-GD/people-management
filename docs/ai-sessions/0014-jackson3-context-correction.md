# Correção da injeção Jackson 3 da Outbox

- **Data:** 2026-12-10
- **Classificação:** evidência original de correção
- **Skills utilizadas:** `engineering-review` 1.0.0 e `automated-testing` 1.0.0.
- **Escopo:** compatibilidade de Jackson com Spring Boot 4.1.3, injeção do serializador da Outbox e teste de contexto sem Docker.

## Regressão informada

A validação humana externa não conseguiu inicializar o contexto Spring. A causa registrada nos relatórios Surefire foi:

    No qualifying bean of type 'com.fasterxml.jackson.databind.ObjectMapper' available

O bean ausente era a dependência de construtor de `EmployeeOutboxEnvelopeSerializer`.

## Revisão de compatibilidade

O `pom.xml` usa Spring Boot 4.1.3. As dependências efetivas do Boot incluem:

- `spring-boot-jackson` 4.1.3;
- `tools.jackson.core:jackson-databind` 3.1.8;
- `org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration`, que fornece `tools.jackson.databind.json.JsonMapper`.

Jackson 2 permanece em dependências transitivas preexistentes de bibliotecas do projeto, mas não é o mapeador configurado pelo Boot nem é necessário para a Outbox. A dependência direta de `com.fasterxml.jackson.core:jackson-databind` havia sido adicionada exclusivamente na correção anterior e não fornecia um bean `com.fasterxml.jackson.databind.ObjectMapper`; ela foi removida. Não foi introduzida nenhuma nova dependência.

## Correções

- `EmployeeOutboxEnvelopeSerializer` passou a receber `tools.jackson.databind.json.JsonMapper`.
- A serialização continua delegada ao mapper, preservando o envelope tipado e todos os campos obrigatórios do ADR-0004.
- Os testes do envelope usam Jackson 3, eliminando a validação com uma API diferente da usada em produção.
- `OutboxSerializationContextTest` usa `JacksonAutoConfiguration` real e o componente de produção em um `ApplicationContextRunner`; não inicializa PostgreSQL, Kafka ou Docker.

## Verificações

| Comando | Resultado observado |
|---|---|
| `./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" -Dtest=OutboxSerializationContextTest,EmployeeOutboxEnvelopeSerializerTest,PersistenceExceptionMapperTest,CreateDepartmentServiceTest,CreatePositionServiceTest,EmployeeApplicationServiceTest,EmployeeQueryServiceTest,DomainArchitectureTest test` | Aprovado: 33 testes, 0 falhas, 0 erros e 0 ignorados. Compilou 79 fontes principais e 26 de teste. |
| Testes PostgreSQL/Testcontainers | Não executados no sandbox por instrução; não foram necessários para provar a criação e injeção do bean de serialização. |

## Limitações

O plugin Maven usado para apresentar uma árvore completa de dependências não está disponível no cache offline. A conclusão de compatibilidade foi baseada no `pom.xml`, nos POMs e JARs disponíveis no cache, no relatório Surefire da falha externa e no teste de contexto executado. Nenhuma migration, garantia transacional ou publicação Kafka foi alterada. Nenhum commit foi criado.

## Validação humana externa posterior

O responsável executou a verificação completa fora do sandbox após a correção:

| Comando | Resultado informado pelo responsável |
|---|---|
| `./mvnw clean verify` | `BUILD SUCCESS`; 91 testes aprovados, 0 falhas, 0 erros, 0 ignorados, em 50,920 segundos. |

Essa validação externa cobre a persistência PostgreSQL, a Outbox transacional e a configuração Jackson corrigida. O resultado foi informado pelo responsável; não foi reproduzido no sandbox.
