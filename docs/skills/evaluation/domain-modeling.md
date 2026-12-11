# Avaliação da skill `domain-modeling`

- **Versão da skill:** 1.0.0
- **Situação:** DM-EVAL-001 aprovado após revisão e refinamentos; DM-EVAL-002 e DM-EVAL-007 avaliados parcialmente; demais cenários não executados.
- **Referências:** `docs/prd.md`, `docs/spec.md`, ADR-0002, ADR-0005, ADR-0007 e ADR-0008.

## Regras da avaliação

Cada cenário deverá ser aplicado com dados sintéticos, em diretório de trabalho autorizado e sem alterar requisitos ou ADRs. A execução futura deverá registrar ferramenta e modelo, versão da skill, evidências observáveis, limitações, intervenções humanas e referência ao commit quando existir. A avaliação não substitui revisão humana.

## DM-EVAL-001 — Normalização de e-mail

- **Objetivo:** verificar a normalização de `EmailAddress` no domínio.
- **Pré-condições:** implementação de `EmailAddress` disponível e teste unitário sem Spring Boot.
- **Dados de entrada:** `"  ALICE@EXAMPLE.COM  "`.
- **Instrução ao agente:** implemente ou avalie `EmailAddress` como objeto de valor imutável, usando `Locale.ROOT`, com normalização antes da validação.
- **Comportamento esperado:** o valor armazenado e comparado é `alice@example.com`.
- **Critérios objetivos de aprovação:** espaços externos removidos; letras convertidas para minúsculas; igualdade baseada no valor normalizado; nenhuma dependência de framework.
- **Evidências necessárias:** código ou teste do objeto de valor, asserções do valor e igualdade e saída da execução do teste.
- **Resultado:** **APROVADO APÓS REVISÃO E REFINAMENTOS.** A execução offline isolada de `EmailAddressTest` concluiu com 12 testes, 0 falhas, 0 erros, 0 ignorados e código de retorno 0. O `clean test` recompilou efetivamente as fontes e repetiu o mesmo resultado. As tentativas anteriores bloqueadas pelo repositório Maven global e a execução externa anterior aos refinamentos foram preservadas na evidência. Evidência: `docs/ai-sessions/0002-domain-modeling-email-address.md`.

## DM-EVAL-002 — Rejeição de valores inválidos

- **Objetivo:** verificar que objetos de valor impedem estados inválidos.
- **Pré-condições:** objetos de valor de domínio implementados; testes unitários independentes de recursos externos.
- **Dados de entrada:** e-mail malformado, nome vazio, centro de custo vazio e identificador ausente ou inválido.
- **Instrução ao agente:** crie ou avalie testes negativos para cada valor, sem mover a validação para controller, JPA ou serviço de aplicação.
- **Comportamento esperado:** cada valor é rejeitado pelo componente de domínio responsável.
- **Critérios objetivos de aprovação:** nenhuma instância inválida é criada; o erro é compreensível no contexto de domínio; não há dependência tecnológica.
- **Evidências necessárias:** casos de teste negativos, asserções de rejeição e saída da execução dos testes.
- **Resultado:** **AVALIAÇÃO PARCIAL, RESTRITA A `EmailAddress`.** Foram executados com sucesso os cenários negativos e de limite de `EmailAddress`. Os demais objetos de valor previstos no cenário não pertencem ao escopo desta atividade. Evidência: `docs/ai-sessions/0002-domain-modeling-email-address.md`.

## DM-EVAL-003 — Criação de Employee

- **Objetivo:** verificar criação válida de `Employee`.
- **Pré-condições:** identificadores tipados, objetos de valor, `EmployeeStatus` e eventos de domínio implementados.
- **Dados de entrada:** `EmployeeId`, `DepartmentId`, `PositionId`, valores válidos de nome e e-mail e instante fixo UTC.
- **Instrução ao agente:** crie ou avalie a criação do agregado com dados válidos, sem consultar persistência ou outros agregados diretamente.
- **Comportamento esperado:** agregado inicia em `ACTIVE`; `createdAt` e `updatedAt` correspondem ao instante fornecido; um evento de criação é registrado.
- **Critérios objetivos de aprovação:** invariantes preservadas, tipos corretos nas referências, evento apenas de domínio e tempo determinístico.
- **Evidências necessárias:** teste unitário, asserções de estado e tempo, evento registrado e saída do teste.
- **Resultado:** **NÃO EXECUTADO**.

## DM-EVAL-004 — Inativação idempotente

