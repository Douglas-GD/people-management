# API REST e Swagger

- **Data:** 2026-12-11
- **Skills utilizadas:** `rest-api`, `automated-testing` e `engineering-review` 1.0.0.
- **Escopo:** adaptadores HTTP, contratos versionados, aliases, validação, Problem Details, correlação, OpenAPI e salvaguardas arquiteturais.

## Implementação

- Endpoints de Employee, Department e Position são disponibilizados em `/api/v1` e nos aliases sem versão, usando exclusivamente as portas de entrada.
- DTOs próprios preservam UUID, datas UTC, paginação independente do Spring Data e os limites estruturais aprovados.
- `RestProblemAdvice` fornece Problem Details RFC 9457 sem detalhes de infraestrutura para validação, recurso inexistente, referências inválidas e conflitos.
- `CorrelationIdFilter` valida ou gera `X-Correlation-ID`, propaga-o à resposta e ao provedor de correlação usado pelos casos de uso.
- A configuração OpenAPI fornece título e versão para Swagger UI e `/v3/api-docs`.
- ARCH-007 e ARCH-012 foram incorporadas ao ArchUnit para impedir acesso REST à persistência e exposição de entidades JPA.

## Verificações

| Comando | Resultado observado |
|---|---|
| `./mvnw -o -Dmaven.repo.local="$PWD/.maven-cache" -Dtest=PeopleManagementRestApiTest,DomainArchitectureTest test` | Aprovado: 17 testes, 0 falhas, 0 erros e 0 ignorados; 12,846 segundos. |

Os testes HTTP usam MockMvc e dados sintéticos; integrações Docker não foram executadas. Nenhum commit da API REST foi criado.
