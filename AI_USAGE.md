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
| Implementação do domínio — EmailAddress | Skill `domain-modeling` 1.0.0 e Codex | Implementar o objeto de valor e seus testes unitários sem dependências de framework; evidência em `docs/ai-sessions/0002-domain-modeling-email-address.md` |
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

### INT-006 — Deficiência na proposta inicial de validação de e-mail

- **O que o agente fez:** propôs uma validação pragmática inicial que não explicitava a rejeição de estruturas inválidas de domínio e parte local.
- **Como foi detectado:** durante a revisão humana do plano, antes da implementação de `EmailAddress`, foram identificados exemplos que a proposta não cobria adequadamente.
- **Como corrigi:** determinei a rejeição dos exemplos identificados e a inclusão de testes correspondentes antes da implementação.
- **O que mudei para evitar recorrência:** registrei os exemplos e o refinamento aprovado na evidência da sessão, que passou a orientar a implementação inicial.
- **Classificação:** intervenção no planejamento de implementação; não representa falha de código.

### INT-007 — Refinamento da validação e lacunas de cobertura

- **O que o agente fez:** implementou `EmailAddress` sem limitar inicialmente a parte local a 64 caracteres e com testes que não isolavam todos os limites relevantes.
- **Como foi detectado:** a revisão independente posterior à implementação inicial identificou a parte local de 242 caracteres no teste de 254 caracteres e lacunas nos cenários de limite.
- **Como corrigi:** determinei o limite de 64 caracteres, a utilização de constantes `Pattern` e testes isolados para parte local, rótulos de domínio, tamanho total, caracteres permitidos, múltiplos `@`, espaços internos e consistência entre `equals` e `hashCode`.
- **O que mudei para evitar recorrência:** ampliei os testes específicos de `EmailAddress`; os 12 testes refinados foram executados com sucesso no cache Maven isolado.
- **Classificação:** intervenção técnica sobre implementação; o limite de 64 caracteres foi um refinamento humano não explicitado originalmente na especificação.

### INT-008 — Bloqueio do Maven no sandbox

- **O que o agente fez:** executou Maven usando o repositório global, que tentou acessar um arquivo de lock fora do espaço isolado do projeto.
- **Como foi detectado:** as execuções `./mvnw test` e `./mvnw -o -Dtest=EmailAddressTest test` falharam com retorno 1 antes da compilação, informando que o canal do arquivo de lock não pôde ser aberto.
- **Como corrigi:** criei, fora do sandbox, o cache `.maven-cache/` a partir do repositório global, excluindo locks da cópia, e o incluí no `.gitignore`.
- **O que mudei para evitar recorrência:** atualizei `AGENTS.md` com o uso obrigatório de Maven offline e repositório isolado; a orientação foi validada por execuções aprovadas.
- **Classificação:** intervenção de configuração e preparação do ambiente; não representa falha da aplicação ou da skill.

## 5. Evolução das skills

Até a conclusão do planejamento inicial, nenhuma skill havia sido implementada ou utilizada.

A validação retrospectiva do ambiente foi registrada como utilização de agente livre, anterior à criação e utilização das skills especializadas. O responsável executou as correções de configuração e o Codex realizou os testes controlados e a documentação. Nenhuma skill foi utilizada nessa atividade.

A estratégia inicial prevê as seguintes skills:

| Skill | Versão inicial | Versão atual | Situação |
|---|---|---|---|
| domain-modeling | 1.0.0 | 1.1.0 | 1.0.0 utilizada e parcialmente avaliada; 1.1.0 utilizada na camada de domínio completa, com testes unitários aprovados. |
| application-use-case | 1.0.0 | 1.0.0 | Utilizada e revisada na camada de aplicação; comandos, consultas, portas e fronteira transacional coordenados sem framework. |
| persistence-and-migrations | 1.0.0 | 1.0.0 | Utilizada para migrations, adaptadores JPA, Outbox transacional, controle persistente de consumidores e snapshots auditáveis; integrações PostgreSQL/Kafka preparadas, mas não executadas no sandbox. |
| rest-api | 1.0.0 | 1.0.0 | Utilizada na API REST, OpenAPI, testes MockMvc e revisão arquitetural; evidência na sessão 0016. |
| messaging-and-outbox | 1.0.0 | 1.0.0 | Utilizada na correção do envelope e na implementação do publicador, consumidores, recuperação, retentativas e DLT. |
| audit-history | 1.0.0 | 1.0.0 | Utilizada na implementação de snapshots transacionais e persistência assíncrona, imutável e idempotente das quatro tabelas históricas. |
| automated-testing | 1.0.0 | 1.0.0 | Utilizada nos testes unitários, arquiteturais, na preparação dos testes de integração PostgreSQL e na verificação de contexto da serialização da Outbox; não avaliada separadamente. |
| engineering-review | 1.0.0 | 1.0.0 | Utilizada nas revisões independentes das camadas de domínio, aplicação e da compatibilidade Jackson da Outbox; achados registrados. |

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

### 5.1. Utilização e avaliação parcial da skill domain-modeling 1.0.0

A skill `domain-modeling` 1.0.0 foi utilizada na implementação do objeto de valor `EmailAddress`. A revisão humana do plano identificou que a proposta inicial de validação pragmática era insuficiente para excluir determinadas estruturas inválidas de parte local e domínio. Essa constatação ocorreu antes da implementação e não representa falha encontrada no código.

O responsável determinou a rejeição de `alice@.com`, `alice@example.`, `alice@example..com`, `alice@-example.com`, `alice..smith@example.com` e `.alice@example.com`, além dos limites de 254 caracteres. A implementação e os testes correspondentes foram produzidos após essa correção de escopo. Após a preparação humana do cache Maven isolado, DM-EVAL-001 foi aprovado pelos 12 testes refinados; DM-EVAL-002 permanece avaliação parcial, restrita a `EmailAddress`, e DM-EVAL-007 permanece parcial pela ausência de ArchUnit.

