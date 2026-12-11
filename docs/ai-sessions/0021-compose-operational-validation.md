# Validação operacional em Docker Compose

- **Data:** 2026-12-11
- **Origem:** validação humana externa.
- **Ambiente:** Docker Compose com aplicação, PostgreSQL e Kafka.

## Resultados informados

| Verificação | Resultado |
|---|---|
| Actuator | `UP` |
| Cadastro de departamento | HTTP 201 |
| Cadastro de cargo | HTTP 201 |
| Cadastro de funcionário | HTTP 201 |
| Listagem de funcionários | HTTP 200 |
| Pesquisa de funcionários | HTTP 200 |
| Inativação de funcionário | HTTP 204 |
| Exclusão lógica e `updatedAt` | Confirmados |
| `departments_log` | 1 registro |
| `positions_log` | 1 registro |
| `employees_log` | 2 registros |
| `employee_events` | 2 registros |
| `employee_events_log` | 2 registros |
| Outbox | 8 eventos `PUBLISHED`; nenhum pendente |

Nenhum comando Docker, teste Maven ou consulta a ambiente externo foi executado pelo agente nesta atividade; esta sessão registra exclusivamente a evidência fornecida pelo responsável.
