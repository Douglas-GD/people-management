# Persistência, migrations e Outbox transacional

- **Data:** 2026-12-10
- **Classificação:** evidência original de implementação
- **Skills utilizadas:** `persistence-and-migrations` 1.0.0 e `automated-testing` 1.0.0.
- **Escopo aprovado:** migrations Flyway, JPA, adaptadores de persistência, `TransactionRunner`, Outbox transacional, consultas e testes PostgreSQL, sem Kafka, auditoria assíncrona ou REST.

## Implementação realizada

- Migrations Flyway V1 a V6 criam tabelas de negócio, `employee_events`, `outbox_events` e as quatro tabelas de auditoria imutáveis.
- As migrations definem UUID, `TIMESTAMPTZ`, checks temporais, estados permitidos, referências, índices de consulta, unicidade de e-mail e nome de Department sem diferenciação de maiúsculas/minúsculas, e unicidade exata de `Position(title, level)`.
- Entidades, repositórios e adaptadores JPA permanecem nos pacotes `infrastructure`; a conversão reconstitui os agregados explicitamente e não gera eventos de domínio.
- `SpringTransactionRunner` usa `TransactionTemplate`; a configuração de composição fica na raiz da aplicação, não em `shared`, para preservar a ausência de ciclos entre módulos.
- O adaptador de Employee executa `flush` antes de a Outbox consultar a versão otimista persistida. A linha de Outbox recebe UUID próprio como `eventId`, `correlationId` por execução de escrita, tópico e chave previstos, estado `PENDING` e payload JSON dos eventos obrigatórios.
- `spring.jpa.open-in-view` foi desabilitado e Hibernate foi configurado para `ddl-auto=validate`.
- O contexto de Testcontainers foi ajustado para `postgres:18.0`, sem imagens com tag `latest` e sem inicializar Kafka nesta atividade.

## Auditoria e mensageria adiadas

As estruturas `_log` foram criadas pelas migrations, preservando a fonte de verdade definida nos ADRs. Não foram implementados `RecordChangedEvent`, gravação de eventos de auditoria na Outbox, consumidores, publicação Kafka ou processamento assíncrono. Essas responsabilidades continuam reservadas às atividades de auditoria e mensageria.

## Testes e salvaguardas

`PersistenceIntegrationTest` foi preparado com PostgreSQL real/Testcontainers. Ele cobre aplicação das migrations, constraints de banco, versão da Outbox, correlação, rollback conjunto, inativação idempotente, filtros, ordenação determinística e lock otimista. Não foi executado no sandbox por depender de Docker, conforme instrução expressa.

O ArchUnit agora cobre ARCH-008 (entidades JPA na infraestrutura), ARCH-009 (ausência de ciclos entre módulos) e ARCH-010 (núcleo de um módulo não acessa infraestrutura de outro).

## Verificações executadas

| Comando | Resultado observado |
|---|---|
| Primeira execução offline dos testes direcionados | Reprovada na compilação: Jackson não estava disponível no classpath de produção. Nenhuma dependência ou ambiente foi alterado. |
| `./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" -Dtest=CreateDepartmentServiceTest,CreatePositionServiceTest,EmployeeApplicationServiceTest,EmployeeQueryServiceTest,DomainArchitectureTest test` | Aprovado após corrigir a serialização sem dependências: 29 testes, 0 falhas, 0 erros e 0 ignorados. Compilou 78 fontes principais e 23 fontes de teste, incluindo os testes de integração. |
| Testes PostgreSQL/Testcontainers | Não executados por instrução, pois dependem de Docker indisponível no sandbox. |

Nenhum commit foi criado nesta atividade. O `README.md` não rastreado foi preservado.
