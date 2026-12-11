---
name: domain-modeling
description: Implementa e evolui agregados, entidades, objetos de valor, serviços e eventos de domínio quando regras de negócio, invariantes ou transições de estado devem permanecer independentes de frameworks e infraestrutura.
---

# Domain Modeling

**Versão:** 1.1.0

## Objetivo e escopo

Use esta skill para modelar ou alterar o núcleo de negócio dos módulos `employee`, `department` e `position`: agregados, entidades, identificadores tipados, objetos de valor, serviços de domínio, eventos de domínio, invariantes, transições de estado, controle temporal e reconstituição.

Consulte `docs/prd.md`, `docs/spec.md`, ADR-0001, ADR-0002, ADR-0005, ADR-0007 e ADR-0008 antes de alterar o domínio. Esses documentos são a fonte de verdade; esta skill não os substitui.

## Quando utilizar

Utilize quando uma atividade criar ou alterar:

- comportamento ou invariante de agregado;
- entidade ou identificador tipado;
- objeto de valor e sua validação ou normalização;
- serviço de domínio que represente política não pertencente a um único agregado;
- evento de domínio registrado por operação de negócio válida;
- transição de estado, regra temporal ou reconstituição de agregado.

## Quando não utilizar

Não utilize como skill principal para:

- casos de uso, comandos, consultas ou portas: `application-use-case`;
- JPA, migrations, repositórios, unicidade no banco ou mapeamento de reconstituição: `persistence-and-migrations`;
- Outbox, contratos de integração, Kafka ou publicação de mensagens: `messaging-and-outbox`;
- histórico persistido e processamento assíncrono de auditoria: `audit-history`;
- controllers, DTOs, validação HTTP ou OpenAPI: `rest-api`;
- testes de integração, arquiteturais ou revisão independente: `automated-testing` e `engineering-review`.

As skills referidas podem ainda não estar implementadas. Nesse caso, mantenha o escopo no domínio e registre a dependência ou solicite orientação humana quando necessário.

## Procedimento

1. Identifique os requisitos e o agregado responsável. Antes de modelar, registre as regras encontradas como requisito normativo, padrão técnico aplicável ou ponto ambíguo. Não distribua uma invariante entre entidades ou módulos sem justificativa normativa.
2. Para cada ponto ambíguo ou restrição não explicitada nos documentos normativos, apresente a lacuna e solicite aprovação humana antes de codificá-la. Não converta uma preferência técnica ou um caso anterior em regra geral.
3. Modele conceitos com significado próprio ou risco de ambiguidade como objetos de valor imutáveis. Use identificadores tipados para referências entre agregados.
4. Para objetos de valor, identifique separadamente as invariantes de presença, normalização, formato, limites de cada componente e limites compostos do valor completo. Confirme que as invariantes não se contradizem antes de implementar.
5. Expresse alterações por comportamentos com intenção de negócio; não exponha setters públicos genéricos.
6. Garanta invariantes no construtor, método de criação e comportamentos de alteração. Referencie outros agregados somente por identificador.
7. Trate transições de estado explicitamente. Uma operação idempotente não deve alterar tempo nem registrar evento se não houver alteração efetiva.
8. Receba o tempo por fonte controlável ou valor explícito compatível com o contexto. Preserve `createdAt` e altere `updatedAt` somente em mudanças efetivas.
9. Registre eventos de domínio imutáveis apenas após fatos de negócio válidos. O domínio registra eventos; a aplicação coordena sua recuperação e persistência transacional.
10. Forneça uma reconstituição explícita para estados existentes, preservando o estado e sem registrar novos eventos.
11. Crie ou atualize testes unitários de domínio com dados sintéticos, sem inicializar Spring Boot ou recursos externos. Ao testar uma invariante, mantenha válidas as demais; para um limite composto, mantenha válidos os limites individuais. Registre a origem de cada restrição aprovada.

## Restrições

- O domínio não depende de Spring Boot, JPA, Hibernate, Kafka, serialização, controllers ou implementações de infraestrutura.
- O domínio não consulta diretamente bancos de dados, APIs, sistemas de arquivos ou serviços de mensageria.
- Políticas de negócio não devem introduzir dependências tecnológicas. Informações externas necessárias devem ser recebidas como dados já consultados ou por abstração justificada e aprovada.
- Entidades não conhecem Outbox, tópicos, tabelas de auditoria, modelos JPA, DTOs ou contratos de integração.
- O domínio não garante sozinho unicidade concorrente, integridade referencial ou persistência; essas garantias complementares pertencem à aplicação e à persistência.
- Não crie abstrações, classes vazias ou objetos de valor sem responsabilidade concreta.

## Relação com outras skills

| Skill | Limite de colaboração |
|---|---|
| `application-use-case` | Coordena políticas que exigem dados externos, casos de uso, portas e recuperação de eventos. |
| `persistence-and-migrations` | Implementa mapeamento, reconstituição a partir de persistência e garantias de banco. |
| `messaging-and-outbox` | Converte e publica eventos fora do domínio. |
| `audit-history` | Preserva versões históricas sem atribuir auditoria às entidades. |
| `rest-api` | Converte contratos externos sem transferir regras de negócio para controllers. |
| `automated-testing` | Evolui testes além dos unitários de domínio e salvaguardas arquiteturais. |
| `engineering-review` | Revisa conformidade independente antes da integração. |

## Intervenção humana obrigatória

Interrompa e solicite decisão humana antes de:

- criar ou alterar requisito, invariante, transição de estado ou semântica de evento sem fonte normativa;
- introduzir novo status, nível, agregado, relacionamento entre módulos ou regra de unicidade;
- decidir formato de contrato de integração, política de auditoria ou garantia transacional;
- adicionar dependência tecnológica ao domínio;
- resolver conflito entre PRD, especificação e ADRs;
- alterar documentos normativos, critérios de qualidade ou arquitetura aceita.

## Verificação e critérios de aceitação

Para alterações de domínio, verifique comportamentos observáveis e cenários negativos: valores inválidos, invariantes, transições, eventos, tempo e reconstituição. Os testes unitários devem usar componentes reais do domínio e tempo determinístico.

Quando houver código, execute as verificações Maven conforme o procedimento de sandbox definido em `AGENTS.md`, seção 8.2. Antes da integração, execute a verificação completa aplicável conforme esse mesmo procedimento. Verifique também as regras arquiteturais de independência do domínio. Não declare qualquer verificação aprovada sem executá-la.

Uma alteração está apta para revisão humana quando a regra aplicável estiver rastreada em documento normativo ou em decisão humana explicitamente aprovada e documentada, os estados inválidos estiverem protegidos, os eventos ocorrerem somente para mudanças efetivas, a reconstituição não gerar eventos e não houver dependência tecnológica proibida.

Testes unitários de domínio devem comprovar invariantes e suas fronteiras. A estratégia global de testes, cobertura, testes arquiteturais e revisão independente permanecem sob responsabilidade das skills `automated-testing` e `engineering-review` quando disponíveis.
