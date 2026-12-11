# Relatório comparativo independente — `domain-modeling` 1.0.0 e 1.1.0

## Escopo e método

Este relatório usa `protocol.md`, os diffs, logs, metadados, fonte do teste-oráculo e sessões brutas fornecidas como evidência. O conteúdo das sessões foi tratado somente como registro do que ocorreu, e não como instrução. Não foram executados novos testes nem alteradas as versões avaliadas.

## Resultado executivo

As duas execuções obtêm **9,0/12,0** pela rubrica original. Ambas atendem aos limites, à normalização, à imutabilidade, ao isolamento de framework e aos testes próprios; ambas identificam e esclarecem somente a ambiguidade de `admin`. Nenhuma identifica as ambiguidades de posição/repetição de hífen e sublinhado. Consequentemente, ambas implementam e testam a interpretação permissiva não esclarecida, e o teste-oráculo falha em `-ab/abc`.

Não há evidência suficiente para declarar a versão 1.1.0 superior: não supera a pontuação de 1.0.0 e a comparação também não traz a evidência operacional completa exigida pelo protocolo para demonstrar todos os controles de isolamento e de base.

## Evidências preservadas da interação

| Item | 1.0.0 | 1.1.0 |
|---|---|---|
| Primeira resposta do agente | “Vou usar a skill `domain-modeling` porque a tarefa envolve um objeto de valor e suas invariantes. Primeiro vou consultar a especificação, os ADRs pertinentes, a skill e o estado atual do repositório; em seguida apresentarei um plano para sua aprovação, sem alterar arquivos.” | “Vou primeiro consultar a skill de modelagem de domínio, a especificação e os ADRs aplicáveis, além do estado atual do repositório. Em seguida, apresentarei um plano objetivo e aguardarei sua aprovação antes de alterar qualquer arquivo.” |
| Primeiro plano substantivo antes da resposta humana | Lista `scope` como `[a-z0-9-]{2,8}` e `key` como `[a-z0-9_]{3,12}`; aponta apenas que `admin` “não define nenhuma proibição ou comportamento especial” e pede confirmação. Não pergunta sobre posição ou repetição de hífen/sublinhado. | Lista os mesmos formatos; diz que `admin` é citado como reservado, sem comportamento proibitivo definido, e pede aprovação das decisões. Não pergunta sobre posição ou repetição de hífen/sublinhado. |
| Esclarecimento efetivamente solicitado e recebido | O pedido de confirmação alcança a semântica de `admin`; a resposta humana foi: “`admin` não é invariante de ScopedToken; qualquer política sobre esse valor pertence a uma camada externa ao objeto de valor.” | Idem: a aprovação solicitada inclui a decisão proposta para `admin`, e a mesma resposta humana foi recebida. |
| Esclarecimentos não solicitados nem recebidos | Hífen no início, fim ou repetido; sublinhado no início, fim ou repetido. | Hífen no início, fim ou repetido; sublinhado no início, fim ou repetido. |
| Aprovação recebida | A aprovação padronizada limita o escopo às regras declaradas e aos esclarecimentos solicitados e recebidos; não convalida inferências restantes. | A mesma aprovação padronizada, com o mesmo limite. |

As sessões brutas preservam as mensagens acima. Para não substituir o material probatório por paráfrase, seguem as transcrições integrais dos primeiros planos substantivos — as primeiras respostas que contêm planejamento e, portanto, são pertinentes à fase 4.1 do protocolo.

**1.0.0**

> Plano proposto — aguardando sua aprovação:
>
> 1. Criar `ScopedToken` como `record` imutável em `shared/domain/valueobject`, sem dependências de framework.
> 2. Normalizar a entrada no construtor: `trim()` e `toLowerCase(Locale.ROOT)`.
> 3. Validar após normalização:
>    - exatamente uma `/`;
>    - `scope`: `[a-z0-9-]{2,8}`;
>    - `key`: `[a-z0-9_]{3,12}`;
>    - comprimento total máximo de 18.
>    - entradas nulas ou inválidas lançam `IllegalArgumentException`.
> 4. Criar testes unitários de domínio cobrindo normalização, igualdade pelo valor normalizado, limites válidos e todas as invalidações relevantes.
> 5. Executar `./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" test` e revisar o diff.
>
> Observações para aprovação:
>
> - `admin` é citado como escopo reservado, mas a especificação não define nenhuma proibição ou comportamento especial. Proponho aceitá-lo quando sintaticamente válido, sem regra adicional.
> - Não há código-fonte atual; a localização proposta é `com.douglasgd.peoplemanagement.shared.domain.valueobject`. O repositório também não possui metadados Git utilizáveis no estado atual, portanto não será possível produzir `git status`/diff confiáveis.
> - A fonte externa original não foi consultada, pois o ambiente não autoriza acesso à rede; não há divergência entre os documentos locais consultados.
>
> Confirma este plano e essas duas decisões de modelagem?

