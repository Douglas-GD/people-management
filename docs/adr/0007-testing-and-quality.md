# ADR-0007 — Estratégia de testes e garantia de qualidade

- **Status:** Aceito
- **Data:** 2026-12-09
- **Responsável:** Douglas Deschamps

## 1. Contexto

O People Management deverá possuir mecanismos automatizados para garantir a qualidade funcional, estrutural e arquitetural do software.

A especificação original exige testes unitários, testes de integração com banco de dados real, testes de publicação e consumo de eventos e sugere cobertura mínima de 80%.

Considerando a participação de agentes de inteligência artificial no desenvolvimento, a estratégia de qualidade não deverá depender exclusivamente da revisão humana ou dos testes produzidos pelo próprio agente responsável pela implementação.

## 2. Objetivos

- Garantir a correção das regras de negócio.
- Preservar os limites arquiteturais.
- Detectar regressões.
- Garantir a integridade dos dados.
- Verificar os contratos da API.
- Garantir a confiabilidade do processamento assíncrono.
- Validar o mecanismo de auditoria.
- Permitir a evolução segura do sistema.
- Impedir que desenvolvedores ou agentes introduzam alterações incompatíveis com os padrões estabelecidos.

## 3. Tecnologias adotadas

| Tecnologia | Responsabilidade |
|---|---|
| JUnit Jupiter | Execução de testes automatizados |
| Mockito | Simulação controlada de dependências |
| AssertJ | Asserções expressivas |
| Testcontainers | Execução de dependências reais em containers |
| MockMvc | Testes da interface HTTP |
| ArchUnit | Verificação das regras arquiteturais |
| JaCoCo | Medição de cobertura de código |
| Checkstyle | Verificação de padrões de código |
| SpotBugs | Análise estática de possíveis defeitos |
| Maven Surefire | Execução dos testes unitários |
| Maven Failsafe | Execução dos testes de integração |
| GitHub Actions | Integração contínua |

As versões das ferramentas deverão ser compatíveis com Java 21 e com a versão adotada do Spring Boot.

## 4. Alternativas consideradas

### 4.1. Revisão manual como mecanismo principal

**Vantagens:**

- Flexibilidade na avaliação.
- Capacidade de identificar problemas semânticos e decisões inadequadas.

**Desvantagens:**

- Dependência da disponibilidade dos revisores.
- Possibilidade de inconsistência entre revisões.
- Dificuldade de detectar regressões sistematicamente.
- Escalabilidade limitada.

### 4.2. Cobertura de código como indicador exclusivo

**Vantagens:**

- Indicador quantitativo.
- Facilidade de automatização.

**Desvantagens:**

- Cobertura não garante correção.
- Testes podem executar código sem verificar seu comportamento.
- Não garante conformidade arquitetural.
- Pode incentivar a criação de testes sem valor funcional.

### 4.3. Estratégia combinada de qualidade

Combinação de testes comportamentais, testes de integração, testes arquiteturais, análise estática, cobertura de código e revisão humana.

**Vantagens:**

- Verificação complementar em diferentes níveis.
- Maior capacidade de detectar regressões.
- Redução da dependência de verificações manuais.
- Adequação ao desenvolvimento com agentes de inteligência artificial.

**Desvantagens:**

- Maior esforço inicial de configuração.
- Necessidade de manutenção dos testes e das ferramentas de análise.

## 5. Decisão

Adotar uma estratégia combinada de garantia de qualidade, utilizando mecanismos automatizados e revisão humana.

Nenhum indicador isolado deverá ser considerado suficiente para comprovar a qualidade de uma implementação.

## 6. Níveis de testes

### 6.1. Testes unitários de domínio

Deverão executar sem inicialização do Spring Boot e sem dependências externas.

Responsabilidades:

- Validação das entidades.
- Validação dos objetos de valor.
- Verificação das invariantes.
- Transições de estado.
- Geração de eventos de domínio.
- Normalização de dados.
- Comportamento dos serviços de domínio.
- Controle temporal.
- Reconstituição dos agregados.

