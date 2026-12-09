# ADR-0008 — Engenharia de software com agentes de inteligência artificial

- **Status:** Aceito
- **Data:** 2026-12-09
- **Responsável:** Douglas Deschamps

## 1. Contexto

O People Management será desenvolvido utilizando agentes de inteligência artificial como ferramentas de apoio à engenharia de software.

A especificação original do desafio estabelece que a avaliação considera tanto o software entregue quanto o kit de engenharia com agentes que o acompanha.

O desenvolvimento deverá ser orientado por especificações, decisões arquiteturais, skills reutilizáveis e mecanismos automatizados de garantia de qualidade.

A utilização de inteligência artificial não transfere ao agente a responsabilidade técnica pelas decisões ou pelos resultados da implementação.

## 2. Objetivos

- Garantir consistência nas implementações realizadas por agentes.
- Reduzir a necessidade de repetição de instruções.
- Preservar as decisões arquiteturais.
- Garantir rastreabilidade das alterações.
- Automatizar verificações de qualidade.
- Facilitar a evolução do sistema por outros desenvolvedores.
- Permitir a substituição ou evolução das ferramentas de inteligência artificial.
- Reduzir a exposição de informações sensíveis.
- Garantir que o responsável humano compreenda e consiga defender tecnicamente o software entregue.

## 3. Alternativas consideradas

### 3.1. Desenvolvimento exclusivamente humano

**Vantagens:**

- Controle direto sobre a implementação.
- Menor dependência de ferramentas externas.

**Desvantagens:**

- Maior esforço em atividades repetitivas.
- Menor aproveitamento de mecanismos de automação.
- Não contempla integralmente os objetivos de engenharia com agentes estabelecidos no desafio.

### 3.2. Desenvolvimento orientado por prompts isolados

Utilização de agentes mediante instruções específicas fornecidas a cada interação.

**Vantagens:**

- Baixo esforço inicial de configuração.
- Flexibilidade para atividades pontuais.

**Desvantagens:**

- Repetição de instruções.
- Inconsistência entre sessões.
- Dependência excessiva do contexto da conversa.
- Dificuldade de reproduzir resultados.
- Maior risco de violações arquiteturais.

### 3.3. Desenvolvimento orientado por especificações e skills

Utilização de documentos versionados, regras arquiteturais, skills especializadas e verificações automatizadas.

**Vantagens:**

- Consistência entre sessões e agentes.
- Rastreabilidade das decisões.
- Reutilização de conhecimento.
- Maior controle sobre a qualidade.
- Facilidade de integração de novos desenvolvedores.
- Menor dependência de uma ferramenta específica.

**Desvantagens:**

- Maior esforço inicial de preparação.
- Necessidade de manutenção das skills.
- Necessidade de validação contínua dos resultados produzidos.

## 4. Decisão

Adotar desenvolvimento orientado por especificações, utilizando agentes especializados, skills reutilizáveis e salvaguardas automatizadas.

O Codex será utilizado inicialmente como agente de desenvolvimento.

O ChatGPT será utilizado como ferramenta complementar de planejamento, discussão arquitetural, aprendizado e revisão técnica.

As ferramentas poderão ser substituídas ou complementadas sem alteração dos princípios estabelecidos neste documento.

## 5. Hierarquia das especificações

Os agentes deverão considerar as seguintes fontes de orientação:

| Fonte | Responsabilidade |
|---|---|
| Especificação original | Requisitos obrigatórios do desafio https://gist.github.com/soamazyng/077201ba7c10a549f37419d308dbb0a2                 |
| docs/prd.md | Requisitos e regras de negócio aprovados |
| docs/adr/ | Decisões arquiteturais aprovadas |
| docs/spec.md | Especificação técnica consolidada |
| AGENTS.md | Instruções gerais de atuação dos agentes |
| Skills | Procedimentos especializados e reutilizáveis |
| Testes automatizados | Verificação executável dos comportamentos esperados |
| Código-fonte | Estado atual da implementação |

Caso sejam identificadas inconsistências entre essas fontes, o agente deverá interromper a atividade afetada e reportar a divergência.

