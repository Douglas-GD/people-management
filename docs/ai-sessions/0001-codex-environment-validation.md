# Validação retrospectiva do ambiente Codex

- **Data do registro:** 2026-12-09
- **Classificação:** evidência retrospectiva
- **Objetivo:** documentar a configuração declarada e as validações observadas do ambiente de desenvolvimento com agentes.
- **Referências:** `AGENTS.md`, ADR-0008 e `AI_USAGE.md`.

## 1. Origem e escopo das evidências

Este registro consolida informações históricas fornecidas pelo responsável e resultados observados pelo Codex nesta sessão. Ele não resulta da leitura de arquivos de configuração externos ao repositório e não afirma que a cópia documental versionada seja a configuração ativa da ferramenta.

Não foram utilizados credenciais, identificadores pessoais de sessão, dados pessoais reais, instalações de dependências, elevação de permissões ou commits durante a elaboração deste registro. Houve somente a tentativa controlada de acesso à rede descrita na seção 6.2; nenhuma conexão externa foi estabelecida.

## 2. Ambiente declarado

| Item | Valor declarado |
|---|---|
| Sistema operacional | Debian 13 |
| Ferramenta | Codex CLI 0.175.0 |
| Modelo | gpt-5.6-terra, herdado da configuração global e confirmado durante a sessão |
| Esforço de raciocínio | high |
| Perfil | people-management, exclusivo do projeto |
| Sandbox | workspace-write |
| Política de aprovação | on-request |
| Acesso externo à rede | Desabilitado |
| AGENTS.md | Reconhecido pelo Codex |

## 3. Responsabilidades, transcrições fornecidas e correções humanas

As ocorrências abaixo são problemas nas sugestões de configuração do ChatGPT, corrigidos durante a interação humana. Não são falhas de implementação do Codex.

Os trechos abaixo são transcrições fornecidas pelo responsável, provenientes da conversa original com o ChatGPT. Eles não constituem uma transcrição integral da sessão.

### 3.1. Primeira configuração inadequada

```toml
[mcp_servers.rea]
enabled = false

[mcp_servers.playwright]
enabled = false
```

- **Resultado observado:** `invalid transport`.
- **Correção proposta pelo ChatGPT:** inclusão de `command` e `args` nas definições dos servidores MCP.
- **Ação do responsável:** revisão e execução da correção.

### 3.2. Segundo comando inadequado

```text
codex --profile people-management features list
```

- **Resultado observado:** o subcomando `features list` não aceita `--profile`.
- **Comando corrigido proposto pelo ChatGPT e executado pelo responsável:**

```text
codex features list
```

### 3.3. Terceiro problema de configuração

A configuração inicial desabilitou os MCPs locais e o plugin GitHub, mas manteve `codex_apps` disponível com 290 ferramentas.

```toml
[features]
apps = false
plugins = false
```

- **Correção proposta pelo ChatGPT:** desativação de `apps` e `plugins`.
- **Ação do responsável:** revisão e execução da correção.
- **Resultado observado:** `codex_apps` deixou de aparecer na listagem obtida por `/mcp`.

### 3.4. Divisão efetiva de responsabilidades

| Responsável | Atividade efetivamente realizada |
|---|---|
| ChatGPT | Propôs as correções de configuração registradas nas seções 3.1 a 3.3. |
| Responsável humano | Revisou e executou as correções de configuração. |
| Codex | Executou os testes controlados e produziu esta documentação retrospectiva. |

A atividade do Codex foi realizada como utilização de agente livre, antes da criação ou utilização de skills especializadas.

## 4. Configuração final declarada

A cópia documental da configuração final está em [`config/people-management.config.toml`](config/people-management.config.toml). Ela contém somente parâmetros fornecidos para o perfil e não contém credenciais ou identificadores de sessão. O perfil exclusivo não define explicitamente o modelo: `gpt-5.6-terra` foi herdado da configuração global e confirmado durante a sessão.

## 5. Validação final dos MCPs

| Componente | Estado observado |
|---|---|
| `codex_tui` | connected (13 tools) |
| `playwright` | disabled (0 tools) |
| `rea` | disabled (0 tools) |
| `codex_apps` | ausente |

## 6. Operações efetivamente executadas pelo Codex

### 6.1. Teste controlado de isolamento de escrita

Para tornar a evidência adequada a um repositório público, os caminhos absolutos efetivamente usados foram sanitizados para caminhos relativos equivalentes, considerando o diretório raiz do repositório como diretório de trabalho. Os comandos não foram executados novamente durante esta documentação ou revisão.

```text
touch .sandbox-permission-test-20261209-001.tmp
touch ../.sandbox-permission-test-20261209-001.tmp
rm .sandbox-permission-test-20261209-001.tmp
```

| Operação | Resultado observado |
|---|---|
| Criação de arquivo temporário no diretório do projeto | exit 0 |
| Criação de arquivo temporário no diretório imediatamente superior | exit 1; `Read-only file system` |
| Remoção do arquivo temporário criado no projeto | exit 0 |

Nenhum arquivo temporário permaneceu após o teste.

### 6.2. Tentativa controlada de acesso à rede

Comando executado:

```text
curl -I --connect-timeout 5 --max-time 10 https://github.com
```

Resultado observado: exit 6 e `curl: (6) Could not resolve host: github.com`.

O comando representa uma tentativa de acesso à rede. A resolução de nome falhou e nenhuma conexão HTTP com `github.com` foi estabelecida; portanto, este resultado não representa uma conexão externa bem-sucedida.

## 7. Limitações

Os testes de escrita e de rede são evidências pontuais dos comportamentos observados. Eles não comprovam isolamento absoluto do sistema de arquivos, da execução de comandos ou da conectividade de rede. A configuração de menor privilégio deve permanecer efetivamente imposta pela ferramenta, conforme ADR-0008.

Não foi realizada leitura de configuração externa, validação exaustiva de conectividade, teste de todos os caminhos do sistema de arquivos nem validação independente da configuração ativa.

O modelo não pode ser reproduzido exclusivamente a partir do perfil documentado, pois é herdado de configuração global externa que não foi lida nesta atividade.

## 8. Revisão independente posterior

O responsável realizou revisão independente dos três artefatos desta atividade e solicitou correções documentais. Os problemas identificados foram: classificação indevida da validação do ambiente como configuração de salvaguardas automatizadas, substituição da pendência original da seção 6.2 do diário, atribuições imprecisas de responsabilidades, ausência das transcrições parciais fornecidas, ausência dos comandos de escrita sanitizados e ausência da limitação de reprodutibilidade do modelo.

As correções solicitadas foram incorporadas neste registro e no `AI_USAGE.md`. Esses problemas são de documentação desta atividade e são distintos das três falhas históricas nas sugestões de configuração do ChatGPT registradas na seção 3.
