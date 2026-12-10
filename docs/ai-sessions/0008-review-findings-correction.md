# Correção dos achados da revisão de domínio

- **Data:** 2026-12-10
- **Classificação:** evidência original de correção
- **Skills utilizadas:** `domain-modeling` 1.1.0 e `automated-testing` 1.0.0.
- **Escopo aprovado:** corrigir exclusivamente os dois achados de gravidade média da revisão independente.

## Correções realizadas

- `EmployeeCreatedEvent` rejeita qualquer status diferente de `ACTIVE`.
- `EmployeeStatusChangedEvent` rejeita toda transição diferente de `ACTIVE -> INACTIVE`.
- `EmployeeDomainEventTest` verifica a rejeição direta de criação inativa, transições sem mudança e reativação.
- `DomainArchitectureTest` implementa ARCH-001 a ARCH-004 com ArchUnit.
- `pom.xml` declara `com.tngtech.archunit:archunit-junit5:1.3.0` apenas no escopo de testes, conforme autorização humana.

## Verificação

O comando abaixo foi executado no sandbox:

    ./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" -Dtest=EmployeeDomainEventTest,DomainArchitectureTest test

Resultado observado: bloqueado antes da compilação porque `com.tngtech.archunit:archunit-junit5:1.3.0` não existe no cache Maven isolado e o modo offline não pode obtê-lo.

Posteriormente, o responsável executou externamente:

    ./mvnw -Dmaven.repo.local="$PWD/.maven-cache" clean verify

Resultado informado: `BUILD SUCCESS`, 54 testes aprovados, zero falhas, zero erros, zero ignorados e duração de 53,794 segundos.

Nenhuma configuração de ambiente, dependência de produção, teste preexistente ou código fora do escopo foi alterado. Nenhum commit havia sido criado até o encerramento desta evidência.
