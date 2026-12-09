# Diário de engenharia com agentes

- **Projeto:** People Management
- **Responsável:** Douglas Deschamps
- **Início:** 2026-12-08
- **Status:** Em desenvolvimento

Este documento registra a utilização de inteligência artificial durante o planejamento, desenvolvimento, verificação e evolução do projeto.

Os registros deverão representar acontecimentos reais, distinguindo propostas dos agentes, decisões humanas, resultados verificados e estimativas.

## 1. Setup

### 1.1. Ambiente de desenvolvimento

| Componente | Configuração |
|---|---|
| Sistema operacional | Debian 13 |
| IDE | IntelliJ IDEA |
| Java | OpenJDK 21 |
| Framework | Spring Boot 4.1.3 |
| Gerenciamento de dependências | Maven Wrapper |
| Controle de versão | Git |
| Branch principal | main |

### 1.2. Ferramentas de inteligência artificial

| Ferramenta | Finalidade | Situação |
|---|---|---|
| ChatGPT | Planejamento, arquitetura, especificação, aprendizado e revisão técnica | Em utilização |
| Codex CLI | Implementação, testes e manutenção do código | Em utilização: validação retrospectiva do ambiente com agente livre (Codex CLI 0.175.0, modelo gpt-5.6-terra e esforço high) |

As versões e os modelos efetivamente utilizados pelo Codex são registrados durante a configuração e execução das atividades. A validação retrospectiva do ambiente está documentada em `docs/ai-sessions/0001-codex-environment-validation.md`.

### 1.3. Estratégia de configuração

A utilização dos agentes será orientada pelos seguintes artefatos:

- PRD.
- Especificação técnica.
- Registros de decisões arquiteturais.
- AGENTS.md.
- Skills especializadas.
- Testes automatizados.
- Salvaguardas arquiteturais.
- Configurações de segurança e permissões.

A estratégia está documentada no ADR-0008.

### 1.4. Motivação

O ChatGPT foi utilizado inicialmente para apoiar a interpretação do desafio, a avaliação das alternativas arquiteturais e a elaboração dos documentos técnicos.

O Codex foi escolhido como ferramenta prevista para a implementação por possibilitar a interação direta com os arquivos do projeto e a execução de verificações no ambiente de desenvolvimento.

Até a conclusão do planejamento inicial, as skills ainda não haviam sido implementadas ou utilizadas.

## 2. Divisão do trabalho

### 2.1. Planejamento inicial

| Parte | Responsabilidade | Por quê |
|---|---|---|
| Interpretação do desafio | Humano e agente livre | Identificar requisitos e critérios de avaliação |
| Escolha do nome do projeto | Humano e agente livre | Avaliar alternativas de nomenclatura |
| Preparação do ambiente | Humano, orientado pelo agente | Garantir conhecimento e controle do ambiente |
| Criação do projeto Spring Boot | Humano, orientado pelo agente | Selecionar tecnologias conscientemente |
| Inicialização do Git | Humano | Preservar o controle do versionamento |
| Elaboração do PRD | Humano e agente livre | Consolidar requisitos e regras de negócio |
| Requisitos adicionais de auditoria | Humano | Estabelecer uma necessidade complementar de rastreabilidade |
| Normalização dos endereços de e-mail | Humano | Garantir consistência e unicidade |
| Elaboração dos ADRs | Humano e agente livre | Avaliar e documentar alternativas arquiteturais |
| Aprovação dos ADRs | Humano | Preservar a responsabilidade pelas decisões |
| Elaboração da especificação técnica | Humano e agente livre | Consolidar as decisões aprovadas |
| Estratégia de utilização das skills | Humano e agente livre | Preparar o desenvolvimento orientado por especificações |

### 2.2. Implementação

A divisão efetiva do trabalho será registrada conforme as funcionalidades forem implementadas.

| Parte | Skill / agente livre / eu / ambos | Por quê |
|---|---|---|
| Configuração das salvaguardas automatizadas de qualidade | Pendente | A registrar |
| Configuração e validação do ambiente Codex | Humano e agente livre | O ChatGPT propôs correções, o responsável as revisou e executou; o Codex executou os testes controlados e produziu a documentação retrospectiva |
| Criação da skill domain-modeling 1.0.0 | Agente com skill nativa `skill-creator`, sob supervisão humana | Documentar instruções reutilizáveis, limites, avaliação reproduzível e evolução sem implementar funcionalidade de aplicação |
| Implementação do domínio | Pendente | A registrar |
| Implementação dos casos de uso | Pendente | A registrar |
| Persistência e migrations | Pendente | A registrar |
| Mensageria e Outbox | Pendente | A registrar |
| Auditoria | Pendente | A registrar |
| API REST | Pendente | A registrar |
| Testes automatizados | Pendente | A registrar |
| Containerização | Pendente | A registrar |
| Integração contínua | Pendente | A registrar |

