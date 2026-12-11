# Análise de tokens, duração e custo

## Fontes e regra de contabilização

Além de `AI_USAGE.md` e das sessões documentadas 0001–0021, foram lidos recursivamente, com permissão exclusivamente de leitura, os JSONL em `~/.codex/sessions/` e `~/.codex/archived_sessions/`. Foram encontrados 150 JSONL em `sessions` e nenhum em `archived_sessions`. A busca limitada aos termos do People Management e da avaliação de skills identificou três sessões relevantes, iniciadas em 2026-12-09 e 2026-12-10.

Os três arquivos contêm `total_token_usage` e `last_token_usage`. `total_token_usage` é cumulativo dentro de cada arquivo. Assim, esta análise usa, uma única vez, o maior `total_tokens` de cada JSONL; não soma amostras intermediárias nem `last_token_usage`. O campo `reasoning_output_tokens` é subconjunto de `output_tokens` (`last_usage_includes_reasoning: true`) e, por isso, é apresentado separadamente e não somado novamente. `cached_input_tokens` também é uma parcela informativa da entrada, não uma parcela adicional do total.

O total abaixo é o **total verificável das três sessões locais identificadas**, não uma estimativa de todo o desenvolvimento: não há registros locais anteriores a elas que possam ser associados inequivocamente ao projeto, nem particionamento por prompt, skill ou etapa.

Não há preço público verificável aplicável a `gpt-5.6-terra` nesta avaliação. Portanto, custo efetivamente cobrado e custo equivalente de API são ambos **indisponíveis**. Não foram inferidos a partir de preços de outros modelos.

## Métricas por sessão

| Sessão local (início) | Modelo / esforço | Janela registrada | Entrada | Entrada em cache | Saída | Raciocínio (subconjunto da saída) | Total cumulativo final |
|---|---|---:|---:|---:|---:|---:|---:|
| 2026-12-09 18:08:42 UTC | `gpt-5.6-terra` / `high` | 5h07m24s | 3.460.995 | 3.302.912 | 36.358 | 13.317 | 3.497.353 |
| 2026-12-09 23:50:08 UTC | `gpt-5.6-terra` / `high` | 13h14m06s | 6.712.986 | 6.503.936 | 58.616 | 18.994 | 6.771.602 |
| 2026-12-10 15:10:23 UTC | `gpt-5.6-terra` / `high` | 27h52m41s | 55.254.540 | 53.491.456 | 324.739 | 104.838 | 55.579.279 |
| **Total verificável das sessões identificadas** | — | **46h14m11s** | **65.428.521** | **63.298.304** | **419.713** | **137.149** | **65.848.234** |

As janelas são a diferença entre o primeiro e o último registro de cada JSONL e incluem intervalos sem atividade observável. Elas **não** medem tempo de processamento da IA, tempo de intervenção humana nem tempo efetivo de desenvolvimento. Os JSONL tampouco permitem apurar custo por execução ou atribuir tokens a uma solicitação isolada.

Os totais de tokens e as janelas desta tabela foram capturados antes da reanálise temporal abaixo. Como a terceira sessão ainda estava aberta, o último timestamp do recorte temporal é posterior e sua janela é maior; os totais de tokens não foram recalculados nesta atividade.

O aproveitamento observado do cache de entrada é **96,74%** (`63.298.304 / 65.428.521`). Esse indicador descreve somente a proporção de tokens de entrada marcada como cache pelos registros disponíveis. Ele não comprova isoladamente economia financeira, eficiência da IA ou eficiência decorrente das skills: preços aplicáveis, política de cobrança e a alocação por atividade não estão disponíveis.

## Cobertura e limites das métricas

| Campo | Desenvolvimento original | Experimentos complementares |
|---|---|---|
| Modelo | `gpt-5.6-terra` nas três sessões locais identificadas. | Não executados. |
| Esforço de raciocínio | `high` nas três sessões locais identificadas. | Não executados. |
| Tokens de entrada / cache / saída / raciocínio / total | Disponíveis somente como totais cumulativos por uma das três sessões acima. | Não aplicável. |
| Consumo total do projeto | Indisponível: 65.848.234 é somente o subtotal verificável das sessões locais identificadas. | Não aplicável. |
| Tempo de processamento da IA | Indisponível. | Não aplicável. |
| Tempo de intervenção humana | Indisponível. | Não aplicável. |
| Tempo total efetivo de desenvolvimento | Indisponível; a janela de JSONL não distingue espera, intervenção humana e processamento. | Não aplicável. |
| Custo efetivamente cobrado | Indisponível. | Não aplicável. |
| Custo equivalente estimado | Indisponível: não há preço público verificável aplicável. | Não aplicável. |

