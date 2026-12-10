---
name: engineering-review
description: Realiza revisão técnica independente de alterações quanto a requisitos, arquitetura, segurança, testes e evidências, sem substituir a aprovação humana ou implementar o escopo revisado.
---

# Engineering Review

**Versão:** 1.0.0

## Escopo

Use para revisar uma alteração concluída ou proposta, confrontando-a com PRD, especificação, ADRs, `AGENTS.md`, contratos e evidências de verificação. Consulte os documentos pertinentes à mudança e ADR-0008.

Não use para aprovar integração, modificar código sob revisão, criar requisito, assumir papel de teste especializado ou substituir a decisão humana.

## Procedimento

1. Delimite arquivos, requisito, documentação e verificações. Inspecione diferenças e evidências antes de concluir; classifique fatos, riscos, lacunas e suposições não aprovadas.
2. Verifique aderência funcional, limites hexagonais/modulares, persistência/auditoria/mensageria quando afetadas, compatibilidade de contratos, privacidade e qualidade dos testes.
3. Confirme resultados executados, procurando cenários negativos, efeitos persistentes e afirmações sem evidência. Diferencie defeito, risco, melhoria opcional, bloqueio externo e verificação não executada.
4. Produza relatório rastreável com severidade, localização, regra aplicável, evidência e ação necessária. Não alegue aprovação humana nem resultado inexistente.

## Restrições e colaboração

- A revisão é independente da implementação e não altera escopo nem critérios obrigatórios.
- `domain-modeling`, `application-use-case`, `persistence-and-migrations`, `messaging-and-outbox`, `audit-history` e `rest-api` são avaliadas em seus limites; `automated-testing` fornece evidência, mas não prova sozinho a correção. Encaminhe correções à skill dona da especialidade.
- Não aceite cobertura como evidência suficiente, nem sugira acesso externo, dados reais ou flexibilização de salvaguardas.

## Intervenção humana obrigatória

Solicite decisão quando documentação divergir, quando a correção exigir mudança de requisito/ADR/contrato, quando evidência essencial estiver indisponível ou antes de qualquer integração.

## Aceitação

Uma revisão é concluída quando declara escopo, fontes, verificações realmente observadas, achados rastreáveis e limitações. Ela está pronta para aprovação humana, não para integrar ou autorizar mudanças autonomamente.