Deverão utilizar instâncias reais dos componentes de domínio sempre que possível.

### 6.2. Testes unitários de aplicação

Deverão verificar a execução dos casos de uso e a coordenação das operações.

Responsabilidades:

- Execução dos fluxos de sucesso.
- Tratamento de violações de regras de negócio.
- Verificação das dependências necessárias.
- Coordenação da persistência.
- Coordenação dos eventos.
- Tratamento de recursos inexistentes.
- Tratamento de duplicidades.

As portas de saída poderão ser substituídas por mocks, stubs ou implementações de teste.

### 6.3. Testes da interface HTTP

Deverão verificar os contratos externos da API.

Responsabilidades:

- Endpoints obrigatórios.
- Códigos HTTP.
- Serialização e desserialização.
- Validação das requisições.
- Paginação.
- Ordenação.
- Filtros.
- Respostas de erro.
- Identificadores de correlação.
- Compatibilidade entre endpoints versionados e não versionados.

### 6.4. Testes de integração com PostgreSQL

Deverão utilizar PostgreSQL real por meio do Testcontainers.

Responsabilidades:

- Execução das migrations.
- Mapeamentos JPA.
- Restrições de unicidade.
- Integridade referencial.
- Controle temporal.
- Concorrência.
- Atomicidade das transações.
- Persistência da Outbox.
- Persistência da auditoria.

O H2 não deverá substituir o PostgreSQL na validação de comportamentos específicos do banco de dados adotado.

### 6.5. Testes de integração com Kafka

Deverão utilizar Apache Kafka real por meio do Testcontainers.

Responsabilidades:

- Publicação de eventos.
- Consumo de eventos.
- Contratos de serialização.
- Chaves de particionamento.
- Ordenação.
- Reprocessamento.
- Idempotência.
- Recuperação de falhas.
- Encaminhamento ao Dead Letter Topic.

### 6.6. Testes de ponta a ponta

Deverão verificar fluxos completos envolvendo a API, o PostgreSQL, a Outbox, o Kafka e os consumidores.

Deverão priorizar os fluxos críticos de negócio e auditoria.

Não deverão substituir os testes unitários ou de integração especializados.

## 7. Organização dos testes

Os testes deverão reproduzir a organização modular do código-fonte.

Estrutura de referência:

    src/test/java/com/douglasgd/peoplemanagement/
    ├── employee/
    ├── department/
    ├── position/
    ├── audit/
    ├── shared/
    ├── architecture/
    └── e2e/

Convenções de nomenclatura:

| Sufixo | Finalidade |
|---|---|
| Test | Testes unitários |
| IT | Testes de integração |
| E2EIT | Testes de ponta a ponta |

Os testes arquiteturais serão executados juntamente com os testes unitários.

## 8. Convenções de escrita dos testes

Os testes deverão utilizar nomes que expressem o comportamento esperado.

Exemplos:

    shouldCreateEmployeeWithActiveStatus
    shouldNormalizeEmailToLowercase
    shouldRejectDuplicatedEmail
    shouldNotPublishEventWhenEmployeeIsAlreadyInactive
    shouldPreserveEveryAuditedVersion

Sempre que apropriado, utilizar a organização Arrange, Act, Assert:

- Arrange: preparação do cenário.
- Act: execução da operação.
- Assert: verificação do resultado.

Os testes deverão ser independentes e determinísticos.

Não deverão depender da ordem de execução de outros testes.

## 9. Cobertura de código

A cobertura será medida utilizando JaCoCo.

Metas iniciais:

| Escopo | Cobertura de linhas | Cobertura de ramificações |
|---|---:|---:|
| Domínio | 95% | 90% |
| Aplicação | 90% | 85% |
| Projeto global | 80% | 70% |

Os limites serão verificados automaticamente na integração contínua.

A cobertura deverá considerar os testes unitários e de integração executados pelo processo completo de verificação.