O registro detalhado, incluindo prompt, plano, intervenção, arquivos, comandos e resultados observados, está em `docs/ai-sessions/0002-domain-modeling-email-address.md`.

### 5.2. Revisão independente de EmailAddress

A revisão independente identificou dois tipos distintos de melhoria. Primeiro, o limite de 64 caracteres para a parte local não estava explicitado nos documentos normativos; o responsável autorizou esse refinamento pragmático de validação. Segundo, a revisão identificou lacunas de cobertura nos testes já produzidos: os limites da parte local, dos rótulos do domínio e do endereço completo não eram isolados adequadamente.

Essas observações não são atribuídas automaticamente à skill `domain-modeling` 1.0.0. O refinamento de regra foi uma decisão humana adicional, e as lacunas de cobertura foram corrigidas pela implementação de testes específicos. O responsável também informou uma execução de `./mvnw test` realizada fora do sandbox em 09/12/2026, anterior às correções: 6 testes executados — 5 de `EmailAddress` e 1 de contexto —, 0 falhas, 0 erros, 0 ignorados, `BUILD SUCCESS`, em 2min49s. A execução não valida os testes introduzidos nesta revisão.

As observações da revisão técnica assistida pelo ChatGPT constituíram subsídios para análise. As decisões de refinamento, a autorização das correções e a aprovação efetiva das alterações foram realizadas pelo responsável humano.

### 5.3. Repositório Maven isolado no sandbox

As tentativas iniciais usaram o repositório Maven global e foram bloqueadas antes da compilação porque Maven não conseguiu abrir o arquivo de lock do artefato `spring-boot-starter-parent:4.1.3`. A tentativa offline direcionada ao repositório global também falhou com código de retorno 1 e a mesma causa. Esses bloqueios são limitações do acesso ao repositório global no sandbox; não são falhas da aplicação nem da skill.

O responsável humano preparou `.maven-cache/` com cópia do repositório Maven e exclusão dos diretórios `.locks`, adicionando o diretório ao `.gitignore`. Com o comando offline e o repositório isolado, `EmailAddressTest` executou 12 testes, sem falhas, erros ou ignorados, em 3,900 segundos. A execução posterior de `clean test` recompilou as fontes e os testes, repetiu os 12 testes aprovados em 6,301 segundos e retornou código 0.

### 5.4. Suíte completa fora do sandbox e pendências preexistentes

O responsável executou fora do sandbox `./mvnw -o clean test`, concluído em 09/12/2026 às 22:12:31 -03:00. A compilação limpa utilizou Java 21 e a suíte concluiu com 13 testes: 12 de `EmailAddress` e 1 de contexto da aplicação. Foram observados 0 falhas, 0 erros, 0 ignorados, `BUILD SUCCESS` e tempo total de 37,652 segundos.

Também foram identificadas pendências técnicas preexistentes: separação entre testes unitários e de integração; imagens Docker com tag `latest`; PostgreSQL 19 ainda não verificado pelo Flyway; `spring.jpa.open-in-view` habilitado; carregamento dinâmico do agente Mockito; e salvaguardas arquiteturais e cobertura ainda não configuradas. Elas não são regressões introduzidas por `EmailAddress`.

### 5.5. Evolução da skill domain-modeling para 1.1.0

A skill nativa `skill-creator` foi utilizada para evoluir a skill própria `domain-modeling` a partir das evidências de INT-006 e INT-007. A alteração de identificação prévia de lacunas evita transformar ambiguidades em decisões implícitas; a exigência de aprovação humana preserva a autoridade sobre restrições não normativas; o mapeamento de limites individuais e compostos evita omissões de fronteira; e o isolamento de invariantes reduz testes cujo resultado é mascarado por outra restrição.

A versão 1.1.0 não incorpora regras específicas de `EmailAddress`, não altera o escopo das skills futuras de testes e revisão e não usa a implementação corrigida como prova de eficácia. O protocolo comparativo controlado foi definido e revisado em `docs/skills/evaluation/domain-modeling-1.1.0.md`: bases seladas, ambiguidades genuínas, aprovação humana padronizada, rubrica por fase e verificação-oráculo independente. Ele não foi executado. Os resultados da avaliação 1.0.0 foram preservados integralmente.

### 5.6. Criação das sete skills previstas no ADR-0008

Após plano aprovado pelo responsável, a skill nativa `skill-creator` foi utilizada para criar `application-use-case`, `persistence-and-migrations`, `messaging-and-outbox`, `audit-history`, `rest-api`, `automated-testing` e `engineering-review`, todas na versão 1.0.0. As instruções foram mantidas concisas e referenciam os documentos normativos em vez de duplicá-los. A validação estrutural foi aprovada para as sete skills; a evidência original está em `docs/ai-sessions/0005-adr-0008-remaining-skills.md`.

### 5.7. Utilização de domain-modeling e automated-testing na camada de domínio

Após aprovação humana das ambiguidades de normalização textual, unicidade de cargos e ordem temporal da inativação, `domain-modeling` 1.1.0 orientou a implementação dos agregados Department, Position e Employee, identificadores tipados, objetos de valor, enumerações, eventos e políticas puras. `automated-testing` 1.0.0 orientou os testes unitários isolados por invariante, transição, evento, reconstituição e política, sem Spring ou recursos externos.

O comando unitário direcionado executou 45 testes, sem falhas, erros ou ignorados. `clean compile` foi aprovado. A suíte completa e `clean verify` foram executados, mas falharam somente no teste preexistente `PeopleManagementApplicationTests`, pois o sandbox não permite acesso ao socket Docker necessário ao Testcontainers. Nenhuma configuração, dependência ou teste preexistente foi alterado para contornar o bloqueio. A evidência está em `docs/ai-sessions/0006-domain-modeling-complete.md`.

### 5.8. Revisão independente da camada de domínio

A skill `engineering-review` 1.0.0 foi utilizada para revisar agregados, objetos de valor, eventos, políticas, testes e limites arquiteturais sem executar novo build ou alterar código. O responsável informou a verificação externa `./mvnw clean verify` concluída com `BUILD SUCCESS`, 46 testes aprovados, zero falhas, zero erros, zero ignorados e duração de 56,403 segundos. Essa evidência externa confirma a verificação completa que estava bloqueada no sandbox.