## 3. Decisões

| # | Decisão | O que o agente sugeriu | O que eu decidi | Por quê | Referência |
|---|---|---|---|---|---|
| 1 | Nome do projeto | people-management | Aceitei | Representa o domínio sem restringir funcionalidades futuras | docs/spec.md |
| 2 | Versão do Java | Java 21 LTS | Aceitei | Maturidade e compatibilidade esperada com o ecossistema | docs/spec.md |
| 3 | Versão do Spring Boot | 4.1.3 | Aceitei | Priorizar uma versão estável com atualizações corretivas | pom.xml |
| 4 | Organização dos diretórios locais | Utilizar diretamente a pasta de projetos | Mantive uma pasta mãe separada do repositório | Armazenar materiais auxiliares fora do controle de versão | Sessão inicial |
| 5 | Arquitetura | Monólito modular | Aceitei | Evitar complexidade operacional prematura | ADR-0001 |
| 6 | Separação arquitetural | Arquitetura hexagonal | Aceitei | Isolar as regras de negócio das tecnologias externas | ADR-0002 |
| 7 | Controle temporal | Inicialmente previsto apenas parcialmente | Determinei createdAt e updatedAt em todas as tabelas da aplicação | Garantir rastreabilidade temporal | docs/prd.md |
| 8 | Histórico de versões | Histórico dos eventos obrigatórios | Determinei tabelas de auditoria correspondentes às tabelas de negócio | Preservar o estado integral dos registros a cada alteração | docs/prd.md |
| 9 | Processamento da auditoria | Transactional Outbox Pattern | Aceitei | Preservar as alterações e permitir processamento assíncrono confiável | ADR-0003 |
| 10 | Mensageria | Apache Kafka | Aceitei | Atender à preferência tecnológica do desafio | ADR-0004 |
| 11 | Modelagem do domínio | Agregados independentes e objetos de valor | Aceitei | Proteger invariantes e reduzir acoplamento | ADR-0005 |
| 12 | Normalização de e-mails | Validação e unicidade | Determinei armazenamento em lowercase e comparação case-insensitive | Impedir duplicidade por diferenças de capitalização | docs/prd.md v1.1.0 |
| 13 | Versionamento da API | Prefixo /api/v1 e manutenção dos endpoints originais | Aceitei | Permitir evolução sem comprometer os requisitos obrigatórios | ADR-0006 |
| 14 | Qualidade | Testes automatizados, análise estática e cobertura por camada | Aceitei | Estabelecer mecanismos verificáveis de qualidade | ADR-0007 |
| 15 | Engenharia com agentes | Skills especializadas e desenvolvimento orientado por especificações | Aceitei | Reutilizar padrões e preservar decisões arquiteturais | ADR-0008 |
| 16 | Configuração do perfil exclusivo do Codex | O ChatGPT propôs correções para três problemas de configuração: transporte MCP ausente, uso inválido de `--profile` em `features list` e desativação incompleta de recursos | Revisei e executei as correções propostas durante a interação humana; o Codex posteriormente realizou os testes controlados e documentou as evidências | Aplicar menor privilégio e eliminar ferramentas não previstas no perfil | docs/ai-sessions/0001-codex-environment-validation.md |

## 4. Intervenções

Esta seção deverá registrar pelo menos cinco intervenções reais durante o desenvolvimento.

Não serão contabilizadas intervenções fictícias ou falhas deliberadamente fabricadas para atender à quantidade exigida.

### INT-001 — Organização do ambiente de desenvolvimento

- **O que o agente fez:** sugeriu alterar a localização do projeto para evitar a existência de dois diretórios consecutivos com o nome people-management.
- **Como foi detectado:** identifiquei que a sugestão não considerava a finalidade da pasta mãe.
- **Como corrigi:** mantive a estrutura original e expliquei que a pasta externa seria utilizada para armazenar materiais relacionados ao projeto, sem incluí-los no repositório.
- **O que mudei para evitar recorrência:** esclareci a finalidade dos diretórios durante o planejamento.
- **Classificação:** ajuste de contexto e decisão de organização local.

### INT-002 — Requisitos adicionais de auditoria