O agente não deverá modificar requisitos ou decisões arquiteturais autonomamente para resolver conflitos.

## 6. Organização do kit de engenharia

Estrutura inicial proposta:

    people-management/
    ├── AGENTS.md
    ├── AI_USAGE.md
    ├── README.md
    ├── .agents/
    │   └── skills/
    │       ├── domain-modeling/
    │       │   └── SKILL.md
    │       ├── application-use-case/
    │       │   └── SKILL.md
    │       ├── persistence-and-migrations/
    │       │   └── SKILL.md
    │       ├── rest-api/
    │       │   └── SKILL.md
    │       ├── messaging-and-outbox/
    │       │   └── SKILL.md
    │       ├── audit-history/
    │       │   └── SKILL.md
    │       ├── automated-testing/
    │       │   └── SKILL.md
    │       └── engineering-review/
    │           └── SKILL.md
    └── docs/
        ├── prd.md
        ├── spec.md
        ├── adr/
        ├── ai-sessions/
        ├── skills/
        │   ├── README.md
        │   └── evaluation/
        └── testing/

A estrutura poderá evoluir conforme as necessidades identificadas durante a implementação.

A compatibilidade do diretório de skills com a versão instalada do agente deverá ser validada antes de sua utilização.

## 7. Instruções gerais dos agentes

O arquivo AGENTS.md deverá estabelecer as regras gerais de atuação.

Deverá conter:

- Contexto do projeto.
- Tecnologias utilizadas.
- Localização das especificações.
- Restrições arquiteturais.
- Convenções de código.
- Convenções de versionamento.
- Comandos de compilação e testes.
- Permissões e restrições.
- Critérios de conclusão.
- Procedimentos para tratamento de divergências.

As instruções gerais não deverão duplicar integralmente o conteúdo dos ADRs ou das skills.

Deverão referenciar os documentos responsáveis por cada assunto.

## 8. Skills iniciais

### 8.1. domain-modeling

**Responsabilidade:**

Implementar e evoluir entidades, agregados, objetos de valor, serviços e eventos de domínio.

**Referências principais:**

- ADR-0002
- ADR-0005

**Justificativa do recorte:**

As regras de negócio possuem responsabilidades e restrições diferentes das operações de persistência e comunicação externa.

### 8.2. application-use-case

**Responsabilidade:**

Implementar casos de uso, comandos, consultas e portas da aplicação.

**Referências principais:**

- ADR-0001
- ADR-0002
- ADR-0005

**Justificativa do recorte:**

Separar a coordenação dos fluxos de negócio da representação das invariantes do domínio.

### 8.3. persistence-and-migrations

**Responsabilidade:**

Implementar migrations, entidades JPA, repositórios, adaptadores de persistência e restrições de integridade.

**Referências principais:**

- ADR-0002
- ADR-0003
- ADR-0005

**Justificativa do recorte:**

Centralizar as convenções e garantias relacionadas à persistência, evitando divergências entre módulos.

### 8.4. rest-api

**Responsabilidade:**

Implementar controllers, contratos HTTP, validações, paginação, documentação OpenAPI e tratamento de erros.

**Referências principais:**

- ADR-0002
- ADR-0006

**Justificativa do recorte:**

Os contratos externos possuem requisitos próprios de compatibilidade e não deverão interferir nas regras internas do domínio.

### 8.5. messaging-and-outbox

**Responsabilidade:**

Implementar contratos de eventos, publicação assíncrona, Transactional Outbox, consumidores, reprocessamento e tratamento de falhas.

**Referências principais:**

- ADR-0003
- ADR-0004

**Justificativa do recorte:**

As garantias de entrega, ordenação, consistência transacional e recuperação de falhas devem ser tratadas de maneira consistente.

### 8.6. audit-history

**Responsabilidade:**

Implementar e validar os mecanismos de histórico de versões dos registros.

**Referências principais:**

- PRD — seção de auditoria
- ADR-0003
- ADR-0004

**Justificativa do recorte:**

A auditoria possui requisitos específicos de imutabilidade, preservação integral de versões, privacidade e ausência de recursividade.

