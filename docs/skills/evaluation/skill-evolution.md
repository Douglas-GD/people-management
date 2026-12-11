# Evolução baseada em evidências das skills

## Método

Esta análise reúne uso real, intervenções e correções registrados em `AI_USAGE.md` e sessões 0002–0021. Ela distingue melhoria observada, melhoria proposta e hipótese. Nenhuma skill é considerada superior apenas por ter versão mais recente.

## `domain-modeling` 1.0.0 e 1.1.0

| Aspecto | 1.0.0 | 1.1.0 | Conclusão |
|---|---|---|---|
| Avaliação comparativa `ScopedToken` | 9/12; omitiu duas ambiguidades de formato; falhou no oráculo. | 9/12; omitiu as mesmas ambiguidades; falhou no mesmo oráculo. | Não há evidência de superioridade da 1.1.0. |
| Uso em requisitos reais | `EmailAddress` precisou de refinamento humano antes da implementação. | Camada completa de domínio foi implementada após três decisões de modelagem humanas aprovadas. | As evidências não controlam modelo, contexto, escopo ou base inicial; não permitem comparação quantitativa. |
| Melhoria incorporada | Não separava explicitamente todos os limites e ambiguidades. | Passou a exigir enumeração de ambiguidades, aprovação humana e testes de limites isolados. | A melhoria está no texto da skill, mas sua eficácia não foi demonstrada no experimento comparativo. |

As evidências da comparação estão em `evaluation/domain-modeling-1.1.0.md` e na sessão 0004. A conclusão consolidada é: **evolução justificada por falhas reais, superioridade não demonstrada**.

## Demais skills

| Skill | Evidência real | Melhoria justificável | Estado da conclusão |
|---|---|---|---|
| `application-use-case` | Sessões 0009–0010 corrigiram desempate de ordenação, referências de cargo e fronteira transacional. | Incluir checklist explícito de desempate, distinção 404/422/409 e ausência de efeitos em operações idempotentes. | Proposta; não aplicada nesta atividade. |
| `persistence-and-migrations` | Sessões 0011–0014 corrigiram binding temporal, JSON da Outbox e compatibilidade Jackson. | Exigir verificação prévia de binding JDBC temporal, envelope por serializador tipado e tipo real do bean de serialização da plataforma. | Proposta; não aplicada nesta atividade. |
| `messaging-and-outbox` | Sessão 0015 corrigiu contagens de eventos de auditoria, DLT de testes, confirmação e bloqueio de metadados Kafka. | Acrescentar checklist de separação entre tópicos de negócio/auditoria, DLT declarados no ambiente de teste e logs sem payload. | Proposta; não aplicada nesta atividade. |
| `audit-history` | Sessão 0015 preservou snapshots pós-flush e idempotência; validação Compose confirmou as tabelas históricas. | Manter a exigência de snapshot sem consulta posterior e acrescentar inspeção de contagem por operação efetiva. | Hipótese de melhoria; a skill já cobre a garantia central. |
| `rest-api` | Sessão 0016 implementou aliases, Problem Details, correlação e OpenAPI; validação Compose confirmou seis endpoints. | Nenhuma deficiência concreta da skill foi isolada. | Sem alteração proposta. |
| `automated-testing` | Testes e revisões detectaram lacunas de eventos, arquitetura, serialização, separação Surefire/Failsafe e RF-010. | Acrescentar verificação explícita de que teste de contexto com Testcontainers seja classificado no Failsafe e que logs não exponham payload. | Proposta; não aplicada nesta atividade. |
| `engineering-review` | Revisões encontraram eventos inválidos, lacunas arquiteturais e incompatibilidade Jackson. | Incluir conferência explícita de configuração de injeção real e de separação de testes. | Proposta; não aplicada nesta atividade. |

## Comparações quantitativas possíveis

Os JSONL locais fornecem totais cumulativos por sessão, mas não por skill, versão, prompt ou intervenção. Em especial, os ensaios de `domain-modeling` 1.0.0 e 1.1.0 não possuem sessões próprias ou marcadores que permitam calcular deltas comparáveis. As contagens de testes e tempos de builds registrados são resultados de ferramentas e não podem ser usados como proxies de eficiência de uma skill. Portanto, não há comparação quantitativa válida de consumo, tempo, intervenção ou retrabalho entre as skills ou versões; os totais disponíveis e a metodologia estão em [token-and-cost-analysis.md](token-and-cost-analysis.md).

## Conclusões

- **Com evidência suficiente:** as oito skills foram usadas em requisitos reais; falhas observadas produziram correções concretas; a comparação de `domain-modeling` não demonstra superioridade da 1.1.0.
- **Autoria declarada pelo responsável:** 100% do código da aplicação foi produzido por IA, sem medição automatizada de autoria. A responsabilidade humana permaneceu sobre decisões, revisão, validação e intervenções corretivas; essa declaração não transforma a saída das skills em evidência autônoma de correção.
- **Hipóteses:** os checklists propostos podem reduzir intervenções futuras. Exigem nova avaliação controlada antes de qualquer conclusão de eficácia.