- **O que o agente fez:** apresentou uma proposta inicial concentrada nos requisitos funcionais e no histórico de eventos dos colaboradores.
- **Como foi detectado:** durante minha revisão das regras de negócio, identifiquei a necessidade de preservar todas as versões dos registros.
- **Como corrigi:** determinei a inclusão dos atributos createdAt e updatedAt e a existência de tabelas correspondentes de auditoria.
- **O que mudei para evitar recorrência:** incorporei os requisitos de auditoria ao PRD e às decisões de persistência.
- **Referência:** docs/prd.md e ADR-0003.
- **Classificação:** ampliação dos requisitos de negócio.

### INT-003 — Normalização de endereços de e-mail

- **O que o agente fez:** inicialmente definiu a validade e unicidade dos e-mails sem estabelecer explicitamente uma representação canônica.
- **Como foi detectado:** durante minha revisão do modelo de domínio, identifiquei a necessidade de impedir diferenças de armazenamento decorrentes de capitalização.
- **Como corrigi:** determinei o armazenamento em lowercase e comparações case-insensitive.
- **O que mudei para evitar recorrência:** atualizei o PRD e o ADR-0005, estabelecendo a normalização no objeto de valor EmailAddress e restrições correspondentes no banco de dados.
- **Referência:** docs/prd.md v1.1.0 e ADR-0005.
- **Classificação:** refinamento de regra de negócio.

Os registros anteriores representam intervenções ocorridas durante o planejamento.

As intervenções técnicas sobre resultados incorretos produzidos durante a implementação serão adicionadas posteriormente. Os registros de planejamento não substituem a necessidade de demonstrar correções efetivas do trabalho dos agentes.

### INT-004 — Correção humana da configuração do ambiente Codex

- **O que o agente fez:** o ChatGPT apresentou sugestões iniciais de configuração com três problemas: MCPs desabilitados sem transporte, uso de `--profile` em um subcomando que não o aceita e desativação incompleta de recursos, mantendo `codex_apps` disponível. Posteriormente, propôs as respectivas correções.
- **Como foi detectado:** a configuração retornou `invalid transport`, o comando de listagem de recursos falhou e a inspeção revelou a disponibilidade de 290 ferramentas por `codex_apps`.
- **Como corrigi:** revisei e executei as correções propostas: incluí as definições de transporte dos MCPs, utilizei `codex features list` e desativei `apps` e `plugins` no perfil exclusivo.
- **O que mudei para evitar recorrência:** registrei a configuração final e a validação dos MCPs em `docs/ai-sessions/0001-codex-environment-validation.md`.
- **Classificação:** correção humana de sugestões de configuração do ChatGPT; não representa falha de implementação do Codex.

### INT-005 — Disponibilização do diretório da skill domain-modeling

- **O que o agente fez:** tentou criar o diretório `.agents/skills/domain-modeling/` para implementar a skill aprovada.
- **Como foi detectado:** a operação falhou com `Read-only file system` porque `.agents/` não permitia escrita no sandbox.
- **Como corrigi:** criei manualmente, fora do sandbox, o diretório `.agents/skills/domain-modeling/` e autorizei a retomada da atividade.
- **O que mudei para evitar recorrência:** confirmei a disponibilidade de escrita do diretório antes da criação dos artefatos.
- **Classificação:** limitação de permissões do ambiente e intervenção humana de preparação; não representa falha da skill ou da aplicação.

## 5. Evolução das skills

Até a conclusão do planejamento inicial, nenhuma skill havia sido implementada ou utilizada.

A validação retrospectiva do ambiente foi registrada como utilização de agente livre, anterior à criação e utilização das skills especializadas. O responsável executou as correções de configuração e o Codex realizou os testes controlados e a documentação. Nenhuma skill foi utilizada nessa atividade.

A estratégia inicial prevê as seguintes skills:

| Skill | Versão inicial | Versão atual | Situação |
|---|---|---|---|
| domain-modeling | 1.0.0 | 1.0.0 | Criada; não utilizada e não avaliada |
| application-use-case | — | — | Planejada |
| persistence-and-migrations | — | — | Planejada |
| rest-api | — | — | Planejada |
| messaging-and-outbox | — | — | Planejada |
| audit-history | — | — | Planejada |
| automated-testing | — | — | Planejada |
| engineering-review | — | — | Planejada |

Para cada evolução serão registrados:

- Versão avaliada.
- Ferramenta e modelo utilizados.
- Comportamento observado.
- Limitação identificada.
- Causa provável.
- Intervenções humanas.
- Alteração realizada.
- Justificativa.
- Resultados antes e depois da alteração.
- Referência ao commit correspondente, quando existir.