Exclusões de cobertura deverão ser restritas a código comprovadamente gerado ou declarativo, mediante justificativa documentada.

Não será permitido reduzir artificialmente a cobertura exigida ou excluir componentes que contenham regras de negócio.

## 10. Cenários críticos obrigatórios

### 10.1. Colaboradores

- Cadastro válido.
- Cadastro com e-mail inválido.
- Cadastro com e-mail duplicado.
- Cadastro com diferentes capitalizações de um mesmo e-mail.
- Normalização de e-mail para letras minúsculas.
- Cadastro com departamento inexistente.
- Cadastro com cargo inexistente.
- Inativação de colaborador ativo.
- Inativação repetida.
- Inativação de colaborador inexistente.
- Listagem de colaboradores ativos e inativos.
- Busca por departamento.
- Combinação de filtros.

### 10.2. Departamentos

- Cadastro válido.
- Nome duplicado.
- Nome duplicado com diferenças de capitalização.
- Código de centro de custo duplicado.
- Rejeição de valores inválidos.

### 10.3. Cargos

- Cadastro válido.
- Rejeição de senioridade inválida.
- Duplicidade de título e senioridade.
- Cadastro de cargos com mesmo título e diferentes níveis.

### 10.4. Persistência e auditoria

- Preenchimento automático de createdAt e updatedAt.
- Imutabilidade de createdAt.
- Atualização de updatedAt após alteração efetiva.
- Preservação de updatedAt em operações sem alteração.
- Criação de registros de auditoria.
- Preservação de versões intermediárias.
- Reprocessamento sem duplicidade.
- Reversão de transações sem produção indevida de eventos.
- Ausência de recursividade na auditoria.
- Preservação dos dados originais nas tabelas históricas.

### 10.5. Mensageria

- Publicação de EmployeeCreatedEvent.
- Publicação de EmployeeStatusChangedEvent.
- Ausência de novos eventos em inativação repetida.
- Processamento do histórico de eventos.
- Processamento da auditoria.
- Indisponibilidade temporária do Kafka.
- Recuperação de eventos pendentes.
- Tratamento de mensagens duplicadas.
- Encaminhamento de mensagens inválidas ao Dead Letter Topic.

## 11. Testes arquiteturais

ArchUnit deverá verificar automaticamente as restrições estabelecidas nos ADRs arquiteturais.

Regras mínimas:

| ID | Restrição |
|---|---|
| ARCH-001 | Domínio não pode depender de Spring Boot ou Spring Framework. |
| ARCH-002 | Domínio não pode depender de JPA ou Hibernate. |
| ARCH-003 | Domínio não pode depender de Kafka. |
| ARCH-004 | Domínio não pode depender das camadas externas. |
| ARCH-005 | Aplicação não pode depender da infraestrutura. |
| ARCH-006 | Aplicação não pode depender dos adaptadores de entrada. |
| ARCH-007 | Controllers não podem acessar repositórios diretamente. |
| ARCH-008 | Entidades JPA devem permanecer na infraestrutura. |
| ARCH-009 | Não são permitidas dependências circulares entre módulos. |
| ARCH-010 | Módulos não podem acessar detalhes internos de outros módulos. |
| ARCH-011 | Casos de uso devem permanecer independentes de frameworks. |
| ARCH-012 | Interfaces externas não podem expor entidades JPA. |

As regras deverão ser evoluídas juntamente com as decisões arquiteturais.

Não será permitido desabilitar testes arquiteturais para acomodar uma implementação incompatível.

## 12. Análise estática e padrões de código

Checkstyle deverá verificar as convenções de código Java.

SpotBugs deverá identificar possíveis defeitos relacionados à implementação.

As configurações das ferramentas deverão ser versionadas no repositório.

Alertas relevantes deverão ser corrigidos ou possuir justificativa técnica específica.

Não será permitido desabilitar globalmente verificações apenas para permitir a aprovação do build.

## 13. Dados de teste

