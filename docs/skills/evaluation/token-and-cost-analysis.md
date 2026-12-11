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