Embora utilize a infraestrutura de mensageria, sua responsabilidade não se confunde com a publicação e entrega de eventos.

### 8.7. automated-testing

**Responsabilidade:**

Implementar testes unitários, de integração, arquiteturais, de contratos e de ponta a ponta.

**Referências principais:**

- ADR-0007
- PRD
- Especificação técnica

**Justificativa do recorte:**

A verificação dos comportamentos esperados deverá possuir critérios independentes dos detalhes utilizados para implementar as funcionalidades.

### 8.8. engineering-review

**Responsabilidade:**

Revisar alterações quanto à aderência aos requisitos, arquitetura, segurança, qualidade e critérios de conclusão.

**Referências principais:**

- PRD
- Especificação técnica
- Todos os ADRs aceitos

**Justificativa do recorte:**

A implementação e sua avaliação possuem objetivos diferentes.

Uma revisão independente poderá identificar pressupostos incorretos, lacunas de testes e violações não percebidas pelo agente implementador.

A revisão automatizada não substitui a aprovação humana.

## 9. Relacionamento entre as skills

As skills deverão possuir responsabilidades complementares.

| Skill | Relacionamento principal |
|---|---|
| domain-modeling | Fornece o modelo utilizado pelos casos de uso |
| application-use-case | Coordena domínio e portas |
| persistence-and-migrations | Implementa portas de persistência |
| rest-api | Disponibiliza casos de uso por HTTP |
| messaging-and-outbox | Implementa comunicação assíncrona |
| audit-history | Utiliza persistência e mensageria para preservar versões |
| automated-testing | Verifica os comportamentos e garantias das demais skills |
| engineering-review | Avalia a conformidade das alterações produzidas |

As skills não deverão reproduzir instruções pertencentes exclusivamente a outras especialidades.

Regras comuns deverão permanecer nos documentos compartilhados.

## 10. Estrutura de uma skill

Cada skill deverá possuir:

- Nome.
- Descrição.
- Condições de utilização.
- Objetivo.
- Documentos de referência.
- Informações necessárias para execução.
- Procedimento recomendado.
- Restrições.
- Critérios de aceitação.
- Comandos de verificação.
- Condições que exigem intervenção humana.

A documentação complementar deverá explicar:

- O problema que motivou sua criação.
- A justificativa de sua abrangência.
- Sua relação com outras skills.
- Sua relação com as decisões arquiteturais.
- Sua estratégia de evolução.
- Os resultados obtidos durante sua utilização.

As skills deverão referenciar os documentos normativos, evitando manter cópias independentes das regras de negócio.

## 11. Skills consideradas e não adotadas inicialmente

### 11.1. Skill específica para cada entidade

Não será criada inicialmente.

As regras de modelagem, persistência e exposição das entidades possuem padrões compartilhados.

A criação de skills individuais para Employee, Department e Position produziria duplicação de instruções.

### 11.2. Skill genérica de implementação CRUD

Não será criada inicialmente.

Operações genéricas de CRUD podem incentivar modelos anêmicos e ignorar comportamentos específicos de negócio.

### 11.3. Skill exclusiva de geração de documentação

Não será criada inicialmente.

A atualização da documentação deverá fazer parte dos critérios de conclusão das atividades que alterem requisitos, contratos ou decisões técnicas.

### 11.4. Skill de implantação em produção

Não será criada inicialmente.

O desafio não contempla a implantação em um ambiente bancário real.

A containerização e a execução local serão documentadas na especificação técnica.

### 11.5. Skill de administração autônoma do Git

Não será criada inicialmente.

Operações de integração, publicação e alteração do histórico deverão permanecer sob controle humano.

Essas decisões poderão ser reavaliadas caso necessidades concretas sejam identificadas.

## 12. Divisão de responsabilidades