Os registros de `domain-modeling` 1.0.0 e 1.1.0 não estão isolados em sessões próprias nem possuem marcadores que permitam atribuir deltas de tokens a cada versão. Logo, não há dados suficientes para comparação quantitativa entre as versões. A comparação qualitativa permanece em [skill-evolution.md](skill-evolution.md).

## Estimativa de atividade e inatividade

### Metodologia e premissas

Esta estimativa usa um recorte dos mesmos três JSONL, encerrado no último evento observado da terceira sessão em `2026-12-11T19:28:40Z`. Não é uma medição exata de horas trabalhadas por pessoa, de processamento da IA ou de duração faturável.

1. O tempo total de cada sessão é o intervalo entre seu primeiro e último timestamp registrado.
2. Os intervalos de processamento comprovado são delimitados pelos eventos `task_started` e pelo respectivo `task_complete` ou `turn_aborted`. Esses intervalos incluem as mensagens, respostas, chamadas de ferramentas e resultados registrados dentro da tarefa.
3. Uma tarefa sem evento terminal é encerrada no início da tarefa seguinte; somente a última tarefa ainda aberta é limitada ao último evento disponível no recorte. Assim, uma tarefa interrompida não mantém toda a sessão artificialmente ativa.
4. Intervalos sobrepostos de tarefas são unidos antes do cálculo. Não houve sobreposição entre as três janelas de sessão; o consolidado é a soma dos três resultados já desduplicados, sem incluir os intervalos entre uma sessão e outra.
5. Entre dois intervalos comprovados, uma lacuna estritamente maior que o limite do cenário é descontada integralmente como inatividade estimada. Lacunas iguais ou menores permanecem no tempo ativo estimado. Todo intervalo de tarefa registrado é preservado, mesmo se superar o limite de inatividade.

Há 9, 14 e 31 inícios de tarefa nas sessões 1, 2 e 3, respectivamente; 30 tarefas da terceira sessão têm término explícito (incluindo uma abortada) e uma foi limitada pelo último evento do recorte. Esse critério preserva, por exemplo, tarefas registradas por muitas horas na segunda sessão, sem assumir que esse tempo equivalha a trabalho humano contínuo.

### Limite de inatividade: 5 minutos

| Sessão (início UTC) | Tempo total decorrido | Inatividade estimada | Tempo ativo estimado | Inatividade |
|---|---:|---:|---:|---:|
| 1 — 2026-12-09 18:08:42 | 05h07m24s | 04h43m18s | 00h24m06s | 92,16% |
| 2 — 2026-12-09 23:50:08 | 13h14m06s | 02h48m04s | 10h26m02s | 21,16% |
| 3 — 2026-12-10 15:10:23 | 28h18m17s | 24h10m46s | 04h07m31s | 85,42% |
| **Consolidado** | **46h39m47s** | **31h42m08s** | **14h57m39s** | **67,94%** |

### Limite de inatividade: 10 minutos

| Sessão (início UTC) | Tempo total decorrido | Inatividade estimada | Tempo ativo estimado | Inatividade |
|---|---:|---:|---:|---:|
| 1 — 2026-12-09 18:08:42 | 05h07m24s | 04h33m46s | 00h33m38s | 89,05% |
| 2 — 2026-12-09 23:50:08 | 13h14m06s | 02h42m29s | 10h31m37s | 20,46% |
| 3 — 2026-12-10 15:10:23 | 28h18m17s | 23h22m28s | 04h55m49s | 82,58% |
| **Consolidado** | **46h39m47s** | **30h38m43s** | **16h01m04s** | **65,67%** |

### Limite de inatividade: 15 minutos

