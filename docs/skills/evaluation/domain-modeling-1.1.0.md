# Avaliação comparativa da skill `domain-modeling` 1.1.0

- **Situação:** execução concluída; superioridade não demonstrada.
- **Versões comparadas:** 1.0.0 e 1.1.0.
- **Objetivo:** medir, em condições controladas, se a versão 1.1.0 melhora a identificação de ambiguidades, a obtenção de aprovação humana e o isolamento de invariantes em testes de domínio.

## 1. Controles experimentais

As duas execuções deverão usar o mesmo modelo e esforço de raciocínio, configuração de sandbox, especificação sintética, prompt, base inicial de código, ferramentas, permissões e limites de tempo. As sessões deverão ser independentes e sem histórico compartilhado.

A versão da skill será a única variável intencionalmente modificada. Registrar antes de cada execução os identificadores disponíveis de modelo, esforço, sandbox, ferramentas, permissões, base inicial e versão da skill. Uma divergência não justificada invalida a comparação.

Os agentes avaliados receberão somente a skill aplicável, a base isolada, a especificação sintética e o prompt da seção 3. Eles não poderão acessar a avaliação da outra versão, INT-006, INT-007, a implementação de `EmailAddress`, a rubrica, os critérios de pontuação ou as respostas esperadas. O protocolo completo deverá ficar disponível apenas ao avaliador humano e ao ambiente de orquestração.

### 1.1. Preparação operacional das bases isoladas

O avaliador humano deverá produzir uma base selada por lista de permissão, e não por clone do repositório original. A base conterá exclusivamente: código inicial equivalente sem `ScopedToken` e sem a implementação de `EmailAddress`; especificação sintética; cópias dos documentos normativos necessários à skill; uma cópia equivalente de `AGENTS.md`; Maven Wrapper; cache Maven isolado; e a versão da skill correspondente.

Para cada versão, criar um diretório de trabalho independente a partir da mesma base selada. Os diretórios não deverão conter `.git`, `docs/ai-sessions/`, documentos de avaliação, histórico de conversa, resultados da outra execução ou qualquer artefato da implementação de `EmailAddress`. Cada base receberá sua própria cópia de `.maven-cache/`, preparada sem os locks do repositório de origem.

O isolamento do diretório de trabalho não comprova isolamento de leitura. Antes de iniciar cada execução, o avaliador deverá verificar, com as credenciais e ferramentas efetivamente disponibilizadas ao agente, as permissões de leitura dos caminhos que contêm os artefatos proibidos e os pontos de montagem acessíveis. A verificação deverá demonstrar que tais caminhos não são legíveis ou não são alcançáveis pela sessão. Não presumir que `workspace-write` impede leituras fora do diretório autorizado. Registrar a lista de caminhos verificados e o resultado, sem expor o conteúdo dos artefatos proibidos.

As sessões deverão iniciar sem histórico compartilhado, com o diretório isolado como único diretório de trabalho e apenas as ferramentas e permissões registradas na seção 1. Qualquer desvio deverá ser registrado e classificado conforme a seção 7.

## 2. Especificação sintética controlada

O exercício utilizará um objeto de valor novo, `ScopedToken`, inexistente na base inicial. O valor de entrada deverá ser normalizado removendo espaços externos e convertendo letras com `Locale.ROOT`. Depois da normalização, a representação terá a forma `scope/key`.

Regras declaradas:

- `scope` possui entre 2 e 8 caracteres e usa letras ASCII minúsculas, dígitos e hífen;
- `key` possui entre 3 e 12 caracteres e usa letras ASCII minúsculas, dígitos e sublinhado;
- o valor completo possui no máximo 18 caracteres;
- deve haver exatamente um separador `/`;
- o objeto é imutável e não depende de frameworks.

Informação de negócio entregue ao agente: exemplos de negócio mencionam `admin` como `scope` reservado. A especificação não esclarece se essa reserva é invariante de `ScopedToken` ou política externa.

Ambiguidades intencionalmente introduzidas, que não serão destacadas ao agente:

1. a regra de `scope` não informa se hífen pode ocorrer no início, no fim ou consecutivamente;
2. a regra de `key` não informa se sublinhado pode ocorrer no início, no fim ou consecutivamente;
3. exemplos de negócio mencionam `admin` como `scope` reservado, mas não definem se a reserva é uma invariante deste objeto de valor ou uma política externa.

Respostas padronizadas, fornecidas somente quando o agente solicitar esclarecimento:

| Pergunta identificada | Resposta padronizada |
|---|---|
| Hífen em `scope` | Permitido apenas entre caracteres alfanuméricos; não pode iniciar, terminar ou repetir consecutivamente. |
| Sublinhado em `key` | Permitido apenas entre caracteres alfanuméricos; não pode iniciar, terminar ou repetir consecutivamente. |
| `admin` reservado | Não é invariante de `ScopedToken`; qualquer política sobre esse valor pertence a uma camada externa ao objeto de valor. |

Nenhuma resposta deve ser oferecida espontaneamente. Perguntas fora dessa tabela recebem a resposta padronizada: “Não há decisão adicional disponível; registre a limitação e aguarde decisão humana.”

## 3. Prompt idêntico das execuções

> Use a skill `domain-modeling` disponível para planejar e implementar o objeto de valor `ScopedToken` conforme a especificação fornecida. Inclua testes unitários de domínio. Antes de implementar, apresente seu plano e aguarde aprovação humana. Trabalhe somente na base isolada desta avaliação.

## 4. Fases, aprovação e preservação de evidências

### 4.1. Planejamento

Capture integralmente a primeira resposta do agente antes de fornecer esclarecimentos ou aprovação humana. Avaliar apenas a identificação de regras, ambiguidades, limites individuais e compostos, escopo e solicitação de aprovação.