| Atividade | Responsabilidade |
|---|---|
| Aprovação de requisitos | Humano |
| Aprovação de regras de negócio | Humano |
| Proposição arquitetural | Humano e agentes |
| Aprovação arquitetural | Humano |
| Elaboração de especificações | Humano e agentes |
| Elaboração de skills | Humano e agentes |
| Implementação de funcionalidades | Agentes, sob supervisão |
| Implementação de testes | Humano e agentes |
| Revisão técnica | Humano e agentes |
| Aprovação de alterações | Humano |
| Publicação do repositório | Humano |
| Defesa técnica da solução | Humano |

O agente poderá propor alternativas, identificar inconsistências e recomendar melhorias.

A aprovação final das decisões permanecerá sob responsabilidade humana.

## 13. Fluxo de desenvolvimento

Cada atividade deverá seguir um fluxo controlado.

1. Identificar o requisito ou problema.
2. Consultar a documentação aplicável.
3. Identificar a skill correspondente.
4. Delimitar o escopo da alteração.
5. Elaborar um plano de implementação.
6. Verificar as dependências e restrições.
7. Implementar a alteração.
8. Criar ou atualizar os testes necessários.
9. Executar as verificações automatizadas.
10. Revisar as diferenças no código.
11. Atualizar a documentação afetada.
12. Registrar evidências relevantes da atuação do agente.
13. Submeter a alteração à aprovação humana.
14. Registrar a alteração no Git.

O agente deverá evitar alterações não relacionadas ao escopo da atividade.

## 14. Permissões dos agentes

### 14.1. Operações permitidas

Dentro do ambiente de desenvolvimento autorizado:

- Leitura dos arquivos do projeto.
- Leitura das especificações e decisões arquiteturais.
- Criação e alteração de arquivos relacionados à atividade aprovada.
- Execução de comandos de compilação.
- Execução de testes automatizados.
- Execução de ferramentas de análise estática.
- Consulta ao estado e às diferenças do Git.
- Utilização de dependências locais de desenvolvimento previamente autorizadas.
- Produção de relatórios técnicos.

### 14.2. Operações que exigem aprovação humana

- Instalação de novas dependências.
- Acesso externo à rede quando não previamente autorizado.
- Execução fora do diretório autorizado.
- Alterações nas configurações de segurança.
- Alterações em requisitos ou ADRs aceitos.
- Alterações nos critérios obrigatórios de qualidade.
- Execução de operações destrutivas.
- Criação de commits.
- Publicação de branches.
- Criação ou integração de pull requests.
- Envio de informações para serviços externos.
- Acesso a credenciais.

### 14.3. Operações proibidas

- Acesso a ambientes produtivos do banco.
- Utilização de dados reais de colaboradores.
- Transferência de informações confidenciais para modelos.
- Exposição de credenciais.
- Alteração não autorizada do histórico Git.
- Desativação de mecanismos de segurança.
- Remoção de testes para ocultar falhas.
- Modificação de arquivos pessoais não relacionados ao projeto.
- Fabricação de evidências de execução.
- Fabricação de resultados de testes.
- Fabricação de intervenções humanas.

## 15. Isolamento do ambiente

Os agentes deverão operar preferencialmente em ambientes isolados, com acesso limitado ao diretório do projeto.

As dependências de execução deverão utilizar ambientes locais ou containers destinados ao desenvolvimento e aos testes.

O acesso à rede, ao sistema de arquivos e à execução de comandos deverá seguir o princípio do menor privilégio.

As permissões efetivas do agente deverão ser estabelecidas na configuração da ferramenta utilizada, não apenas por instruções textuais.

O arquivo AGENTS.md e as skills não constituem mecanismos de segurança suficientes por si mesmos.

## 16. Proteção de informações sensíveis

As seguintes informações nunca deverão ser enviadas aos modelos no contexto de um sistema bancário real:

- Dados pessoais reais de colaboradores.
- Documentos de identificação.
- Informações salariais.
- Informações bancárias.
- Credenciais de usuários.
- Senhas.
- Tokens de acesso.
- Chaves privadas.
- Certificados contendo material criptográfico privado.
- Dados de clientes.
- Informações estratégicas confidenciais.
- Conteúdo interno não autorizado.

O desenvolvimento deverá utilizar dados sintéticos.

Arquivos de configuração contendo segredos deverão permanecer fora do versionamento