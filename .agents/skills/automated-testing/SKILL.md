---
name: automated-testing
description: Implementa testes comportamentais, de integração, arquitetura e contrato proporcionais ao risco, preservando a independência entre a implementação e sua verificação.
---

# Automated Testing

**Versão:** 1.0.0

## Escopo

Use para criar ou evoluir testes unitários, integração PostgreSQL/Kafka, HTTP, arquiteturais e ponta a ponta, além das verificações de qualidade já configuradas. Consulte `docs/prd.md`, `docs/spec.md`, ADR-0001 a ADR-0007 e ADR-0008.

Não use como skill principal para definir comportamento de produção, reduzir critérios de qualidade, alterar requisitos para acomodar testes ou realizar revisão independente (`engineering-review`).

## Procedimento

1. Derive cenários observáveis do requisito e risco alterado, separando comportamento normal, fronteiras, falhas, concorrência e efeitos assíncronos quando aplicáveis. Registre lacuna normativa antes de inventar resultado esperado.
2. Escolha o menor nível que prova a garantia: domínio e aplicação sem infraestrutura; HTTP com MockMvc; PostgreSQL e Kafka com Testcontainers; ArchUnit para limites; ponta a ponta apenas para fluxos críticos.
3. Mantenha dados sintéticos, testes independentes e determinísticos. Isole cada regra para que outra validação não mascare o resultado.
4. Execute verificações pertinentes e reporte comandos, escopo, resultados e bloqueios, incluindo cobertura e análise estática quando configuradas.

## Restrições e colaboração

- Não remova testes, reduza cobertura, enfraqueça asserções ou desabilite salvaguardas para obter aprovação.
- `domain-modeling`, `application-use-case`, `persistence-and-migrations`, `messaging-and-outbox`, `audit-history` e `rest-api` preservam a responsabilidade pelo código de produção; esta skill verifica seus comportamentos. `engineering-review` revisa evidências e lacunas sem ser substituída pelos testes.
- H2 não substitui PostgreSQL para garantias específicas; mocks não comprovam contrato de Kafka ou integridade de banco.

## Intervenção humana obrigatória

Solicite decisão para alterar meta de qualidade, adicionar dependência, usar dados não sintéticos, aceitar comportamento não especificado ou quando dependência externa impedir verificação essencial.

## Aceitação

Os testes são aceitáveis quando rastreiam requisito ou garantia, falham para a regressão que pretendem detectar, usam o nível correto e não dependem de ordem ou infraestrutura indevida. Registre como aprovado somente o que foi executado com sucesso; diferencie bloqueio e não execução.