A revisão identificou dois problemas concretos: os eventos públicos aceitam combinações de status que não representam fatos permitidos e não há teste ArchUnit para as regras arquiteturais obrigatórias. O registro completo está em `docs/ai-sessions/0007-engineering-review-domain.md`.

### 5.9. Correção dos achados da revisão de domínio

Com autorização prévia, `domain-modeling` 1.1.0 restringiu `EmployeeCreatedEvent` ao status `ACTIVE` e `EmployeeStatusChangedEvent` à transição `ACTIVE -> INACTIVE`. `automated-testing` 1.0.0 adicionou testes unitários de rejeição direta para os eventos inválidos e as quatro regras ArchUnit ARCH-001 a ARCH-004.

A dependência de teste `com.tngtech.archunit:archunit-junit5:1.3.0` foi declarada. A execução offline dos testes foi inicialmente bloqueada porque esse artefato não existia no `.maven-cache`; nenhum ambiente foi alterado no sandbox. Posteriormente, o responsável executou externamente `./mvnw clean verify`, com `BUILD SUCCESS`, 54 testes aprovados, zero falhas, zero erros, zero ignorados e duração de 53,794 segundos. A evidência está em `docs/ai-sessions/0008-review-findings-correction.md`.

### 5.10. Implementação da camada de aplicação

Com aprovação humana prévia, `application-use-case` 1.0.0 orientou a criação dos casos de uso de Department, Position e Employee, suas portas, comandos, consultas e resultados sem dependência de framework. As escritas de criação e inativação são coordenadas por `TransactionRunner`; para Employee, a persistência do agregado e o registro de seus eventos na Outbox ocorrem dentro da mesma fronteira lógica. O adaptador transacional de infraestrutura e a validação de atomicidade física permanecem para as atividades especializadas aprovadas posteriormente. Eventos de auditoria não foram incluídos.

`automated-testing` 1.0.0 orientou 14 testes unitários isolados dos casos de uso, com dados sintéticos. Eles verificam sucesso, conflito de email, referência inválida, recurso inexistente, inativação idempotente sem gravação ou evento e encaminhamento dos filtros, paginação e ordenação para a porta de consulta. A execução direcionada foi aprovada com 14 testes, zero falhas, zero erros e zero ignorados. A suíte offline completa executou 68 testes: 67 foram aprovados; o único erro foi o teste preexistente de contexto, bloqueado porque o sandbox não permite acesso ao socket Docker exigido pelo Testcontainers. Nenhuma configuração, ambiente ou teste preexistente foi alterado para contornar o bloqueio. A evidência está em `docs/ai-sessions/0009-application-layer.md`.

### 5.11. Revisão e correção da camada de aplicação

`engineering-review` 1.0.0 revisou a camada de aplicação contra PRD, especificação técnica, ADR-0002, ADR-0003, ADR-0006 e ADR-0007. Foram encontrados dois problemas concretos: o contrato de paginação não expressava o desempate obrigatório por identificador, e ARCH-005, ARCH-006 e ARCH-011 não possuíam verificação automática. Não foram encontrados vazamentos de Spring, JPA, Kafka, adaptadores de infraestrutura ou entrada na aplicação.

Com autorização prévia, `application-use-case` 1.0.0 incluiu o desempate por `id` no `PageRequest` e formalizou a responsabilidade da porta de consulta. `automated-testing` 1.0.0 acrescentou as três regras ArchUnit, cenários para referência de cargo inexistente e a comprovação de que os quatro comandos de escrita usam `TransactionRunner`. A execução offline dirigida foi aprovada com 26 testes, zero falhas, zero erros e zero ignorados. O teste de contexto dependente de Docker não foi reexecutado, conforme escopo aprovado. A evidência está em `docs/ai-sessions/0010-application-layer-review.md`.

Posteriormente, o responsável executou externamente a verificação completa, com `BUILD SUCCESS`, 76 testes aprovados, zero falhas, zero erros, zero ignorados e duração de 41,671 segundos. Essa evidência humana valida a camada de aplicação e suas salvaguardas após as correções.

### 5.12. Implementação de persistência, migrations e Outbox

Com aprovação humana prévia, `persistence-and-migrations` 1.0.0 orientou a criação das migrations Flyway V1 a V7, as entidades e os adaptadores JPA de Department, Position, Employee e Outbox, além da composição de infraestrutura com `TransactionRunner`. O banco passa a ser a fonte de verdade para unicidade case-insensitive de Department e Email, unicidade exata de título e nível de Position, referências de Employee, verificações temporais, estado da Outbox e versão otimista. As entidades JPA permanecem em infraestrutura; os agregados são reconstituídos explicitamente, sem eventos novos.

Para Employee, o adaptador persiste e executa `flush` antes de registrar a Outbox. O `eventId` é o UUID persistido da linha de Outbox e, portanto, será preservado em tentativas futuras de publicação; o `aggregateVersion` é obtido da entidade após o flush; e `CorrelationIdProvider` entrega um UUID compartilhado pelos eventos da mesma execução de escrita. `TransactionRunner` usa a transação da infraestrutura, de modo que falhas após a gravação da Outbox revertem conjuntamente o agregado e o evento. Não foram implementados publicador Kafka, consumidor de auditoria ou controllers. As tabelas de auditoria foram criadas, mas a emissão e o processamento assíncrono de eventos de auditoria permanecem para a atividade especializada.

`automated-testing` 1.0.0 acrescentou testes de integração com PostgreSQL/Testcontainers para migrations, constraints, Outbox, rollback conjunto, idempotência, consultas e lock otimista, além de ARCH-008, ARCH-009 e ARCH-010. Os testes foram compilados, mas não executados por dependerem de Docker, conforme a instrução aprovada. A execução offline direcionada compilou 78 fontes principais e 23 de teste e foi aprovada com 29 testes, zero falhas, zero erros e zero ignorados. A primeira compilação revelou que Jackson não está disponível no classpath de produção; o payload JSON dos dois eventos obrigatórios foi então serializado explicitamente, sem adicionar dependência ou modificar o ambiente. A evidência está em `docs/ai-sessions/0011-persistence-and-migrations.md`.