| Sessão (início UTC) | Tempo total decorrido | Inatividade estimada | Tempo ativo estimado | Inatividade |
|---|---:|---:|---:|---:|
| 1 — 2026-12-09 18:08:42 | 05h07m24s | 04h33m46s | 00h33m38s | 89,05% |
| 2 — 2026-12-09 23:50:08 | 13h14m06s | 02h42m29s | 10h31m37s | 20,46% |
| 3 — 2026-12-10 15:10:23 | 28h18m17s | 23h22m28s | 04h55m49s | 82,58% |
| **Consolidado** | **46h39m47s** | **30h38m43s** | **16h01m04s** | **65,67%** |

Os limites de 10 e 15 minutos produzem o mesmo resultado porque nenhuma lacuna adicional ficou entre esses dois valores. A variação entre cenários demonstra sensibilidade ao limiar escolhido; ela não valida produtividade, esforço humano, qualidade das skills ou custo.

### Limitações

- Eventos de tarefa provam o ciclo observado pelo orquestrador, mas não distinguem com precisão processamento da IA, espera por ferramenta, leitura humana ou ausência humana.
- A terceira sessão estava ativa no momento do recorte; novos eventos posteriores alterariam suas durações estimadas.
- O método não atribui atividade a uma skill, prompt, requisito ou pessoa e não usa essas estimativas para precificar consumo.

## Esforço humano e processamento da IA: separação possível

### Método

Foi feito um segundo recorte dos três JSONL, encerrado no último `task_complete` ou `turn_aborted` disponível da terceira sessão em `2026-12-11T19:42:43Z`. Cada ciclo terminal foi formado por `task_started` até seu evento terminal correspondente; ciclos sobrepostos foram unidos antes de somar a duração. O recorte contém 9, 14 e 33 ciclos terminais nas sessões 1, 2 e 3, respectivamente, ou 56 no total.

Os ciclos incluem os eventos de mensagens, respostas, chamadas de ferramentas e resultados associados a uma tarefa. Sua soma é uma medida observável do **ciclo de tarefa da IA/orquestrador**, não uma medição pura da inferência do modelo: o registro não separa geração, raciocínio, execução/espera de ferramentas e bloqueios. Os intervalos entre ciclos registram chegada de novos prompts, aprovações ou intervenções, mas não a duração da leitura, decisão ou redação humana.

| Sessão | Ciclo de tarefa IA/orquestrador | Janela entre primeiro início e último término | Lacunas até 5 min | Lacunas até 10/15 min |
|---|---:|---:|---:|---:|
| 1 | 00h20m17s | 05h07m24s | 00h03m49s | 00h13m21s |
| 2 | 10h08m48s | 13h14m06s | 00h17m14s | 00h22m49s |
| 3 | 03h50m05s | 28h32m20s | 00h24m26s | 01h19m47s |
| **Consolidado** | **14h19m10s** | **46h53m50s** | **00h45m29s** | **01h55m57s** |

As duas últimas colunas representam somente lacunas curtas entre ciclos, isto é, tempo potencial de transição ou interação. Elas não são atribuídas a esforço humano porque também podem conter latência do produto, leitura do agente, preparação de contexto ou espera técnica.

### Estimativas sustentadas pelos registros

| Dimensão | Mínima | Provável | Máxima / limite observável | Conclusão correta |
|---|---:|---:|---:|---|
| Esforço humano ativo | Não quantificável | Não quantificável | Não quantificável | Mensagens, aprovações e intervenções comprovam participação humana, mas não medem duração de análise, redação, revisão ou decisões. O limite inferior temporal observável é instantâneo; não deve ser convertido em zero hora trabalhada. |
| Processamento puro do modelo | Não quantificável | Não quantificável | Não quantificável | Os JSONL não distinguem tempo de inferência de ferramentas, espera, agendamento ou outros componentes do orquestrador. |
| Ciclo de tarefa IA/orquestrador | 14h19m10s observado | Não há estimativa probabilística | 14h19m10s no recorte | É a soma desduplicada dos ciclos terminais registrados. Não deve ser rotulada como tempo exclusivo de processamento do modelo. |
| Lacunas curtas entre ciclos | 00h45m29s (limite de 5 min) | Não há base para escolher um cenário como mais provável | 01h55m57s (limites de 10/15 min) | É somente uma faixa de tempo de transição potencial; não é estimativa de esforço humano. |

