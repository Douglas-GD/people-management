# Skills do People Management

## Objetivo

Este diretório documenta as skills do kit de engenharia com agentes. As instruções executáveis permanecem em `.agents/skills/`; esta documentação explica motivação, abrangência, relacionamentos, avaliação e evolução sem duplicar os documentos normativos.

## Catálogo

| Skill | Versão atual | Situação | Responsabilidade |
|---|---:|---|---|
| `domain-modeling` | 1.1.0 | Versão 1.0.0 utilizada e parcialmente avaliada: 1 cenário aprovado após revisão e refinamentos, 2 parcialmente avaliados e 5 não executados. Versão 1.1.0 evoluída; avaliação comparativa pendente. | Modelar agregados, entidades, objetos de valor, serviços, eventos, invariantes, tempo e reconstituição. |
| `application-use-case` | — | Planejada | Coordenar casos de uso, comandos, consultas e portas. |
| `persistence-and-migrations` | — | Planejada | Implementar persistência, migrations e integridade. |
| `rest-api` | — | Planejada | Implementar contratos e interfaces HTTP. |
| `messaging-and-outbox` | — | Planejada | Implementar eventos de integração, publicação e consumo. |
| `audit-history` | — | Planejada | Preservar histórico e auditoria. |
| `automated-testing` | — | Planejada | Implementar testes e verificações automatizadas. |
| `engineering-review` | — | Planejada | Realizar revisão técnica independente. |

## Domain Modeling 1.0.0

### Motivação e abrangência

A skill existe para manter regras de negócio, invariantes e comportamento dos agregados independentes de frameworks e infraestrutura, conforme ADR-0001, ADR-0002 e ADR-0005. Seu escopo termina antes da coordenação de casos de uso, persistência, mensageria, auditoria e interfaces externas.

### Relação com a arquitetura e outras skills

A skill orienta somente a camada `domain` dos módulos de negócio. `application-use-case` coordena o domínio e as portas; `persistence-and-migrations` fornece as garantias de banco e o mapeamento; `messaging-and-outbox` trata a comunicação externa; `audit-history` trata versões históricas; `rest-api` trata contratos externos; `automated-testing` e `engineering-review` verificam o resultado de modo complementar.

### Avaliação

Os cenários reproduzíveis da versão 1.0.0 estão em [evaluation/domain-modeling.md](evaluation/domain-modeling.md). A skill foi utilizada na implementação de `EmailAddress` e parcialmente avaliada: DM-EVAL-001 foi aprovado após revisão e refinamentos; DM-EVAL-002 e DM-EVAL-007 foram avaliados parcialmente; os cinco cenários restantes não foram executados. A criação da skill, isoladamente, não constitui uso efetivo nem avaliação.

## Domain Modeling 1.1.0

Esta versão evolui o procedimento para identificar ambiguidades, distinguir restrições normativas de decisões pendentes, mapear limites individuais e compostos e isolar invariantes em testes de domínio. Ela não incorpora regras específicas de `EmailAddress` nem substitui as responsabilidades das skills futuras de testes automatizados e revisão independente.

A avaliação comparativa entre as versões está definida em [evaluation/domain-modeling-1.1.0.md](evaluation/domain-modeling-1.1.0.md), com bases seladas independentes, aprovação humana padronizada e verificação-oráculo externa ao agente; ela permanece não executada. Os resultados da 1.0.0 permanecem históricos e inalterados.

### Estratégia de evolução

Qualquer alteração de skill deverá ser motivada por uso observado, mudança normativa aprovada ou falha documentada de avaliação. Para cada versão avaliada, registrar:

- versão avaliada;
- ferramenta e modelo utilizados;
- cenários aplicados;
- limitações observadas;
- intervenções humanas;
- alterações realizadas;
- resultados antes e depois da alteração;
- referência ao commit correspondente, quando existir.

Não registrar resultados, intervenções ou commits inexistentes. Repetir a avaliação quando a skill ou decisão arquitetural relevante mudar e submeter a evolução à revisão humana.