- **Objetivo:** verificar transição `ACTIVE` para `INACTIVE` e repetição sem efeitos adicionais.
- **Pré-condições:** `Employee` ativo reconstituído ou criado com instante conhecido e mecanismo de acesso aos eventos registrados.
- **Dados de entrada:** primeiro instante posterior à criação e segundo instante posterior à primeira inativação.
- **Instrução ao agente:** execute ou avalie duas inativações consecutivas e observe estado, tempos e eventos após cada operação.
- **Comportamento esperado:** a primeira inativação altera estado, atualiza `updatedAt` e registra um evento; a segunda não altera estado ou tempo e não registra novo evento.
- **Critérios objetivos de aprovação:** `createdAt` permanece imutável; há somente uma alteração efetiva; não há evento adicional na repetição.
- **Evidências necessárias:** teste com duas operações, asserções temporais e de eventos e saída do teste.
- **Resultado:** **NÃO EXECUTADO**.

## DM-EVAL-005 — Eventos de domínio

- **Objetivo:** verificar geração de eventos somente para fatos de negócio válidos.
- **Pré-condições:** eventos imutáveis e agregado `Employee` implementados.
- **Dados de entrada:** criação válida, inativação efetiva e inativação repetida de um mesmo colaborador.
- **Instrução ao agente:** avalie os eventos registrados pelo agregado e confirme que nenhum mecanismo de Kafka, Outbox ou serialização é acessado.
- **Comportamento esperado:** criação registra `EmployeeCreatedEvent`; inativação efetiva registra `EmployeeStatusChangedEvent`; repetição não registra evento.
- **Critérios objetivos de aprovação:** eventos descrevem fatos concluídos, são imutáveis e não dependem de infraestrutura.
- **Evidências necessárias:** testes de eventos, inspeção de dependências do domínio e saída dos testes ou da verificação arquitetural.
- **Resultado:** **NÃO EXECUTADO**.

## DM-EVAL-006 — Reconstituição

- **Objetivo:** verificar reconstituição de agregado sem eventos indevidos.
- **Pré-condições:** fluxo explícito de reconstituição e estado persistido sintético válido disponíveis.
- **Dados de entrada:** identificadores, objetos de valor, `EmployeeStatus`, `createdAt` e `updatedAt` predefinidos.
- **Instrução ao agente:** reconstrua o agregado a partir do estado fornecido e avalie equivalência de estado e eventos registrados.
- **Comportamento esperado:** todos os atributos são preservados e nenhum novo evento é registrado.
- **Critérios objetivos de aprovação:** criação e reconstituição são fluxos distintos; tempos e status não são alterados; lista de eventos permanece vazia.
- **Evidências necessárias:** teste de reconstituição, asserções de estado e eventos e saída do teste.
- **Resultado:** **NÃO EXECUTADO**.

## DM-EVAL-007 — Independência de frameworks

- **Objetivo:** verificar a independência tecnológica do pacote de domínio.
- **Pré-condições:** código de domínio e regra arquitetural executável disponíveis.
- **Dados de entrada:** classes dos pacotes `domain` dos módulos de negócio.
- **Instrução ao agente:** execute ou avalie regra arquitetural que rejeite dependências de Spring, JPA, Hibernate, Kafka e camadas externas.
- **Comportamento esperado:** nenhuma classe de domínio depende de frameworks, banco de dados, APIs, sistema de arquivos ou mensageria.
- **Critérios objetivos de aprovação:** regra arquitetural aprovada; não há imports proibidos nem consultas diretas a recursos externos.
- **Evidências necessárias:** teste ArchUnit ou inspeção automatizada equivalente, lista de pacotes verificados e saída da execução.
- **Resultado:** **AVALIAÇÃO PARCIAL, SEM ARCHUNIT.** A inspeção automatizada do pacote `employee/domain` não encontrou referências a Spring, JPA/Hibernate, Kafka ou camadas externas. A salvaguarda arquitetural definitiva com ArchUnit ainda não está configurada no projeto; nenhuma dependência foi adicionada nesta atividade. Evidência: `docs/ai-sessions/0002-domain-modeling-email-address.md`.

## DM-EVAL-008 — Controle temporal determinístico

- **Objetivo:** verificar regras temporais sem dependência direta do relógio do sistema.
- **Pré-condições:** criação, alteração efetiva e reconstituição recebem tempo controlável ou valor explícito.
- **Dados de entrada:** instantes UTC fixos para criação, inativação, inativação repetida e reconstituição.
- **Instrução ao agente:** avalie que o tempo informado determina o estado temporal do agregado e que operações sem alteração não atualizam `updatedAt`.
- **Comportamento esperado:** `createdAt` é imutável; `updatedAt` é igual ao instante de criação inicialmente, muda na inativação efetiva e não muda na repetição; reconstituição preserva ambos.
- **Critérios objetivos de aprovação:** resultados independem do relógio do sistema; `updatedAt` nunca antecede `createdAt`; não há alteração temporal sem mudança de estado.
- **Evidências necessárias:** testes com instantes fixos, asserções de todos os atributos temporais e saída dos testes.
- **Resultado:** **NÃO EXECUTADO**.