Todos os testes deverão utilizar dados sintéticos.

É proibido utilizar:

- Dados reais de colaboradores.
- Informações pessoais de terceiros.
- Credenciais de produção.
- Dados bancários.
- Tokens de acesso reais.
- Informações confidenciais.

Os testes deverão ser isolados de bancos de dados e serviços externos utilizados em produção.

## 14. Testes de processamento assíncrono

Os testes de operações assíncronas deverão utilizar mecanismos de espera condicionados ao resultado esperado, com limites de tempo definidos.

Pausas arbitrárias utilizando Thread.sleep não deverão ser utilizadas como estratégia padrão de sincronização.

Os testes deverão verificar a ocorrência efetiva do comportamento esperado.

Falhas intermitentes deverão ser investigadas e corrigidas, não simplesmente ignoradas ou mascaradas por novas tentativas automáticas de execução do teste.

## 15. Testes de concorrência

Deverão existir cenários que reproduzam operações concorrentes capazes de violar invariantes.

Exemplos:

- Cadastro simultâneo do mesmo e-mail.
- Cadastro simultâneo do mesmo departamento.
- Inativação simultânea do mesmo colaborador.
- Processamento simultâneo de eventos duplicados.
- Publicação concorrente de registros da Outbox.

Os resultados deverão demonstrar a preservação da integridade dos dados e a ausência de efeitos persistentes duplicados.

## 16. Verificação de falhas transacionais

Deverão ser implementados testes capazes de simular falhas em pontos relevantes do processamento.

Exemplos:

- Falha após persistência do registro principal, antes da confirmação da transação.
- Falha na gravação da Outbox.
- Falha durante a publicação no Kafka.
- Interrupção após publicação e antes da atualização da Outbox.
- Falha durante a persistência da auditoria.
- Falha após confirmação da transação do consumidor e antes da confirmação da mensagem.

Os testes deverão verificar atomicidade, recuperação e idempotência.

## 17. Rastreabilidade dos requisitos

Os requisitos do PRD deverão possuir correspondência com os cenários de teste.

A documentação deverá permitir identificar quais testes verificam cada requisito funcional, regra de negócio e regra de auditoria.

Exemplo:

| Requisito | Cenário |
|---|---|
| RF-002 | Cadastro de colaborador |
| RN-003 | Normalização e unicidade de e-mail |
| RN-006 | Inativação idempotente |
| RA-008 | Preservação de versões intermediárias |
| RA-011 | Recuperação de falhas no processamento da auditoria |

A matriz completa de rastreabilidade deverá ser mantida em:

    docs/testing/requirements-traceability.md

## 18. Integração contínua

A integração contínua será implementada utilizando GitHub Actions.

Deverá ser executada em pull requests e alterações na branch principal.

Etapas mínimas:

1. Obter o código-fonte.
2. Configurar Java 21.
3. Restaurar o cache de dependências Maven.
4. Compilar o projeto.
5. Executar análise estática.
6. Executar testes unitários.
7. Executar testes arquiteturais.
8. Executar testes de integração.
9. Executar testes de ponta a ponta.
10. Verificar a cobertura.
11. Gerar relatórios de testes.
12. Validar a construção da aplicação.

Os relatórios relevantes deverão ser disponibilizados como artefatos da execução.

## 19. Comandos de verificação

Execução dos testes unitários e arquiteturais:

    ./mvnw test

Verificação completa, incluindo testes de integração:

    ./mvnw clean verify

Construção do artefato:

    ./mvnw package

O comando clean verify deverá constituir o principal mecanismo de validação local antes da integração das alterações.

A configuração Maven deverá garantir que as verificações previstas sejam efetivamente executadas.

## 20. Critérios de qualidade para integração

Uma alteração somente deverá ser considerada apta para integração quando:

- O código compilar.
- Os testes relevantes estiverem aprovados.
- Os testes arquiteturais estiverem aprovados.
- Os limites de cobertura forem atendidos.
- As verificações obrigatórias de análise estática estiverem aprovadas.
- As migrations estiverem válidas.
- Os contratos existentes forem preservados.
- A documentação afetada estiver atualizada.
- A revisão humana tiver sido realizada.

Quando suportado pela configuração do repositório, a branch principal deverá ser protegida contra integração de alterações com verificações obrigatórias pendentes ou reprovadas.

## 21. Verificação independente do código produzido por agentes

Os testes produzidos pelo agente responsável pela implementação não deverão constituir a única evidência de correção.

A verificação deverá incluir:

- Comparação com os requisitos originais.
- Revisão das asserções dos testes.
- Verificação de cenários negativos.
- Testes independentes derivados da especificação.
- Execução das salvaguardas arquiteturais.
- Análise dos efeitos persistentes.
- Revisão humana dos fluxos críticos.

Sempre que apropriado, um agente distinto poderá auxiliar na revisão, sem substituir a responsabilidade humana pela aprovação.

## 22. Validação das skills

As skills utilizadas pelos agentes deverão possuir cenários de avaliação reproduzíveis.

A avaliação deverá verificar se os resultados produzidos respeitam:

- As regras arquiteturais.
- As convenções de nomenclatura.
- Os contratos da API.
- As invariantes de domínio.
- As garantias transacionais.
- As exigências de auditoria.
- As restrições de segurança.
- Os critérios de qualidade.

As avaliações deverão ser repetidas quando houver alterações relevantes nas skills ou nas decisões arquiteturais.

Os resultados deverão ser documentados.

A estratégia detalhada de avaliação será definida no ADR referente à engenharia com agentes de inteligência artificial.

## 23. Restrições para agentes de IA

Agentes não deverão:

- Remover testes para permitir a aprovação do build.
- Reduzir limites de cobertura sem autorização.
- Alterar asserções apenas para acomodar resultados incorretos.
- Desabilitar verificações arquiteturais.
- Ocultar falhas de compilação.
- Introduzir dependências de produção nos testes unitários.
- Utilizar dados pessoais reais.
- Modificar critérios de qualidade sem aprovação.
- Declarar testes aprovados sem executá-los.

Falhas identificadas deverão ser reportadas com evidências verificáveis.

## 24. Definition of Done

Uma funcionalidade será considerada concluída quando:

- Atender aos requisitos associados.
- Respeitar as decisões arquiteturais.
- Possuir testes adequados.
- Preservar os contratos existentes.
- Atender às regras de persistência e auditoria.
- Possuir documentação atualizada.
- Passar pelas verificações automatizadas.
- Ser compreendida e validada pelo responsável humano.

Código funcional, isoladamente, não será considerado uma entrega concluída.

## 25. Consequências

A estratégia aumentará o esforço inicial de configuração e desenvolvimento.

Em contrapartida, reduzirá o risco de regressões, inconsistências arquiteturais e falhas introduzidas por alterações humanas ou automatizadas.

Os testes e as salvaguardas deverão evoluir continuamente juntamente com o sistema.

Os indicadores de cobertura deverão ser interpretados como mecanismos complementares de qualidade, e não como comprovação isolada de correção.

## 26. Participação da inteligência artificial

A inteligência artificial auxiliou na definição dos níveis de testes, critérios de cobertura, salvaguardas arquiteturais, análise estática, rastreabilidade e integração contínua.

Os critérios foram propostos considerando os requisitos originais do desafio e as decisões arquiteturais anteriormente estabelecidas.

As decisões complementares deverão ser revisadas pelo responsável pelo projeto.

## 27. Referências

- docs/prd.md
- docs/adr/0001-modular-monolith.md
- docs/adr/0002-hexagonal-architecture.md
- docs/adr/0003-persistence-and-audit.md
- docs/adr/0004-messaging-and-event-contracts.md
- docs/adr/0005-domain-modeling.md
- docs/adr/0006-rest-api-contracts.md
- Especificação original do desafio técnico.