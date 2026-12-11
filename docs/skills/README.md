# Skills do People Management

## Objetivo

Este diretório documenta as skills do kit de engenharia com agentes. As instruções executáveis permanecem em `.agents/skills/`; esta documentação explica motivação, abrangência, relacionamentos, avaliação e evolução sem duplicar os documentos normativos.

## Catálogo

| Skill | Versão atual | Situação | Responsabilidade |
|---|---:|---|---|
| `domain-modeling` | 1.1.0 | Utilizada na camada de domínio; avaliação comparativa registrada. | Modelar agregados, entidades, objetos de valor, serviços, eventos, invariantes, tempo e reconstituição. |
| `application-use-case` | 1.0.0 | Utilizada na camada de aplicação e em sua revisão. | Coordenar casos de uso, comandos, consultas e portas. |
| `persistence-and-migrations` | 1.0.0 | Utilizada em migrations, JPA, Outbox e correções PostgreSQL. | Implementar migrations, persistência e integridade de banco. |
| `rest-api` | 1.0.0 | Utilizada na API REST e OpenAPI. | Implementar contratos e interfaces HTTP. |
| `messaging-and-outbox` | 1.0.0 | Utilizada em publicação Kafka, consumidores e recuperação. | Implementar contratos de eventos, Outbox, publicação e consumo. |
| `audit-history` | 1.0.0 | Utilizada em snapshots e histórico assíncrono. | Preservar versões históricas imutáveis e auditoria assíncrona. |
| `automated-testing` | 1.0.0 | Utilizada em todas as camadas e salvaguardas. | Implementar testes e verificações automatizadas. |
| `engineering-review` | 1.0.0 | Utilizada nas revisões de domínio, aplicação, persistência e qualidade. | Realizar revisão técnica independente baseada em evidências. |

## Domain Modeling 1.0.0

### Motivação e abrangência

A skill existe para manter regras de negócio, invariantes e comportamento dos agregados independentes de frameworks e infraestrutura, conforme ADR-0001, ADR-0002 e ADR-0005. Seu escopo termina antes da coordenação de casos de uso, persistência, mensageria, auditoria e interfaces externas.

### Relação com a arquitetura e outras skills

A skill orienta somente a camada `domain` dos módulos de negócio. `application-use-case` coordena o domínio e as portas; `persistence-and-migrations` fornece as garantias de banco e o mapeamento; `messaging-and-outbox` trata a comunicação externa; `audit-history` trata versões históricas; `rest-api` trata contratos externos; `automated-testing` e `engineering-review` verificam o resultado de modo complementar.

### Avaliação

Os cenários reproduzíveis da versão 1.0.0 estão em [evaluation/domain-modeling.md](evaluation/domain-modeling.md). A skill foi utilizada na implementação de `EmailAddress` e parcialmente avaliada: DM-EVAL-001 foi aprovado após revisão e refinamentos; DM-EVAL-002 e DM-EVAL-007 foram avaliados parcialmente; os cinco cenários restantes não foram executados. A criação da skill, isoladamente, não constitui uso efetivo nem avaliação.

## Domain Modeling 1.1.0

Esta versão evolui o procedimento para identificar ambiguidades, distinguir restrições normativas de decisões pendentes, mapear limites individuais e compostos e isolar invariantes em testes de domínio. Ela não incorpora regras específicas de `EmailAddress` nem substitui as responsabilidades das skills futuras de testes automatizados e revisão independente.

A avaliação comparativa entre as versões está definida em [evaluation/domain-modeling-1.1.0.md](evaluation/domain-modeling-1.1.0.md), com bases seladas independentes, aprovação humana padronizada e verificação-oráculo externa ao agente. A execução posterior registrada na sessão 0004 atribuiu 9/12 a ambas as versões, mas teve controles de isolamento e de base incompletamente demonstrados; portanto, não valida superioridade da 1.1.0. Os resultados da 1.0.0 permanecem históricos e inalterados.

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

## Evidências de utilização e evolução

| Skill | Evidências de uso |
|---|---|
| `domain-modeling` | Sessões 0002, 0006, 0007 e 0008; avaliações em `evaluation/`. |
| `application-use-case` | Sessões 0009 e 0010. |
| `persistence-and-migrations` | Sessões 0011 a 0014. |
| `messaging-and-outbox` e `audit-history` | Sessão 0015, com correções posteriores registradas no diário. |
| `rest-api` | Sessão 0016. |
| `automated-testing` | Sessões de implementação e correção 0006 a 0018. |
| `engineering-review` | Sessões 0007, 0010, 0012, 0014, 0015 e 0018. |

As instruções executáveis permanecem em `.agents/skills/`. As sessões e `AI_USAGE.md` são a fonte de evidência histórica; este catálogo não atribui avaliação, aprovação ou resultado que não esteja registrado nesses artefatos.

## Avaliações consolidadas

- [Avaliação de prompts](evaluation/prompt-evaluation.md): dois prompts históricos satisfatórios, um prompt inadequado e sua reformulação.
- [Análise de tokens e custo](evaluation/token-and-cost-analysis.md): métricas disponíveis, indisponibilidades e regra de não duplicação.
- [Evolução das skills](evaluation/skill-evolution.md): comparação `domain-modeling` 1.0.0/1.1.0 e propostas justificadas para as demais skills.