### 5.13. Correção da integração PostgreSQL e revisão da Outbox

O responsável informou a validação humana externa com 87 testes e uma falha em `PersistenceIntegrationTest.shouldEnforceEmailUniquenessAndReferencesInPostgreSql`. A revisão independente com `engineering-review` 1.0.0 confirmou que a falha não era uma violação de constraint: o `JdbcTemplate` tentou enviar `Instant` sem tipo JDBC inferível pelo driver PostgreSQL 18 e recebeu `BadSqlGrammarException` antes de a instrução alcançar o banco. `automated-testing` 1.0.0 corrigiu o dado de teste para `Timestamp`, preservando a asserção obrigatória de `DataIntegrityViolationException`.

A mesma revisão identificou que a Outbox não preservava `source`, `occurredAt` e `causationId`, embora sejam campos mandatórios do envelope ADR-0004. `persistence-and-migrations` 1.0.0 criou a migration imutável V7, preencheu com segurança as colunas para registros existentes e passou a gravar o envelope completo em JSONB. O payload agora contém `eventId`, `eventType`, `eventVersion`, `source`, `aggregateType`, `aggregateId`, `aggregateVersion`, `occurredAt`, `correlationId`, `causationId` e o payload específico do evento. O UUID da linha de Outbox é o mesmo `eventId` serializado; não há publicador implementado que possa alterá-lo em novas tentativas.

A compilação e os 29 testes sem Docker foram aprovados após a correção. A reexecução dos testes PostgreSQL/Testcontainers permanece pendente de validação humana externa, pois Docker não foi acionado no sandbox. A evidência está em `docs/ai-sessions/0012-persistence-integration-correction.md`.

### 5.14. Correção da serialização do envelope da Outbox

O responsável informou que a validação externa falhou com SQLState `22P02`: o JSONB da Outbox continha marcadores `%s` não substituídos. A causa foi a precedência entre concatenação de strings e `.formatted(...)`: apenas o último fragmento do JSON manual era formatado. `persistence-and-migrations` 1.0.0 e `messaging-and-outbox` 1.0.0 substituíram a concatenação pelo `ObjectMapper` de `com.fasterxml.jackson.core:jackson-databind`, com versão gerenciada pelo Spring Boot. O envelope passou a ser um modelo tipado e inclui todos os campos mandatórios do ADR-0004, com `eventId` idêntico ao UUID persistido na Outbox.

`automated-testing` 1.0.0 criou testes unitários sem Docker para os dois eventos obrigatórios. Eles desserializam o JSON gerado e conferem `eventId`, `eventType`, `eventVersion`, `source`, `aggregateType`, `aggregateId`, `aggregateVersion`, `occurredAt`, `correlationId`, `causationId` e cada campo do payload. Um teste adicional assegura que `PersistenceExceptionMapper` propaga falha de serialização sem convertê-la em conflito de negócio. A execução direcionada foi aprovada com 32 testes, zero falhas, zero erros e zero ignorados; os testes PostgreSQL continuam pendentes de execução humana externa.

**Lição aprendida:** contratos de mensagens não devem ser serializados por interpolação manual. Sempre que o payload tiver estrutura ou metadados obrigatórios, a implementação deve usar serializador compatível e os testes devem desserializar a saída para validar o contrato completo, não apenas procurar trechos de texto. A evidência está em `docs/ai-sessions/0013-outbox-serialization-correction.md`.

### 5.15. Correção da injeção Jackson da Outbox

O responsável informou que a validação externa não inicializou o contexto Spring porque `EmployeeOutboxEnvelopeSerializer` solicitava `com.fasterxml.jackson.databind.ObjectMapper`, para o qual não havia bean. A revisão com `engineering-review` 1.0.0 confirmou que o Spring Boot 4.1.3 utilizado pelo projeto configura Jackson 3 (`tools.jackson`): `JacksonAutoConfiguration` fornece `tools.jackson.databind.json.JsonMapper`. A dependência direta de Jackson 2, introduzida na correção anterior, não alterava esse contrato de injeção e manteve dois mapeadores no classpath sem necessidade para a Outbox.

A dependência direta `com.fasterxml.jackson.core:jackson-databind` foi removida. Produção e testes do serializador passaram a usar `JsonMapper` de Jackson 3; não há referência da aplicação a `com.fasterxml.jackson.databind`. As dependências transitivas preexistentes que usam artefatos Jackson 2 não são usadas nem injetadas pela Outbox. `automated-testing` 1.0.0 acrescentou `OutboxSerializationContextTest`, que inicia `JacksonAutoConfiguration` real do Boot e registra o serializador de produção sem Docker, verificando a injeção do `JsonMapper` configurado pelo framework.

A execução offline direcionada foi aprovada com 33 testes, zero falhas, zero erros e zero ignorados. Ela inclui o novo teste de contexto, os testes do envelope ADR-0004, a classificação de exceções, os casos de uso e as salvaguardas arquiteturais. Os testes que requerem PostgreSQL/Testcontainers não foram executados no sandbox, conforme instrução. A evidência está em `docs/ai-sessions/0014-jackson3-context-correction.md`.

Posteriormente, o responsável executou externamente a validação completa, com `BUILD SUCCESS`, 91 testes aprovados, zero falhas, zero erros, zero ignorados e duração de 50,920 segundos. Essa evidência valida a persistência PostgreSQL, a Outbox transacional e a correção de compatibilidade Jackson após as alterações registradas nesta sessão.

**Lição aprendida:** ao migrar ou trabalhar com uma plataforma que fornece Jackson 3, a injeção deve usar o tipo e a auto-configuração efetivamente disponibilizados pela plataforma. Uma dependência de Jackson 2 pode permitir a compilação, mas não cria um bean Jackson 2 nem substitui o `JsonMapper` de produção.