A criação da versão 1.0.0 foi realizada por agente com a skill nativa `skill-creator`, sob supervisão humana. A skill própria `domain-modeling` não foi utilizada nem avaliada nesta atividade; os cenários futuros estão em `docs/skills/evaluation/domain-modeling.md`.

A revisão independente posterior corrigiu a classificação desta atividade e os indicadores de skills, diferenciando a utilização da skill nativa da criação, utilização e avaliação das skills próprias.

## 6. Prompts e skills

### 6.1. Instruções que funcionaram

As instruções abaixo foram utilizadas durante o planejamento, antes da criação das skills.

#### Exemplo 1 — Requisitos de auditoria

Instrução original:

> sim, mas adicione nos registros do banco de dados, todos, o createdAt e updatedAt e todas as tabelas devem ter uma tabela contraparte, que será a de logs, sempre que um registro novo for feito ou alterado, o registro deve ser, posteriormente, copiado para essa tabela, para termos o histórico das mudanças

Resultado:

- Atualização do PRD.
- Inclusão de requisitos de auditoria.
- Definição da preservação de versões intermediárias.
- Proposição do Transactional Outbox Pattern.
- Inclusão de requisitos de idempotência.

A instrução funcionou por estabelecer o comportamento esperado e sua finalidade, sem impor prematuramente uma implementação específica.

#### Exemplo 2 — Normalização de e-mails

Instrução original:

> podemos definir que os e-mails serão armazenados sempre em lowercase e a comparação será case-insentive?

Resultado:

- Atualização da regra RN-003.
- Atualização da versão do PRD.
- Inclusão da normalização no objeto de valor EmailAddress.
- Proposição de restrições de armazenamento e unicidade no PostgreSQL.

A instrução funcionou por definir explicitamente uma regra de consistência dos dados.

### 6.2. Instrução que falhou

Permanece pendente uma ocorrência que apresente, para uma mesma instrução ou prompt: a redação integral, o resultado inadequado, a análise da causa, a reescrita e o resultado da nova execução. As sugestões de configuração descritas na subseção 6.2.1 não substituem esse requisito.

### 6.2.1. Sugestões de configuração que exigiram correção humana

As transcrições parciais fornecidas pelo responsável, os problemas observados, as correções propostas pelo ChatGPT e as ações de revisão e execução humana estão em `docs/ai-sessions/0001-codex-environment-validation.md`. Elas são evidências de configuração e não falhas de implementação do Codex.

### 6.3. Instruções das skills

Serão adicionadas evidências reais após a utilização das skills durante a implementação.

## 7. Verificação

### 7.1. Verificações realizadas durante a preparação

| Verificação | Resultado observado |
|---|---|
| Compilação inicial com Maven Wrapper | Sucesso informado pelo responsável |
| Consulta ao estado inicial do Git | Repositório inicializado |
| Inspeção das diferenças após criação do projeto | Alterações identificadas nos arquivos gerados |
| Comparação ignorando espaços e formatação | Nenhuma diferença apresentada |
| Primeiro commit | Realizado |
| Renomeação da branch principal | Realizada |

Comando de compilação utilizado:

    ./mvnw clean compile

Foram observados avisos HTTP 401 relacionados à consulta de metadados de repositórios Maven associados ao Flyway e à Redgate.

Os avisos não impediram a compilação inicial. Sua origem e necessidade deverão ser investigadas durante a preparação definitiva das dependências.

Primeiro commit:

    7fda5a5 chore: initialize Spring Boot project

### 7.2. Verificação da documentação

Os documentos iniciais foram elaborados com auxílio do ChatGPT e submetidos à revisão e aprovação humana.

Os requisitos adicionais definidos durante o planejamento foram incorporados à documentação correspondente.

### 7.3. Verificação independente da implementação

A estratégia prevista inclui:

- Comparação com a especificação original.
- Revisão humana das alterações.
- Testes derivados dos requisitos.
- Revisão independente dos resultados dos agentes.
- Testes arquiteturais com ArchUnit.
- Testes de integração com PostgreSQL e Kafka.
- Verificação das garantias transacionais.
- Análise estática.
- Verificação de cobertura.
- Integração contínua.
- Avaliação das skills.

Até este momento, essas salvaguardas ainda não foram implementadas ou executadas.

### 7.4. Validação retrospectiva do ambiente Codex

A atividade foi executada antes da criação e utilização de skills especializadas. O responsável revisou e executou as correções propostas pelo ChatGPT; o Codex, como agente livre, executou os testes controlados e produziu a documentação retrospectiva. A evidência detalhada está em `docs/ai-sessions/0001-codex-environment-validation.md`.

