# Avaliação histórica de prompts

## Escopo e método

Esta avaliação foi realizada em 2026-12-11 a partir de `AI_USAGE.md`, sessões 0001–0021, avaliações de `domain-modeling`, da transcrição da conversa de desenvolvimento preservada no contexto desta atividade e dos três JSONL locais identificados para o projeto. Ela prioriza instruções realmente usadas; nenhum experimento complementar foi executado, nenhum código da aplicação foi alterado e nenhum resultado foi reconstruído artificialmente.

Os critérios abaixo foram definidos antes da análise retrospectiva e permanecem idênticos para todos os prompts. Cada critério vale um ponto: (C1) objetivo e escopo explícitos; (C2) requisitos ou limites verificáveis; (C3) preservação de decisão humana quando necessária; (C4) resultado rastreável; (C5) ausência de extrapolação de escopo observada. Percentuais são a razão entre critérios atendidos e aplicáveis, não uma medida de qualidade geral.

Segundo estimativa declarada pelo responsável, 100% do código da aplicação foi gerado por IA. Esse dado não altera a pontuação dos prompts nem substitui a supervisão humana: requisitos, decisões e critérios foram definidos ou aprovados pelo responsável, que leu, auditou, revisou e validou o resultado. Não existe medição automatizada de autoria por linha para esse percentual.

## Prompts históricos satisfatórios

### Prompt 1 — Requisitos de auditoria

> sim, mas adicione nos registros do banco de dados, todos, o createdAt e updatedAt e todas as tabelas devem ter uma tabela contraparte, que será a de logs, sempre que um registro novo for feito ou alterado, o registro deve ser, posteriormente, copiado para essa tabela, para termos o histórico das mudanças

**Resultado observado:** o PRD passou a prever controle temporal, tabelas `_log`, preservação de versões intermediárias, Outbox e idempotência. A decisão foi posteriormente materializada por `persistence-and-migrations`, `messaging-and-outbox`, `audit-history` e `automated-testing`, com validação operacional externa em Compose. A instrução define objetivo, dados envolvidos e finalidade; as decisões de arquitetura foram submetidas à aprovação humana.

**Avaliação:** C1, C2, C3, C4 e C5 atendidos — **5/5 (100%)**. A evidência é suficiente para concluir que a instrução foi eficaz para estabelecer requisitos; ela não isola o efeito de cada skill nem mede custo ou duração da IA.

**Referências:** `AI_USAGE.md`, seção 6.1; sessões 0011, 0015, 0018 e 0021.

### Prompt 2 — Normalização de e-mails

> podemos definir que os e-mails serão armazenados sempre em lowercase e a comparação será case-insentive?

**Resultado observado:** RN-003 e ADR-0005 foram atualizados; `EmailAddress` passou a normalizar com letras minúsculas e o PostgreSQL recebeu a garantia correspondente. A decisão foi refinada e aprovada pelo responsável antes de sua implementação e recebeu testes de domínio e persistência.

**Avaliação:** C1, C2, C3, C4 e C5 atendidos — **5/5 (100%)**. A conclusão é suficiente apenas para a decisão de normalização e unicidade; não comprova integralmente a validade sintática de e-mails, que exigiu refinamento posterior.

**Referências:** `AI_USAGE.md`, seções INT-003, 5.1 e 6.1; sessões 0002 e 0011.

## Prompt inadequado e reformulação histórica

### Prompt 3 — Inadequado

> continue

O comando foi efetivamente enviado quando uma atividade de persistência já estava em andamento. Ele não identifica o ponto de retomada, o escopo pendente, o estado de alterações existentes, verificações permitidas ou restrições. A ausência dessas informações exigiu reformulação imediata, sem evidência de conclusão autônoma da atividade a partir dessa única palavra.

**Avaliação:** C1, C2, C3, C4 e C5 não atendidos — **0/5 (0%)**. Há evidência suficiente para concluir que o prompt é inadequado para retomar trabalho de engenharia; não há métrica de duração ou token para atribuir-lhe custo isolado.

### Prompt 3 reformulado

> Continue de onde parou, preservando as alterações já realizadas.
> Conclua o plano aprovado e as verificações pendentes.
> Não repita etapas concluídas.

O prompt reformulado fixa a retomada, preservação de estado, referência ao plano aprovado e proibição de repetição. Ele reduziu a ambiguidade operacional que motivara a reformulação. As evidências posteriores de persistência, correções da Outbox e validações externas permanecem nas sessões 0011–0014; elas comprovam a continuidade do trabalho, mas não permitem atribuir todo o resultado exclusivamente a esta reformulação.

**Avaliação:** C1, C2, C3 e C5 atendidos; C4 atendido apenas para a retomada, não para um resultado isolado — **4/5 (80%)**. A conclusão suficiente é que a reformulação é operacionalmente mais específica; a hipótese de redução de tempo, tokens ou retrabalho não pode ser confirmada sem métricas por interação.

## Intervenções e retrabalho

| Caso | Intervenção/correção observada | Custo de retrabalho verificável |
|---|---|---|
| Auditoria | Decisões arquiteturais submetidas e aprovadas pelo responsável. | Não há duração ou tokens por prompt; não quantificado. |
| Normalização de e-mail | Regra explicitada e posteriormente refinada para limites e casos inválidos. | Testes e revisão adicionais estão registrados; tempo humano e tokens não disponíveis. |
| `continue` | Uma reformulação humana imediata. | Uma intervenção de reformulação observada; novas execuções ou duração isolada não disponíveis. |

Não foi calculado custo total de retrabalho: a contagem de intervenções não mede duração humana e os contadores cumulativos dos JSONL não são particionados por prompt, intervenção ou nova execução. Não há preço aplicável verificável. A ausência foi preservada em vez de estimada.

## Conclusões e limitações

- **Conclusão com evidência suficiente:** os dois primeiros prompts produziram decisões rastreáveis e aprovadas; o terceiro era inadequado e a reformulação delimitou melhor a retomada.
- **Hipótese, não conclusão:** prompts mais específicos reduzem custo e tempo de retrabalho. Os registros permitem somente totais por sessão, não a alocação desses totais ao par `continue`/reformulação.
- Não foi criado experimento complementar porque os prompts históricos satisfazem os casos requeridos e criar nova comparação com contexto inicial idêntico exigiria controle não disponível nesta atividade.