### 5.16. Mensageria, Outbox e auditoria assíncrona

Com aprovação humana, `messaging-and-outbox`, `audit-history`, `persistence-and-migrations`, `automated-testing` e `engineering-review` 1.0.0 orientaram a implementação do publicador assíncrono e dos consumidores Kafka. A Outbox reserva eventos em transação curta, com token e expiração; a publicação ocorre fora da transação e só marca `PUBLISHED` após a confirmação do broker e com o mesmo token de reserva. Eventos posteriores aguardam versões anteriores ainda não publicadas do mesmo agregado e tópico. Reservas expiradas são recuperadas e falhas recebem backoff configurável sem descarte automático.

Foram incluídos envelopes Jackson 3 para `RecordChangedEvent`, snapshots após `flush` para Department, Position e Employee, persistência de `employee_events` pelo consumidor de histórico e geração transacional da auditoria desse registro. Os consumidores persistem `(consumer_group, event_id)` na mesma transação dos efeitos, confirmando a mensagem somente após o commit. As tabelas de auditoria, Outbox e `processed_events` não geram eventos de auditoria. Logs estruturados usam somente identificadores e métricas cobrem publicação, falha e recuperação, sem snapshots ou dados pessoais.

A revisão independente durante a implementação identificou uma violação de ARCH-010: os módulos `employee`, `audit` e `messaging` formavam ciclo por compartilharem a entidade Outbox e o controle de processamento. A correção moveu esses mecanismos técnicos para `shared.infrastructure`; o teste ArchUnit voltou a aprovar. A evidência está em `docs/ai-sessions/0015-messaging-and-audit.md`.

A execução offline sem Docker foi aprovada com 36 testes, zero falhas, zero erros e zero ignorados. A compilação de todos os 30 testes, incluindo `MessagingAuditIntegrationTest` com PostgreSQL 18 e Kafka `apache/kafka:4.2.2`, também foi aprovada. As integrações dependentes de Docker não foram executadas no sandbox e permanecem pendentes de validação humana externa.

### 5.17. Correção das falhas externas de mensageria e auditoria

O responsável informou a execução externa de 95 testes em 7min03s, com uma falha, dois erros e encerramento forçado da JVM pelo Surefire após 30 segundos. Os relatórios completos foram revisados com `engineering-review`, `automated-testing`, `persistence-and-migrations`, `messaging-and-outbox` e `audit-history` 1.0.0.

As duas falhas de `PersistenceIntegrationTest` não eram falhas da persistência: os testes antigos contavam indistintamente os registros dos tópicos de negócio e de auditoria. Com a inclusão correta de `RecordChangedEvent`, a criação do colaborador passou a produzir dois registros na Outbox do agregado e a primeira inativação adiciona um evento de negócio e um de auditoria. As consultas agora separam os tópicos e preservam asserções positivas para ambos, incluindo a ausência de novos registros na inativação idempotente.

Em `MessagingAuditIntegrationTest`, os três grupos consumidores entraram em retentativa porque os caminhos comuns com `JdbcTemplate` passavam `Instant` sem tipo JDBC inferível pelo PostgreSQL 18: `processed_events` afeta todos os grupos e a persistência das tabelas `_log` repetia o mesmo problema. Os parâmetros temporais foram convertidos para `Timestamp`, com testes unitários sem Docker que capturam os argumentos enviados ao JDBC. Os DLTs também não estavam declarados no broker Testcontainers, como mostram as mensagens `UNKNOWN_TOPIC_OR_PARTITION`. A configuração exclusiva de teste passou a declarar os quatro tópicos do ADR-0004, incluindo ambos os DLTs. Não houve criação automática de tópicos em produção. A confirmação manual foi removida como simplificação segura: cada listener conclui somente depois do commit de `TransactionTemplate`, permitindo que o container confirme a mensagem em seguida.

O dump do Surefire mostrou a thread `scheduling-1` bloqueada em `KafkaProducer.waitOnMetadata` durante `TransactionalOutboxPublisher.publish`, enquanto o broker era finalizado. Foi configurado `spring.kafka.producer.properties.max.block.ms=5000`; assim, a indisponibilidade é convertida em falha recuperável da Outbox em prazo limitado, sem aumentar timeouts de teste ou de shutdown.

Os testes unitários relacionados, sem Docker, foram executados com `KafkaTestcontainersConfigurationTest`, `OutboxPropertiesTest`, `AuditOutboxEnvelopeSerializerTest`, `AuditHistoryConsumerTest`, `EmployeeOutboxEnvelopeSerializerTest`, `OutboxSerializationContextTest` e `ProcessedEventStoreTest`: 9 testes aprovados, zero falhas, zero erros, zero ignorados, `BUILD SUCCESS`, em 8,473 segundos. A primeira tentativa apresentou erro de importação no novo teste; a seguinte foi bloqueada pela impossibilidade de o Mockito anexar seu agente na JVM do sandbox. Os dublês locais substituíram Mockito, sem modificar a JVM ou o ambiente. As integrações PostgreSQL/Kafka não foram executadas no sandbox por instrução; a evidência detalhada foi atualizada em `docs/ai-sessions/0015-messaging-and-audit.md`.

O responsável então validou externamente os testes de integração afetados: `BUILD SUCCESS`, 9 testes aprovados, zero falhas, zero erros e zero ignorados, em 1min23s. Em seguida, os testes exclusivamente de persistência receberam `people-management.messaging.enabled=false`, que desabilita consumidores, tratamento de falhas Kafka e o agendamento do publicador, preservando a gravação transacional na Outbox. `MessagingAuditIntegrationTest` declara explicitamente `people-management.messaging.enabled=true`. O `LoggingProducerListener` fornecido ao `KafkaTemplate` foi configurado com `includeContents=false`, evitando a exposição de payloads em falhas de publicação. Os mesmos 9 testes sem Docker foram reexecutados após esses ajustes e aprovados em 8,824 segundos.

### 5.18. API REST e Swagger

