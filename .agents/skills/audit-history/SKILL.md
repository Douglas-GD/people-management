---
name: audit-history
description: Implementa e verifica a preservação assíncrona, imutável e idempotente do histórico integral de registros auditáveis.
---

# Audit History

**Versão:** 1.0.0

## Escopo

Use para histórico de versões, consumidores de auditoria, registros de processamento e proteção de dados auditáveis. Consulte `docs/prd.md`, `docs/spec.md`, ADR-0003, ADR-0004, ADR-0007 e ADR-0008.

Não use para modelar o registro de negócio, publicar eventos em geral, criar migrations sem necessidade de auditoria, expor histórico por HTTP, definir a estratégia global de testes ou revisar alterações.

## Procedimento

1. Identifique tabela auditável, fato que produz versão, representação integral permitida e dados que exigem proteção. Classifique exigências normativas, limites técnicos e lacunas de privacidade, reprocessamento ou retenção.
2. Preserve cada inclusão ou mudança efetiva como versão imutável; operação idempotente sem mudança não cria versão. Não audite a própria gravação histórica.
3. Consuma eventos confirmados de modo assíncrono e idempotente, registrando processamento suficiente para evitar duplicação e recuperar falhas sem perder versões intermediárias.
4. Teste atomicidade com Outbox, imutabilidade, duplicidade, rollback e ausência de recursividade.

## Restrições e colaboração

- Auditoria não altera o agregado nem bloqueia a confirmação da transação principal; não registra segredos ou dados pessoais além do autorizado.
- `domain-modeling` define estado; `application-use-case` coordena a mudança; `persistence-and-migrations` fornece tabelas e mapeamentos; `messaging-and-outbox` entrega eventos; `rest-api` não expõe detalhes internos; `automated-testing` cobre cenários integrados; `engineering-review` avalia privacidade e evidências.
- Não descarte falha de auditoria silenciosamente nem trate somente o estado final como histórico suficiente.

## Intervenção humana obrigatória

Solicite decisão para retenção, mascaramento, acesso, conteúdo não documentado, ordem de versões ou mudança que possa expor dados; interrompa diante de conflito entre privacidade e rastreabilidade.

## Aceitação

A alteração é aceitável quando cada estado exigido é preservado integralmente e imutavelmente, duplicatas não duplicam versão, falhas são recuperáveis e a auditoria não é recursiva. Os testes devem demonstrar cenários afetados com dados sintéticos e recursos reais quando integrarem banco ou Kafka.
