# Avaliação complementar da utilização de IA

- **Data:** 2026-12-11
- **Objetivo:** consolidar prompts históricos, métricas disponíveis e evolução das oito skills.
- **Skills consideradas:** `domain-modeling`, `application-use-case`, `persistence-and-migrations`, `messaging-and-outbox`, `audit-history`, `rest-api`, `automated-testing` e `engineering-review`.

## Fontes

Foram examinados `AGENTS.md`, `AI_USAGE.md`, PRD, especificação, ADRs, sessões 0001–0021, avaliações existentes e as oito instruções em `.agents/skills/`.

Foi solicitada e utilizada somente leitura fora do workspace para verificar a disponibilidade de métricas locais do Codex. O índice de sessão expôs apenas `id`, `thread_name` e `updated_at`; `sqlite3` não está instalado. Em complemento, a leitura recursiva de `~/.codex/sessions/` e `~/.codex/archived_sessions/` encontrou 150 JSONL no primeiro diretório e nenhum no segundo. A busca limitada aos registros do People Management e da avaliação de skills identificou três JSONL relevantes, todos com `total_token_usage` cumulativo. Não foram lidos arquivos de autenticação, instaladas ferramentas, criados ambientes, modificados arquivos da aplicação ou executados testes.

## Resultado

Os três relatórios em `docs/skills/evaluation/` registram dois prompts históricos satisfatórios, um prompt inadequado com reformulação histórica e a comparação consolidada da skill de domínio. A consolidação dos maiores contadores cumulativos de cada JSONL, sem somar amostras intermediárias ou raciocínio novamente, resultou no subtotal verificável de 65.848.234 tokens (65.428.521 de entrada, dos quais 63.298.304 em cache, e 419.713 de saída; 137.149 de raciocínio já incluídos na saída). Os três registros indicam `gpt-5.6-terra` com esforço `high`. Nenhum experimento complementar foi executado porque as evidências históricas disponíveis atendem aos cenários qualitativos requeridos.

## Limitações

Os contadores não são particionados por prompt, skill, versão ou intervenção, e os três JSONL não comprovam cobertura integral do desenvolvimento. Preço público aplicável, custo cobrado, tempo de processamento da IA, tempo humano e percentual de código produzido pela IA continuam indisponíveis. Nenhuma conclusão quantitativa de eficiência foi produzida.
