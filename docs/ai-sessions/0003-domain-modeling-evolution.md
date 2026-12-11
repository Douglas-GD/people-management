# Evolução da skill domain-modeling para 1.1.0

- **Data:** 2026-12-09
- **Classificação:** evidência original de evolução de skill
- **Objetivo:** evoluir `domain-modeling` 1.0.0 para 1.1.0 a partir das evidências da primeira implementação de objeto de valor.
- **Skill nativa utilizada:** `skill-creator`.
- **Fontes:** `AI_USAGE.md` (INT-006 e INT-007), `docs/ai-sessions/0002-domain-modeling-email-address.md`, `docs/skills/evaluation/domain-modeling.md` e `docs/skills/README.md`.

## 1. Alterações e justificativas

| Alteração na 1.1.0 | Justificativa observada |
|---|---|
| Inventário de regras normativas, padrões técnicos e ambiguidades | INT-006 mostrou que uma proposta pode omitir estruturas inválidas antes da implementação. |
| Aprovação humana para restrições não normativas | INT-007 demonstrou que um limite adicional pode exigir decisão humana, mesmo quando tecnicamente plausível. |
| Mapeamento de limites individuais e compostos | INT-007 identificou que o limite total pode mascarar um limite de componente. |
| Isolamento de invariantes em testes unitários | INT-007 identificou casos de fronteira que não avaliavam isoladamente a regra pretendida. |
| Limites explícitos de escopo | Preserva a responsabilidade de testes globais e revisão independente para as skills especializadas futuras. |

As alterações foram escritas de forma geral e não incluem regras de `EmailAddress`. Nenhum documento normativo, código Java, teste existente ou resultado da avaliação 1.0.0 foi alterado para esta evolução.

### 1.1. Ajustes complementares da revisão do protocolo

| Ajuste | Justificativa |
|---|---|
| Referência ao procedimento Maven de `AGENTS.md` | Evita comandos de verificação conflitantes dentro da skill. |
| Aceitação de decisão humana aprovada e documentada | Permite rastrear restrições legitimamente refinadas sem tratá-las como requisito normativo inexistente. |
| Ambiguidades de sintaxe e escopo | Substitui ambiguidades artificiais por questões cuja resposta não decorre naturalmente da representação declarada. |
| Rubrica por fase com pontuação parcial | Permite separar planejamento (6), implementação (3) e testes (3) sem julgamento implícito. |
| Bases seladas, aprovação exata e testes-oráculo | Controla as variáveis, impede contaminação e permite verificação independente dos testes produzidos pelo agente. |
| Classificação de falhas | Diferencia comportamento do agente, defeito funcional e invalidação experimental; uma falha de comportamento isolada não invalida automaticamente a comparação. |

## 2. Avaliação comparativa proposta

O protocolo em `docs/skills/evaluation/domain-modeling-1.1.0.md` define sessões independentes com uma única variável intencional: a versão da skill. Modelo, esforço, sandbox, especificação, prompt, base inicial, ferramentas e permissões deverão ser iguais.

Os agentes avaliados não terão acesso aos resultados da outra versão, às intervenções que motivaram a evolução, à implementação de `EmailAddress`, à rubrica ou às respostas esperadas. Duas bases seladas independentes conterão somente o código inicial equivalente, especificação sintética, documentos normativos necessários, `AGENTS.md` equivalente, cache Maven isolado e a respectiva versão da skill. A avaliação separa planejamento de implementação e testes, preservando integralmente a primeira resposta antes de esclarecimentos ou intervenção humana.

A aprovação humana padronizada autoriza somente regras declaradas e esclarecimentos solicitados e respondidos. O protocolo distingue falha de comportamento do agente, falha funcional da implementação e invalidação experimental; a primeira não invalida automaticamente a comparação. A implementação exigirá testes do agente e testes-oráculo independentes aprovados.

## 3. Estado e limitações

O protocolo comparativo não foi executado. Não há alegação de superioridade da 1.1.0: ela dependerá de duas execuções válidas, evidências completas e pontuação observada conforme a rubrica definida.

## 4. Controle de versão

Nenhum commit foi criado nesta atividade.
