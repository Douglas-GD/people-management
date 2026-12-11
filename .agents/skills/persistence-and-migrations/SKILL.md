---
name: persistence-and-migrations
description: Implementa migrations, mapeamentos JPA, adaptadores de persistência e restrições de banco que preservam a integridade dos dados sem expor infraestrutura às camadas internas.
---

# Persistence and Migrations

**Versão:** 1.0.0

## Escopo

Use para alterações Flyway, modelos JPA, repositórios/adaptadores, mapeamento domínio-persistência e garantias de PostgreSQL. Consulte `docs/prd.md`, `docs/spec.md`, ADR-0002, ADR-0003, ADR-0005, ADR-0007 e ADR-0008.

Não use para definir invariantes ou estados de negócio (`domain-modeling`), coordenar casos de uso (`application-use-case`), contratos Kafka (`messaging-and-outbox`), semântica do histórico (`audit-history`), contratos HTTP (`rest-api`), estratégia de teste ou revisão.

## Procedimento

1. Identifique requisito, tabelas, compatibilidade com migrations aplicadas e garantia do banco. Registre norma, consequência técnica e lacuna de esquema, concorrência ou retenção.
2. Crie nova migration imutável, com UUID, `snake_case`, UTC/`Instant`, nulidade, chaves, checks e índices necessários. Não modifique migration aplicada nem habilite alteração automática de esquema.
3. Mapeie entidades JPA somente na infraestrutura; converta explicitamente para o domínio e reconstitua agregados sem eventos novos. Preserve `createdAt` e altere `updatedAt` apenas após mudança efetiva.
4. Verifique em PostgreSQL real migrations, mapeamentos, unicidade, referências e comportamento transacional relevante.

## Restrições e colaboração

- Entidade JPA não sai da infraestrutura e não é contrato HTTP; o domínio permanece livre de JPA/Hibernate.
- `application-use-case` define portas; `domain-modeling` define estado válido; `messaging-and-outbox` é dono da publicação, embora esta skill mapeie a Outbox; `audit-history` define semântica histórica, enquanto esta skill mapeia suas tabelas; `rest-api` não acessa repositórios; `automated-testing` cobre integração; `engineering-review` avalia conformidade.
- Não substitua validação de domínio por constraint, nem dispense constraint quando a garantia concorrente for exigida.

## Intervenção humana obrigatória

Solicite decisão antes de mudança destrutiva, migração de dados, retenção, índice/constraint que altere regra aprovada, estratégia de concorrência não definida ou divergência documental.

## Aceitação

Uma alteração é aceitável quando possui migration nova e reversível por estratégia aprovada quando aplicável, mapeamento isolado, garantias de banco rastreáveis e testes de integração PostgreSQL para os riscos alterados. Execute as verificações pertinentes de `AGENTS.md` em cache isolado.