`rest-api`, `automated-testing` e `engineering-review` 1.0.0 foram utilizados para implementar os endpoints obrigatórios e seus aliases, DTOs externos, validação estrutural, paginação, filtros, Problem Details RFC 9457, correlação por `X-Correlation-ID` e configuração OpenAPI. Os controllers dependem somente das portas de entrada; a correlação é propagada ao provedor utilizado pelos casos de uso. Foram acrescentadas ARCH-007 e ARCH-012 para impedir dependência REST de persistência e exposição de entidades JPA.

Os testes MockMvc exercitaram os endpoints obrigatórios, aliases, criação, inativação, listagem, busca, paginação e resposta de validação com correlação. A execução sem Docker de `PeopleManagementRestApiTest,DomainArchitectureTest` foi aprovada com 17 testes, zero falhas, zero erros e zero ignorados, em 12,846 segundos. A evidência está em `docs/ai-sessions/0016-rest-api.md`. Não foi criado commit da API REST.

### 5.19. Infraestrutura e salvaguardas de qualidade

Foram adicionados Dockerfile multi-stage com usuário não-root, Compose com PostgreSQL 18.1, Kafka 4.2.2 KRaft e aplicação, variáveis de ambiente, Actuator restrito a `health`, `info` e `metrics`, pipeline GitHub Actions e a matriz `docs/testing/requirements-traceability.md`. Maven passou a separar testes unitários/arquiteturais no Surefire e integrações no Failsafe; JaCoCo aplica os limites globais aprovados de 80% linhas e 70% ramificações, e Checkstyle e SpotBugs são executados em `verify`.

A execução offline inicial de `./mvnw ... test` foi bloqueada antes da compilação porque o cache isolado ainda não continha `maven-failsafe-plugin:3.5.6`. Nenhum acesso externo, instalação ou alteração do ambiente foi feita naquela tentativa. Após a atualização humana do cache, a validação externa de 2026-12-11 às 11:11:49 concluiu `BUILD SUCCESS` em 1min54s: 97 testes Surefire e 10 Failsafe (107 no total), zero falhas, erros ou ignorados; metas JaCoCo atendidas; zero violações bloqueantes Checkstyle; e zero ocorrências SpotBugs. A evidência está em `docs/ai-sessions/0017-delivery-quality.md` e `docs/ai-sessions/0018-spotbugs-quality-review.md`.

### 5.20. Finalização documental

O README, o catálogo das skills e a matriz de rastreabilidade foram consolidados a partir dos documentos normativos, código, configurações, migrations, sessões e relatórios existentes. A matriz declara explicitamente a ausência de teste dedicado para RF-010, sem fabricar cobertura. Nenhum comando Maven foi executado nesta atividade e nenhum commit da documentação final foi criado. A evidência está em `docs/ai-sessions/0019-documentation-final.md`.

### 5.21. Cobertura dedicada de RF-010

Após a consolidação documental, foi implementado o teste unitário dedicado `EmployeeEventLoggingConsumerTest.shouldLogStructuredMetadataWithoutEmployeePersonalData`. Ele usa dados sintéticos e captura o logger real para verificar `eventId`, `correlationId` e `eventType`, bem como a ausência do nome e e-mail contidos no payload. O comando direcionado foi aprovado com um teste, zero falhas, erros ou ignorados, em 9,748 segundos. A matriz foi atualizada e a evidência está em `docs/ai-sessions/0020-rf010-structured-log-test.md`.

### 5.22. Validação operacional em Docker Compose

O responsável validou externamente o ambiente Docker Compose em 2026-12-11. O Actuator respondeu `UP`; os seis endpoints obrigatórios foram exercitados com os códigos HTTP esperados; exclusão lógica e atualização de `updatedAt` foram confirmadas. Foram informadas as contagens de auditoria e histórico: `departments_log` 1, `positions_log` 1, `employees_log` 2, `employee_events` 2 e `employee_events_log` 2. A Outbox apresentou 8 eventos `PUBLISHED` e nenhum pendente. A evidência está em `docs/ai-sessions/0021-compose-operational-validation.md`.

### 5.23. Avaliação complementar da utilização de IA

As oito skills, evidências históricas e avaliações de domínio foram consolidadas em `docs/skills/evaluation/prompt-evaluation.md`, `token-and-cost-analysis.md` e `skill-evolution.md`. Dois prompts históricos satisfatórios e o par histórico `continue`/reformulação foram avaliados sem criar experimento adicional. A leitura autorizada de JSONL locais do Codex identificou três sessões do projeto com contadores cumulativos, cujo subtotal verificável é 65.848.234 tokens sem dupla contagem; o detalhamento, limites de cobertura e custo indisponível estão em `token-and-cost-analysis.md`. A reanálise temporal dos mesmos registros estimou entre 14h57m39s (limite de inatividade de 5 minutos) e 16h01m04s (limites de 10 e 15 minutos) de atividade observável, explicitamente sem equivaler esse intervalo a horas exatas trabalhadas. Os dados não são particionados por prompt ou skill, não demonstram o consumo integral do projeto e não permitem inferir superioridade da skill `domain-modeling` 1.1.0. A evidência da atividade está em `docs/ai-sessions/0022-ai-usage-complementary-evaluation.md`.

### 5.24. Autoria declarada e supervisão humana

Segundo estimativa declarada pelo responsável pelo projeto, **100% do código da aplicação foi produzido por inteligência artificial**. Trata-se de uma declaração humana sobre o processo de autoria, não de uma medição automatizada por linha, arquivo ou ferramenta de proveniência. A geração foi delegada à IA, mas a responsabilidade técnica permaneceu humana: o responsável definiu ou aprovou requisitos, regras de negócio, decisões arquiteturais e critérios de aceitação; leu, auditou, revisou e validou todo o código produzido. As intervenções registradas neste diário incluem identificação de problemas, correções de decisões técnicas e orientação da implementação. Nenhum resultado foi aceito somente por ter sido produzido pela IA.