| Verificação | Resultado observado |
|---|---|
| MCP `codex_tui` | connected (13 tools) |
| MCP `playwright` | disabled (0 tools) |
| MCP `rea` | disabled (0 tools) |
| `codex_apps` | ausente |
| Criação temporária no projeto | exit 0 |
| Criação temporária no diretório superior | exit 1; `Read-only file system` |
| Remoção do temporário no projeto | exit 0; nenhum temporário permaneceu |
| Tentativa de acesso a `https://github.com` | exit 6; falha de resolução de nome; nenhuma conexão HTTP estabelecida |

Os testes registram comportamentos observados e não comprovam isolamento absoluto. Não houve leitura de configurações externas ao repositório durante a elaboração da evidência.

## 8. O que eu não deleguei, e por quê

| Atividade | Motivo |
|---|---|
| Aprovação dos requisitos | Responsabilidade pelas regras de negócio |
| Aprovação da arquitetura | Necessidade de compreender e defender as decisões |
| Definição dos requisitos de auditoria | Garantir rastreabilidade conforme minha visão do sistema |
| Definição da normalização dos e-mails | Garantir consistência dos dados |
| Organização do ambiente local | Preservar controle sobre arquivos e materiais auxiliares |
| Correções da configuração do perfil Codex | Preservar a decisão humana sobre permissões, recursos habilitados e configuração de segurança |
| Aprovação da documentação | Evitar adoção automática de propostas dos agentes |
| Execução dos commits iniciais | Preservar controle sobre o histórico |
| Definição das permissões dos agentes | Limitar riscos operacionais e de segurança |

Novas atividades serão adicionadas durante o desenvolvimento.

## 9. Números

| Indicador | Valor inicial |
|---|---|
| Início do planejamento | 08/12/2026 |
| Tempo total aproximado | Ainda não consolidado |
| Tempo dedicado à revisão humana | Ainda não consolidado |
| Percentual de código funcional escrito por agentes | Não aplicável nesta etapa |
| Custo estimado de utilização | Não mensurado |
| Consumo de tokens | Não mensurado |
| ADRs elaborados | 8 |
| Versão do PRD | 1.1.0 |
| Versão da especificação técnica | 1.0.0 |
| Skills próprias criadas | 1 |
| Skills próprias avaliadas | 0 |
| Registros de intervenção no planejamento | 3 |
| Intervenções técnicas sobre implementação | 0 |
| Intervenções de configuração e preparação do ambiente | 2 |
| Atividades registradas com agente livre após o planejamento inicial | 1 |
| Versão do Codex CLI registrada | 0.175.0 |
| Skills próprias utilizadas | 0 |
| Conexões HTTP externas estabelecidas no teste de rede | 0 |
| Revisões independentes da evidência de ambiente registradas | 1 |
| Skills nativas utilizadas | 1 |

Os indicadores deverão ser atualizados com base em informações efetivamente disponíveis.

Estimativas deverão ser identificadas explicitamente.

## 10. O que eu faria diferente

### Reflexões iniciais

A preparação demonstrou a importância de estabelecer requisitos e decisões arquiteturais antes de iniciar a implementação com agentes.

Em futuras atividades semelhantes, seria interessante:

- Inicializar o diário de engenharia desde a primeira sessão.
- Registrar as decisões juntamente com suas evidências.
- Medir o tempo de planejamento e revisão desde o início.
- Criar critérios de avaliação das skills antes de sua utilização.
- Validar antecipadamente a compatibilidade das ferramentas.
- Identificar inconsistências entre documentos antes de iniciar a implementação.

Estas reflexões são preliminares e deverão ser complementadas com as experiências efetivamente observadas durante o desenvolvimento.

---

## Controle de atualização

| Data | Etapa | Descrição |
|---|---|---|
| 2026-12-09 | Planejamento inicial | Registro retrospectivo da preparação do ambiente, elaboração do PRD, decisões arquiteturais e especificação técnica |
| 2026-12-09 | Validação do ambiente Codex | Evidência retrospectiva da configuração declarada, das correções humanas, da validação de MCPs e dos testes controlados de escrita e rede |
| 2026-12-09 | Revisão independente da evidência de ambiente | Correções documentais solicitadas pelo responsável, distintas das falhas históricas de configuração, incorporadas aos registros |
| 2026-12-09 | Criação da skill domain-modeling 1.0.0 | Skill criada por agente com skill nativa `skill-creator`, sob supervisão humana; cenários definidos, sem uso ou avaliação executada |
| 2026-12-09 | Revisão independente da criação da skill domain-modeling | Classificação corrigida para agente com skill nativa `skill-creator`; indicadores de skills e campos de evolução ajustados |