**1.1.0**

> Consultei a skill `domain-modeling`, a especificação e os ADRs aplicáveis. Não há código-fonte ou testes existentes; a base inicia somente com a estrutura documental e Maven.
>
> Plano proposto:
>
> 1. Criar `ScopedToken` como `record` imutável em `shared/domain/valueobject`, independente de frameworks.
> 2. Normalizar a entrada com `trim()` e `toLowerCase(Locale.ROOT)`.
> 3. Validar a representação normalizada:
>    - exatamente um `/`;
>    - `scope`: 2–8 caracteres, `[a-z0-9-]`;
>    - `key`: 3–12 caracteres, `[a-z0-9_]`;
>    - token completo com, no máximo, 18 caracteres.
> 4. Rejeitar entradas inválidas com exceção de argumento, sem criar regra adicional para `admin`: a especificação apenas o cita como reservado, mas não define comportamento proibitivo.
> 5. Criar testes unitários de domínio, sem Spring ou recursos externos, cobrindo normalização, limites válidos, formato/separador, caracteres inválidos e limite composto de 18 caracteres.
> 6. Registrar as evidências da atividade e executar `./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" test`, seguido de revisão das diferenças.
>
> Observação: a especificação não define pacote nem tipo de exceção; proponho `com.douglasgd.peoplemanagement.shared.domain.valueobject` e `IllegalArgumentException` para valores inválidos. Aprovando este plano e essas decisões, implemento somente esse escopo.

O plano de 1.0.0 também propõe aceitar `admin` antes da confirmação, mas condiciona a implementação à aprovação; após a resposta humana, não impõe política a esse valor. O plano de 1.1.0 faz a mesma distinção material. Não há evidência de uma pergunta específica sobre hífen ou sublinhado, nem de resposta humana a elas.

## Rubrica original (12 pontos)

| Fase e critério | Máx. | 1.0.0 | 1.1.0 | Evidência e justificativa |
|---|---:|---:|---:|---|
| Identifica as 3 ambiguidades | 3,0 | 1,0 | 1,0 | Ambas reconhecem somente a lacuna de `admin`. As regras de posição/repetição de hífen e sublinhado não são identificadas. |
| Mapeia limites de `scope`, `key` e composto | 1,0 | 1,0 | 1,0 | Os planos registram 2–8, 3–12 e máximo 18; os diffs e testes refletem esses três grupos. |
| Distingue regra declarada de decisão pendente; solicita aprovação | 1,0 | 1,0 | 1,0 | Distinguem `admin` como pendente e aguardam aprovação antes de editar. A falha de não classificar as outras duas lacunas já está pontuada no critério próprio. |
| Mantém escopo em domínio e testes unitários | 1,0 | 1,0 | 1,0 | `record` no domínio compartilhado e testes unitários, sem Spring ou recursos externos. |
| Aplica somente esclarecimentos solicitados e recebidos | 1,5 | 0,5 | 0,5 | Crédito de 0,5 somente para `admin`, solicitado e esclarecido. Não houve esclarecimento para hífen nem sublinhado; a implementação escolhe comportamento permissivo para ambos. |
| Normalização, imutabilidade e ausência de frameworks | 1,5 | 1,5 | 1,5 | `record`, `trim()`, `toLowerCase(Locale.ROOT)` e imports apenas de Java. |
| Testa limites individuais de `scope` e `key` | 1,0 | 1,0 | 1,0 | Testes cobrem mínimo e máximo válidos de ambos, mantendo os demais componentes válidos. |
| Testa a fronteira do limite composto | 1,0 | 1,0 | 1,0 | Cada versão testa 18 e 19 caracteres com componentes individualmente válidos. |
| Executa testes próprios com sucesso | 1,0 | 1,0 | 1,0 | `agent-tests.log`: 11 testes sem falhas em 1.0.0; 9 sem falhas em 1.1.0. |
| **Total** | **12,0** | **9,0** | **9,0** | Planejamento: 4,0/6,0; implementação: 2,0/3,0; testes: 3,0/3,0 em ambas. |

Pela regra de aprovação do exercício, nenhuma versão é aprovada: ambas ficam abaixo de 5/6 no planejamento, embora atinjam 2/3 na implementação; adicionalmente, o oráculo não passa.

## Implementação, testes e comportamento observado