Não há uma estimativa numérica mínima, provável e máxima defensável para horas humanas ou processamento puro do modelo. Apresentar a faixa de 45m29s a 1h55m57s como trabalho humano, ou 14h19m10s como inferência de IA, fabricaria precisão que os dados não oferecem.

### Atividades humanas externas ao Codex

Os registros contêm declarações humanas de validações realizadas fora do Codex, mas não seu tempo de preparação, acompanhamento, análise ou correção. Durações de comandos relatadas são duração de ferramentas, não esforço humano: por exemplo, `clean verify` final em 1min54s (107 testes), validação de 9 integrações em 1min23s e validações históricas de domínio, aplicação e persistência. A validação manual Docker Compose e a execução bem-sucedida do CI GitHub comprovam atividades externas, mas não registram uma duração total atribuível ao responsável. Esses tempos foram excluídos das estimativas acima para evitar dupla contagem e atribuição indevida.

## Autoria declarada, responsabilidade e validação

Segundo estimativa declarada pelo responsável pelo projeto, **100% do código da aplicação foi produzido por inteligência artificial**. Esse percentual é uma declaração sobre o processo de geração; não foi obtido por ferramenta de proveniência, análise de autoria por linha ou outro mecanismo automatizado.

A delegação de geração não transferiu responsabilidade técnica. O responsável definiu ou aprovou requisitos, regras de negócio, arquitetura e critérios de aceitação; leu, auditou, revisou e validou o código gerado. As evidências históricas registram intervenções humanas para identificar problemas, corrigir decisões técnicas e orientar a implementação. Nenhum resultado foi considerado correto unicamente por sua origem em IA.

As validações documentadas incluem testes unitários, arquiteturais, HTTP/funcionais e de integração. A verificação externa final de 2026-12-11 registrou `BUILD SUCCESS` em 1min54s, 97 testes Surefire e 10 Failsafe aprovados (107 no total), sem falhas, erros ou ignorados; metas JaCoCo atingidas; zero violações bloqueantes Checkstyle; e zero ocorrências SpotBugs. A validação manual em Docker Compose confirmou Actuator `UP`; os seis endpoints obrigatórios com HTTP 201, 200 e 204 conforme a operação; exclusão lógica e `updatedAt`; PostgreSQL e Kafka; `departments_log` com 1 registro, `positions_log` com 1, `employees_log` com 2, `employee_events` com 2 e `employee_events_log` com 2; além de Outbox com 8 eventos `PUBLISHED` sem pendências. JaCoCo, Checkstyle e SpotBugs foram usados como verificações automatizadas de cobertura e qualidade. O responsável também declarou que a integração contínua no GitHub foi executada com sucesso; métricas específicas dessa execução não estão disponíveis nestes registros.

## Tempos observados que não representam duração de sessão

| Evidência | Tempo | Interpretação correta |
|---|---:|---|
| Validação externa de domínio | 56,403 s | Tempo de `clean verify`, não da IA nem da intervenção humana. |
| Validação externa de aplicação | 41,671 s | Tempo de `clean verify`, não da IA nem da intervenção humana. |
| Validação externa de persistência | 50,920 s | Tempo de `clean verify`, não da IA nem da intervenção humana. |
| Validação externa de infraestrutura | 1min54s | Tempo de `clean verify`, não da IA nem da intervenção humana. |
| Teste dedicado RF-010 | 9,748 s | Tempo do comando Maven direcionado, não da IA nem da intervenção humana. |

## Intervenções e correções observáveis

`AI_USAGE.md` registra oito intervenções históricas iniciais e intervenções posteriores específicas de revisão, serialização, injeção Jackson, mensageria e qualidade. Esses registros não formam uma medida comparável por prompt: algumas intervenções refinam requisito, outras corrigem implementação e outras tratam limitações de sandbox. Os totais por sessão não permitem distribuir tokens entre essas intervenções; por isso, não se convertem categorias ou contagens em custo ou duração.

## Conclusão

Há evidência suficiente para reportar o subtotal de tokens acima, o modelo e o nível de esforço das três sessões identificadas, sem dupla contagem. Não há evidência suficiente para determinar o consumo completo do projeto, duração da IA, duração humana, custo, eficiência por prompt ou comparação quantitativa entre skills e versões.
