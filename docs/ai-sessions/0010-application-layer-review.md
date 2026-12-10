# Revisão e correção da camada de aplicação

- **Data:** 2026-12-10
- **Classificação:** evidência original de revisão e correção
- **Escopo:** comandos, consultas, portas, fronteiras transacionais, Outbox, erros, testes e restrições arquiteturais da camada de aplicação.
- **Skills utilizadas:** `engineering-review` 1.0.0, `application-use-case` 1.0.0 e `automated-testing` 1.0.0.

## Fontes consultadas

- `docs/prd.md`;
- `docs/spec.md`, especialmente seções 7 e 10;
- ADR-0002, ADR-0003, ADR-0006 e ADR-0007;
- `AGENTS.md` e a evidência da implementação inicial da aplicação.

## Achados e correções

| Gravidade | Achado | Evidência | Correção aplicada |
|---|---|---|---|
| Média | A ordenação da consulta não expressava o critério secundário obrigatório por identificador. `PageRequest` carregava somente a ordenação primária, deixando a porta sem contrato para preservar a determinação exigida pelo ADR-0006. | `PageRequest` e `EmployeeQueryPort` antes da correção; ADR-0006, seção 10.1. | `PageRequest` passou a fornecer `ID` como campo secundário e a direção da ordenação primária como direção secundária. A porta de consulta documenta a aplicação desse desempate. |
| Média | ARCH-005, ARCH-006 e ARCH-011 não possuíam salvaguardas automáticas para a camada de aplicação. | `DomainArchitectureTest` continha somente ARCH-001 a ARCH-004; ADR-0007, seção 11. | Foram adicionadas regras ArchUnit que proíbem dependências da aplicação em infraestrutura, adaptadores de entrada e frameworks. |
| Baixa | Os testes de aplicação não isolavam a referência inexistente de Position nem comprovavam o uso de `TransactionRunner` nos quatro comandos de escrita. | Testes de aplicação anteriores; ADR-0007, seção 6.2. | Foram adicionados os cenários de Position inexistente e um runner observável de teste para Department, Position, criação e inativação de Employee. |

## Conclusões da revisão

- Os comandos de escrita definem suas fronteiras lógicas com `TransactionRunner` e registram persistência e Outbox de Employee na mesma operação do runner.
- A inativação repetida não chama persistência nem Outbox.
- As consultas permanecem sem efeitos e encaminham os filtros, paginação e ordenação pela porta de consulta.
- Exceções de conflito de negócio, referência inválida e recurso diretamente inexistente permanecem separadas para os futuros mapeamentos HTTP 409, 422 e 404.
- Não foram identificadas dependências da aplicação em Spring, JPA, Kafka, infraestrutura ou adaptadores de entrada.

A atomicidade física entre banco e Outbox, a reversão efetiva e os eventos de auditoria continuam fora desta atividade: dependem dos adaptadores transacionais, de persistência, mensageria e auditoria, e deverão ser validados por integração com PostgreSQL real.

## Verificação executada

    ./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" -Dtest=CreateDepartmentServiceTest,CreatePositionServiceTest,EmployeeApplicationServiceTest,EmployeeQueryServiceTest,DomainArchitectureTest test

Resultado observado: `BUILD SUCCESS`, 26 testes, zero falhas, zero erros e zero ignorados.

O teste de contexto dependente de Docker/Testcontainers não foi reexecutado, conforme a instrução aprovada. Nenhum ambiente foi modificado e nenhum commit foi criado.

## Validação humana externa posterior

O responsável informou a execução externa da verificação completa após esta revisão, com `BUILD SUCCESS`, 76 testes aprovados, zero falhas, zero erros, zero ignorados e duração de 41,671 segundos. Esta é evidência humana declarada, distinta da execução dirigida registrada acima.
