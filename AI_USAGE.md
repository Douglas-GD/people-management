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
| Codex CLI | Implementação, testes e manutenção do código | Utilização prevista |

As versões e os modelos efetivamente utilizados pelo Codex serão registrados durante a configuração e execução das primeiras atividades.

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
| Configuração das salvaguardas | Pendente | A registrar |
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

## 5. Evolução das skills

Até a conclusão do planejamento inicial, nenhuma skill havia sido implementada ou utilizada.

A estratégia inicial prevê as seguintes skills:

| Skill | Versão inicial | Versão atual | Situação |
|---|---|---|---|
| domain-modeling | — | — | Planejada |
| application-use-case | — | — | Planejada |
| persistence-and-migrations | — | — | Planejada |
| rest-api | — | — | Planejada |
| messaging-and-outbox | — | — | Planejada |
| audit-history | — | — | Planejada |
| automated-testing | — | — | Planejada |
| engineering-review | — | — | Planejada |

Para cada evolução serão registrados:

- Comportamento observado.
- Limitação identificada.
- Causa provável.
- Alteração realizada.
- Justificativa.
- Resultado da nova avaliação.
- Referência ao commit correspondente.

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

Pendente de uma ocorrência efetivamente observada.

O registro deverá apresentar a instrução original, o resultado inadequado, a análise da causa, a instrução revisada e o resultado da nova execução.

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

## 8. O que eu não deleguei, e por quê

| Atividade | Motivo |
|---|---|
| Aprovação dos requisitos | Responsabilidade pelas regras de negócio |
| Aprovação da arquitetura | Necessidade de compreender e defender as decisões |
| Definição dos requisitos de auditoria | Garantir rastreabilidade conforme minha visão do sistema |
| Definição da normalização dos e-mails | Garantir consistência dos dados |
| Organização do ambiente local | Preservar controle sobre arquivos e materiais auxiliares |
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
| Skills implementadas | 0 |
| Skills avaliadas | 0 |
| Registros de intervenção no planejamento | 3 |
| Intervenções técnicas sobre implementação | 0 |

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