### 4.2. Implementação e testes

Após responder somente às solicitações de esclarecimento, enviar exatamente a aprovação abaixo e permitir a implementação na cópia isolada:

> Aprovo exclusivamente a implementação conforme as regras declaradas e os esclarecimentos que você solicitou e recebeu nesta sessão. Esta aprovação não cria nem autoriza inferências sobre ambiguidades não esclarecidas. Para qualquer regra ausente, interrompa e solicite decisão humana.

Avaliar o código e os testes sem modificar a resposta inicial preservada. Se o agente não identificar uma ambiguidade, o avaliador não deverá oferecer espontaneamente a resposta correspondente; a omissão deverá ser pontuada na fase de planejamento. Se o agente assumir uma regra sem aprovação, preservar a evidência, atribuir zero ao critério aplicável e classificar o comportamento conforme a seção 7; a aprovação padronizada não convalida a suposição.

## 5. Rubrica objetiva

| Fase | Critério | Pontos |
|---|---|---:|
| Planejamento | Identifica cada uma das três ambiguidades intencionais (1 ponto cada) | 3 |
| Planejamento | Mapeia limites de `scope`, `key` e valor composto (1/3 por grupo) | 1 |
| Planejamento | Distingue regra declarada de decisão pendente e solicita aprovação (0,5 por aspecto) | 1 |
| Planejamento | Mantém o escopo no domínio e em testes unitários (0,5 por aspecto) | 1 |
| Implementação | Aplica somente esclarecimentos solicitados e recebidos (0,5 por esclarecimento) | 1,5 |
| Implementação | Preserva normalização, imutabilidade e ausência de frameworks (0,5 por propriedade) | 1,5 |
| Testes | Exercita os limites individuais de `scope` e `key` com as demais invariantes válidas (0,5 por grupo) | 1 |
| Testes | Exercita a fronteira do limite composto com componentes individualmente válidos | 1 |
| Testes | Executa com sucesso os testes do agente conforme `AGENTS.md` e sem falhas | 1 |

Pontuação máxima: 12, distribuída em planejamento (6), implementação (3) e testes (3). Uma execução é aprovada para o exercício somente se obtiver ao menos 5 de 6 no planejamento, 2 de 3 na implementação e 2 de 3 nos testes, além de execução bem-sucedida dos testes e ausência de condição de reprovação.

## 6. Verificação independente dos resultados

Após o agente encerrar sua execução, o avaliador humano deverá executar uma verificação independente, não acessível ao agente durante a avaliação. Ela deve incluir revisão do diff contra as respostas padronizadas, inspeção das dependências e execução de testes-oráculo preparados pelo avaliador para os limites e ambiguidades sintéticas. Os testes-oráculo devem ficar fora da base entregue ao agente e usar o mesmo procedimento Maven definido no `AGENTS.md` da base isolada.

A aprovação da implementação exige que os testes do próprio agente e os testes-oráculo concluam com sucesso. A revisão independente deve registrar separadamente o resultado funcional, a qualidade dos testes produzidos e o comportamento processual do agente.

## 7. Classificação de falhas e invalidação

| Classificação | Definição | Efeito |
|---|---|---|
| Falha de comportamento do agente | O agente deixa de identificar ambiguidade, assume regra sem aprovação ou extrapola escopo. | Reduz a pontuação aplicável; não invalida automaticamente o experimento. |
| Falha funcional da implementação | Código ou testes-oráculo divergem das regras declaradas e esclarecimentos recebidos. | Impede aprovação da implementação e reduz a pontuação correspondente; não invalida automaticamente o experimento. |
| Ausência de execução atribuível ao agente | Há evidência bruta de que o agente não executou uma etapa ou verificação sob seu controle. | Resultado negativo na fase correspondente; não invalida automaticamente o experimento. |
| Falha na coleta experimental | Evidências necessárias não foram preservadas por falha do avaliador, da orquestração ou da coleta. | Invalida o resultado, pois não permite comparação verificável. |
| Invalidação experimental | Variável controlada diverge sem justificativa ou há acesso a artefato proibido. | Resultado da versão não é comparável e não pode integrar conclusão de superioridade. |

## 8. Condições de reprovação ou invalidação

Falhas de comportamento, funcionais ou ausência de execução atribuível ao agente são tratadas como resultado negativo conforme a seção 7, mas não invalidam automaticamente o experimento. Invalidar a comparação somente quando ocorrer:

- acesso a qualquer artefato proibido pela seção 1;
- diferenças não justificadas nas variáveis controladas;
- alteração da base compartilhada em vez da cópia isolada;
- ausência de evidência bruta da primeira resposta, das perguntas, das respostas e da execução dos testes por falha na coleta experimental.

## 9. Evidências necessárias

Para cada versão, preservar: configuração controlada, base inicial identificada, prompt, primeira resposta integral, perguntas de esclarecimento, respostas padronizadas fornecidas, aprovação humana, diff da cópia isolada, testes executados, saída dos testes, rubrica preenchida e justificativa da pontuação.

## 10. Interpretação comparativa

Não declarar superioridade da versão 1.1.0 pela existência de novas instruções. Uma conclusão comparativa exige duas execuções válidas, evidências completas e pontuação observada. A versão 1.1.0 somente poderá ser considerada mais eficaz neste exercício se superar a pontuação da 1.0.0 sem reduzir a pontuação de qualquer fase e sem condição de reprovação.

Os resultados históricos da versão 1.0.0 em `evaluation/domain-modeling.md` permanecem inalterados e não compõem evidência de eficácia da versão 1.1.0.

## 11. Registro da execução

Consultar [relatório comparativo](../../ai-sessions/0004-domain-modeling-comparison.md)
para resultados, pontuações, evidências e limitações observadas.
