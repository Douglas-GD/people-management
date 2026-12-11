---
name: application-use-case
description: Implementa casos de uso, comandos, consultas e portas que coordenam o domínio e seus adaptadores, sem incorporar regras de domínio ou detalhes de infraestrutura.
---

# Application Use Case

**Versão:** 1.0.0

## Escopo

Use para criar ou alterar comandos, consultas, resultados, portas de entrada ou saída e a coordenação transacional dos módulos `employee`, `department` e `position`. Consulte `docs/prd.md`, `docs/spec.md`, ADR-0001, ADR-0002, ADR-0005, ADR-0007 e ADR-0008. As fontes normativas prevalecem sobre esta skill.

Não use como skill principal para invariantes de agregados (`domain-modeling`), implementações JPA/Flyway (`persistence-and-migrations`), Outbox/Kafka (`messaging-and-outbox`), histórico (`audit-history`), HTTP (`rest-api`), estratégia de testes (`automated-testing`) ou revisão (`engineering-review`).

## Procedimento

1. Relacione o requisito a um fluxo, agregado e portas. Separe regra normativa, garantia técnica e lacuna material; apresente a lacuna ao responsável antes de escolher comportamento, transação ou erro.
2. Modele entradas e saídas independentes de HTTP, JPA e Kafka. Coordene verificações externas, comportamentos de domínio, persistência e recuperação de eventos na ordem exigida.
3. Faça consultas sem efeitos e comandos com fronteira transacional compatível com ADR-0003. Converta falhas esperadas sem vazar detalhes de adaptadores.
4. Crie testes unitários do caso de uso com portas controladas; encaminhe testes de banco, HTTP ou mensageria à skill correspondente.

## Restrições e colaboração

- A aplicação não depende de Spring, JPA, controllers, Kafka ou adaptadores; não implementa invariantes do domínio.
- `domain-modeling` fornece comportamento e eventos; `persistence-and-migrations` implementa portas; `messaging-and-outbox` publica eventos recuperados; `audit-history` processa versões; `rest-api` adapta requisições; `automated-testing` define verificações entre camadas; `engineering-review` avalia a alteração.
- Não introduza porta, exceção ou abstração sem consumidor e responsabilidade concreta.

## Intervenção humana obrigatória

Solicite decisão antes de criar fluxo, política de unicidade, semântica de erro, limite transacional ou contrato de porta não definido nos documentos, ou ao encontrar divergência normativa.

## Aceitação

A alteração está apta quando o fluxo rastreia o requisito, preserva as invariantes delegadas ao domínio, usa apenas portas para efeitos externos, distingue consulta de comando e possui testes dos caminhos aplicáveis. Execute as verificações pertinentes pelo procedimento de `AGENTS.md`; não declare resultado não executado como aprovado.
