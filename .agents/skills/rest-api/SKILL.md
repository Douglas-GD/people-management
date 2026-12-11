---
name: rest-api
description: Implementa contratos HTTP, controllers, DTOs, validação estrutural, erros e OpenAPI sem transferir regras de negócio ou persistência para a interface.
---

# REST API

**Versão:** 1.0.0

## Escopo

Use para endpoints Spring MVC, DTOs, mapeamentos HTTP, Bean Validation estrutural, Problem Details, paginação, correlação e OpenAPI. Consulte `docs/prd.md`, `docs/spec.md`, ADR-0002, ADR-0006, ADR-0007 e ADR-0008.

Não use para criar regras de negócio (`domain-modeling`), casos de uso, consultas diretas a repositórios, JPA, Outbox/Kafka, histórico, testes globais ou revisão.

## Procedimento

1. Compare requisito com contratos existentes, incluindo alias sem versão e `/api/v1`. Liste lacunas de compatibilidade, códigos, campos, filtros ou exposição antes de alterar o contrato.
2. Modele DTOs externos independentes de domínio e JPA; valide forma, tipo, campos e limites e encaminhe a intenção ao caso de uso.
3. Mapeie resultados e falhas para códigos, `Problem Details` e códigos estáveis do ADR-0006. Preserve correlação, compatibilidade, paginação determinística e ausência de detalhes internos.
4. Atualize OpenAPI e testes de contrato observáveis para endpoints, respostas, erros e aliases afetados.

## Restrições e colaboração

- Controllers não implementam regra de negócio nem acessam repositórios, entidades JPA, Outbox ou consumidores.
- `application-use-case` é a dependência funcional da interface; `domain-modeling` não recebe DTOs; `persistence-and-migrations`, `messaging-and-outbox` e `audit-history` permanecem ocultos; `automated-testing` cobre contratos; `engineering-review` verifica compatibilidade e segurança.
- Não altere contrato existente ou versão sem autorização humana explícita.

## Intervenção humana obrigatória

Solicite decisão para endpoint novo sem requisito, alteração incompatível, exposição de atributo, semântica HTTP ou código de erro não definido, e pare diante de inconsistência entre contrato e regra de negócio.

## Aceitação

Uma alteração é aceitável quando delega ao caso de uso, preserva contratos e aliases aplicáveis, documenta OpenAPI e testa códigos, JSON, validação, erros e correlação alterados. Execute verificações pertinentes conforme `AGENTS.md`.