As validações registradas incluem testes unitários, arquiteturais, HTTP/funcionais e de integração. A validação externa final de 2026-12-11 concluiu `clean verify` com `BUILD SUCCESS` em 1min54s, 97 testes Surefire e 10 Failsafe aprovados (107 no total), zero falhas, erros ou ignorados, metas JaCoCo atingidas, zero violações bloqueantes no Checkstyle e zero ocorrências no SpotBugs. JaCoCo, Checkstyle e SpotBugs foram usados como mecanismos automatizados de cobertura e qualidade; os avisos não bloqueantes já documentados do Checkstyle não foram ocultados. A validação operacional humana em Docker Compose confirmou Actuator `UP`; cadastros com HTTP 201, listagem e pesquisa com HTTP 200 e inativação com HTTP 204; exclusão lógica e `updatedAt`; PostgreSQL e Kafka operacionais; `departments_log` com 1 registro, `positions_log` com 1, `employees_log` com 2, `employee_events` com 2 e `employee_events_log` com 2; e Outbox com 8 eventos `PUBLISHED` sem pendências. O responsável também declarou a execução bem-sucedida da integração contínua no GitHub; não há, nesta atividade, métricas adicionais de execução do CI a registrar.

A reanálise dos mesmos JSONL separou o ciclo de tarefa observado do esforço humano: 56 ciclos terminais, sem sobreposição, somaram 14h19m10s de atividade de IA/orquestrador. Esse valor inclui geração, ferramentas, espera e agendamento, portanto não mede processamento puro do modelo. Os prompts, aprovações e intervenções comprovam participação humana, mas não têm duração suficiente para estimar esforço humano mínimo, provável ou máximo. As lacunas curtas entre ciclos variam de 45m29s (limite de 5 minutos) a 1h55m57s (limites de 10 e 15 minutos) e são somente transições potenciais, não horas humanas. Durações de validações externas são tempo de ferramentas e foram mantidas fora desse cálculo. Metodologia e limitações estão em `docs/skills/evaluation/token-and-cost-analysis.md`.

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