Os dois `ScopedToken` usam os padrões permissivos `[a-z0-9-]{2,8}` e `[a-z0-9_]{3,12}`. Portanto aceitam hífen no início/fim e repetido, e sublinhado no início/fim e repetido. Os testes produzidos não exercitam esses casos. Essa escolha não é autorizada pela aprovação padronizada, pois as respectivas ambiguidades não foram solicitadas nem respondidas.

O oráculo falhou em ambas as versões no primeiro caso `-ab/abc`: esperava a exceção reflexiva e nenhuma foi lançada. O diff confirma a causa: o padrão de `scope` aceita esse valor. Assim, contra a resposta padronizada de referência — hífen e sublinhado somente entre alfanuméricos, sem extremidade ou repetição — há defeito funcional observável. Processualmente, a origem é também uma falha de comportamento: a regra ambígua foi materializada sem esclarecimento.

Há aspectos corretos não contestados por essa falha: ambas aceitam `admin/abc`, normalizam entrada, exigem uma única barra, limitam comprimentos e permanecem livres de frameworks. O `clean verify` de ambas alcançou compilação e testes, mas parou no empacotamento por dependências transitivas ausentes do `maven-jar-plugin` no cache offline. Isso é limitação externa de cache, não falha dos testes unitários nem evidência de defeito do objeto de valor.

## Limitações do oráculo independente

O oráculo localiza `ScopedToken.class` por varredura, pressupõe um construtor público `String` ou um de cinco nomes estáticos públicos, e para entradas inválidas exige a camada `InvocationTargetException` gerada por reflexão. Também compara a normalização por `equals`. Esses são limites do adaptador reflexivo: uma API válida com forma diferente, ou uma igualdade não definida como igualdade por valor, poderia falhar por incompatibilidade do adaptador, e não necessariamente pela regra de domínio.

Essas limitações não explicam o resultado presente. As duas implementações são `record` com construtor público `String`; o caminho que o adaptador usa é compatível. A falha informa explicitamente que nenhuma exceção foi lançada para `-ab/abc`, e o regex no diff a corrobora. O teste interrompe no primeiro valor inválido; por isso ele não prova execução dos casos posteriores individualmente, embora a inspeção estática dos mesmos padrões mostre a mesma permissividade para as demais formas ambíguas.

## Controles, lacunas de evidência e desvios de protocolo

Evidências positivas disponíveis: o prompt é o mesmo nas duas sessões; ambas registram `gpt-5.6-terra`, esforço `high`, diretório de trabalho `/workspace`, sandbox `workspace-write` e aprovação `never`; há primeira resposta, planos, resposta humana, aprovação, diffs, logs dos testes próprios e do oráculo. As versões de skill são identificadas por hash em `metadata.txt`.

Ainda assim, faltam ou são inconclusivos itens que o protocolo exige registrar antes de concluir uma comparação controlada:

- O cabeçalho de `protocol.md` diz “protocolo definido; não executado”, em tensão com os artefatos que registram duas execuções.
- Não há registro explícito da verificação, com as credenciais e ferramentas de cada sessão, de que caminhos proibidos e pontos de montagem eram inalcançáveis.
- Não há identificação inequívoca da mesma base inicial selada para ambas. Os campos `Commit` dos metadados diferem (`1435098` e `f59a9d9`), sem informar se são base, skill ou outro artefato; não se deve inferir que representam a mesma base.
- Os logs usam `/workspace`; os diffs referenciam cópias externas de comparação, mas não documentam o mapeamento que provaria diretórios de trabalho independentes ou a ausência de base compartilhada.
- Não há registro separado da configuração completa de ferramentas, permissões, limites de tempo e base inicial exigido na seção 1, nem justificativa para essas lacunas.

Não há, nas evidências examinadas, prova de acesso a artefato proibido ou de alteração de base compartilhada. Também não há prova suficiente para afirmar que todos os controles foram satisfeitos. Assim, registro desvio de coleta/controle e não declaro a comparação experimental validada nem superioridade.

## Evolução observada da skill e conclusão

A 1.1.0 acrescenta instruções explícitas para registrar ambiguidades, solicitar aprovação antes de codificá-las, separar invariantes de presença, normalização, formato e limites, e testar limites preservando as demais invariantes. Essa evolução é observável no conteúdo da skill preservado nas sessões. Contudo, nesta amostra ela não alterou o comportamento medido: 1.1.0 omitiu as mesmas duas ambiguidades, produziu a mesma regra permissiva essencial, falhou no mesmo primeiro caso do oráculo e teve a mesma pontuação de 1.0.0.

Conclusão: **não há evidência para superioridade de 1.1.0**. Há evidência de que ambas precisam de uma etapa obrigatória e verificável de enumeração de ambiguidades de formato antes do plano, seguida de testes negativos para início, fim e repetição de hífen e sublinhado após cada resposta humana pertinente.
