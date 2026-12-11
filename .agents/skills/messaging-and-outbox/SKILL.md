---
name: messaging-and-outbox
description: Implementa contratos de eventos, Transactional Outbox, publicação, consumo e recuperação de falhas para comunicação assíncrona confiável.
---

# Messaging and Outbox

**Versão:** 1.0.0

## Escopo

Use para contratos de integração, registros Outbox, publicadores, consumidores Kafka, idempotência, reprocessamento e Dead Letter Topic. Consulte `docs/prd.md`, `docs/spec.md`, ADR-0003, ADR-0004, ADR-0007 e ADR-0008.

Não use para decidir fatos de domínio (`domain-modeling`), coordenar o caso de uso (`application-use-case`), mapeamento de banco geral (`persistence-and-migrations`), versões históricas (`audit-history`), HTTP, testes globais ou revisão.

## Procedimento

1. Rastreie fato de negócio, contrato, tópico, chave, consumidor e garantias. Liste ambiguidades de compatibilidade, ordenação, retry ou falha antes de implementar; não infira formato ou semântica.
2. Garanta atomicidade entre mudança principal e Outbox. Publique somente registros confirmados, registre tentativas e falhas e permita recuperação sem perda silenciosa.
3. Faça consumidores idempotentes para duplicatas e encaminhe mensagens irrecuperáveis conforme ADR-0004. Propague correlação sem dados pessoais desnecessários.
4. Teste com Kafka real os contratos e cenários aplicáveis de indisponibilidade, duplicidade, reprocessamento e DLT.

## Restrições e colaboração

- Não publique dentro do agregado, nem eventos de transação revertida; não use Kafka como substituto da persistência transacional.
- `domain-modeling` origina eventos; `application-use-case` os recupera e coordena a transação; `persistence-and-migrations` mapeia a Outbox; `audit-history` consome eventos para versões; `rest-api` não expõe detalhes internos; `automated-testing` cobre integração; `engineering-review` revisa evidências.
- Preserve contratos e tópicos aprovados; mudanças incompatíveis exigem decisão humana.

## Intervenção humana obrigatória

Solicite decisão para evento, tópico, chave, compatibilidade, retry/DLT, ordenação ou garantia transacional não especificada, e interrompa diante de conflito documental.

## Aceitação

A alteração é aceitável quando contratos, chave e correlação são rastreáveis, a Outbox é atômica com a alteração principal, duplicatas não produzem efeito indevido e falhas deixam evidência recuperável. Execute testes Kafka e verificações aplicáveis de `AGENTS.md` quando a infraestrutura estiver disponível.