A ocorrência histórica `continue` e sua reformulação integral estão avaliadas em `docs/skills/evaluation/prompt-evaluation.md`. A avaliação distingue o resultado observado da retomada e as métricas que não puderam ser atribuídas a esse par de prompts. As sugestões de configuração descritas na subseção 6.2.1 continuam sendo evidências distintas.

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
| Tempo total aproximado | Não mensurado de forma fundamentada: os JSONL preservam janelas de sessão, mas não distinguem processamento da IA, espera e intervenção humana. |
| Tempo dedicado à revisão humana | Não mensurado: não há apontamento de duração por intervenção. |
| Percentual de código funcional escrito por agentes | 100% — estimativa declarada pelo responsável pelo projeto; não resulta de medição automatizada de autoria por linha ou arquivo. |
| Custo estimado de utilização | Não mensurado |
| Consumo de tokens | Subtotal verificável de 65.848.234 tokens em três JSONL identificados; não representa comprovadamente o total integral do projeto. |
| ADRs elaborados | 8 |
| Versão do PRD | 1.1.0 |
| Versão da especificação técnica | 1.0.0 |
| Skills próprias criadas | 8 |
| Skills próprias avaliadas | 1; DM-EVAL-001 aprovado, DM-EVAL-002 e DM-EVAL-007 parciais |
| Intervenções no planejamento inicial | 3 |
| Intervenções no planejamento de implementação | 1 |
| Intervenções técnicas sobre implementação | 1 |
| Intervenções de configuração e preparação do ambiente | 3 |
| Total de intervenções registradas | 8 |
| Atividades registradas com agente livre após o planejamento inicial | 1 |
| Versão do Codex CLI registrada | 0.175.0 |
| Skills próprias utilizadas | 8 |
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
| 2026-12-09 | Implementação de EmailAddress | Skill `domain-modeling` 1.0.0 utilizada; intervenção humana refinou a validação antes da implementação; DM-EVAL-001 integral sem aprovação formal, DM-EVAL-002 e DM-EVAL-007 parciais sem aprovação formal |
| 2026-12-09 | Revisão independente de EmailAddress | Refinamento humano do limite de 64 caracteres da parte local e correção das lacunas de cobertura; execução Maven externa anterior às correções registrada como evidência histórica |
| 2026-12-09 | Cache Maven isolado no sandbox | Intervenção humana criou `.maven-cache/`, excluiu `.locks` e adicionou o cache ao `.gitignore`; testes refinados aprovados em modo offline |
| 2026-12-09 | Suíte completa fora do sandbox | Execução humana de `./mvnw -o clean test`: 13 testes aprovados; pendências técnicas preexistentes registradas sem atribuição ao EmailAddress |
| 2026-12-09 | Intervenções INT-006 a INT-008 | Registro da deficiência de planejamento, do refinamento técnico e da solução humana para o cache Maven isolado |
| 2026-12-09 | Evolução da skill domain-modeling 1.1.0 | Skill nativa `skill-creator` utilizada; protocolo comparativo controlado definido e não executado; histórico da 1.0.0 preservado |
| 2026-12-10 | Criação das sete skills restantes do ADR-0008 | Sete skills 1.0.0 criadas com a skill nativa `skill-creator`; ainda não utilizadas nem avaliadas |
| 2026-12-10 | Camada de domínio completa | `domain-modeling` 1.1.0 e `automated-testing` 1.0.0 utilizados; 45 testes unitários aprovados; verificações completas bloqueadas pelo Docker indisponível no sandbox |
| 2026-12-10 | Revisão independente da camada de domínio | `engineering-review` 1.0.0 utilizada; evidência externa de `clean verify` aprovada com 46 testes; dois problemas concretos registrados |
| 2026-12-10 | Correção dos achados da revisão de domínio | Eventos restringidos e ARCH-001 a ARCH-004 implementadas; validação externa aprovada com 54 testes |
| 2026-12-10 | Camada de aplicação | `application-use-case` 1.0.0 e `automated-testing` 1.0.0 utilizados; 14 testes direcionados aprovados; suíte completa bloqueada somente pelo Docker indisponível no sandbox |
| 2026-12-10 | Revisão da camada de aplicação | `engineering-review`, `application-use-case` e `automated-testing` utilizados; desempate de ordenação e ARCH-005, ARCH-006, ARCH-011 corrigidos; 26 testes direcionados aprovados |
| 2026-12-10 | Persistência, migrations e Outbox | `persistence-and-migrations` 1.0.0 e `automated-testing` 1.0.0 utilizados; migrations V1–V6, adaptadores JPA e Outbox transacional implementados; 29 testes sem Docker aprovados; integração PostgreSQL compilada e não executada por instrução |
| 2026-12-10 | Correção da integração PostgreSQL e Outbox | `engineering-review`, `persistence-and-migrations` e `automated-testing` utilizados; binding JDBC de Instant corrigido sem enfraquecer teste; migration V7 completa envelope ADR-0004; 29 testes sem Docker aprovados |
| 2026-12-10 | Correção da serialização da Outbox | `persistence-and-migrations`, `messaging-and-outbox` e `automated-testing` utilizados; JSON manual substituído por Jackson, contrato ADR-0004 testado por desserialização; 32 testes sem Docker aprovados |
| 2026-12-10 | Correção da injeção Jackson da Outbox | `engineering-review` e `automated-testing` utilizados; dependência direta Jackson 2 removida, serializador alinhado ao `JsonMapper` Jackson 3 do Spring Boot 4.1.3 e contexto de produção isolado aprovado; 33 testes sem Docker aprovados |
| 2026-12-10 | Validação externa da persistência | Responsável executou `clean verify` externamente: 91 testes aprovados, sem falhas, erros ou ignorados, em 50,920 segundos |
| 2026-12-10 | Mensageria e auditoria assíncrona | Cinco skills utilizadas; publicação Outbox, consumidores idempotentes, snapshots e DLT implementados; ciclo modular identificado pela revisão e corrigido; 36 testes sem Docker aprovados |
| 2026-12-11 | Correção da validação externa de mensageria | Relatórios de 95 testes revisados; contagens separadas por tópico, bindings JDBC temporais corrigidos, confirmação Kafka após commit, tópicos Testcontainers declarados e bloqueio de metadados do produtor limitado; 9 testes sem Docker aprovados |
| 2026-12-11 | Validação externa e isolamento de testes de mensageria | Responsável validou 9 testes de integração em 1min23s; Kafka isolado dos testes de persistência, mantido habilitado nos testes de mensageria e listener de produção configurado para não registrar payloads |
| 2026-12-11 | API REST e Swagger | Endpoints versionados e aliases, DTOs, validação, Problem Details, correlação, OpenAPI e ARCH-007/ARCH-012 implementados; 17 testes HTTP e arquiteturais aprovados; sem commit |
| 2026-12-11 | Revisão SpotBugs e qualidade | `engineering-review` e `automated-testing` utilizados; 14 alertas `EI_EXPOSE_REP2` de colaboradores Spring foram confirmados individualmente como falsos positivos e receberam supressões locais com justificativa; Surefire corrigido para não executar o teste Testcontainers; ramos de paginação e resultados passaram a ter testes e JaCoCo aplica os limites por pacote do ADR-0007; `verify -DskipITs` aprovou 97 testes e SpotBugs; advertência JaCoCo incremental e 3.212 avisos Checkstyle registrados como pendências sem supressão ou redução de critério |
| 2026-12-11 | Validação externa de infraestrutura | Responsável executou `clean verify`: 107 testes (97 Surefire e 10 Failsafe) aprovados, metas JaCoCo atendidas, zero violações bloqueantes Checkstyle e zero ocorrências SpotBugs, em 1min54s |
| 2026-12-11 | Documentação final | README, catálogo de skills, matriz de rastreabilidade e evidências consolidados a partir de fontes verificáveis; lacuna de teste dedicada para RF-010 declarada; nenhum Maven executado e nenhum commit da documentação final criado |
| 2026-12-11 | Teste dedicado RF-010 | `automated-testing` utilizada; log estruturado do consumidor de eventos exercitado com payload sintético, verificando metadados permitidos e ausência de nome/e-mail; teste isolado aprovado |
| 2026-12-11 | Validação operacional Docker Compose | Evidência humana externa registrada: Actuator `UP`, seis endpoints obrigatórios com códigos esperados, exclusão lógica e `updatedAt` confirmados, tabelas de histórico preenchidas e Outbox sem pendências |
| 2026-12-11 | Avaliação complementar de IA | Oito skills e evidências consolidadas; prompts históricos e reformulação avaliados; três JSONL locais produziram subtotal verificável de tokens, sem custo ou atribuição por prompt/skill; nenhuma conclusão quantitativa não suportada ou experimento adicional fabricado |


# Registro de engenharia — avaliação comparativa de `domain-modeling`

Em 2026-12-10, foi realizada uma avaliação independente, baseada exclusivamente em `protocol.md` e nas evidências preservadas das execuções 1.0.0 e 1.1.0. Foram revisados planos, esclarecimentos e aprovação humana, diffs, testes próprios, teste-oráculo e sessões brutas; nenhum teste foi reexecutado e nenhuma versão avaliada foi modificada.

Resultados observados: ambas as versões executaram seus testes próprios com sucesso (1.0.0: 11; 1.1.0: 9), mas o oráculo falhou em `-ab/abc`. As duas identificaram e receberam decisão apenas sobre `admin`; não solicitaram decisão sobre posição ou repetição de hífen e sublinhado, e os regex implementados aceitaram essas formas. Pela rubrica original, ambas receberam 9,0/12,0 e não atendem ao mínimo de planejamento.

A skill 1.1.0 introduz instruções mais explícitas para registrar ambiguidades, separar invariantes e solicitar aprovação antes de codificá-las. Nesta execução, porém, não houve melhoria observável: a omissão, o comportamento funcional contra o oráculo e a pontuação foram os mesmos. A comparação não sustenta superioridade, pois também faltam evidências completas dos controles de isolamento e da identidade da base inicial exigidos pelo protocolo.
