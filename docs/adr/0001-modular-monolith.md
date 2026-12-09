# ADR-0001 — Monólito modular com arquitetura hexagonal

- **Status:** Aceito
- **Data:** 2026-12-09
- **Responsável:** Douglas Deschamps

## 1. Contexto

O People Management deverá permitir a evolução incremental de funcionalidades, regras de negócio e integrações com outros sistemas.

A especificação original exige Domain-Driven Design (DDD), princípios SOLID, baixo acoplamento e separação clara entre domínio, aplicação, infraestrutura e interfaces.

Além disso, o projeto deverá ser desenvolvido e mantido com a participação de agentes de inteligência artificial, tornando necessário estabelecer limites arquiteturais claros e verificáveis automaticamente.

## 2. Alternativas consideradas

### 2.1. Monólito tradicional organizado por camadas

Organização global do código em camadas técnicas, compartilhadas por todas as funcionalidades.

**Vantagens:**

- Simplicidade inicial.
- Baixa complexidade operacional.
- Estrutura familiar para desenvolvedores Spring Boot.

**Desvantagens:**

- Maior risco de acoplamento entre funcionalidades.
- Limites de responsabilidade menos explícitos.
- Dificuldade crescente de manutenção conforme o sistema evolui.

### 2.2. Microsserviços

Separação das funcionalidades em serviços independentes, com implantação e comunicação distribuídas.

**Vantagens:**

- Independência de implantação.
- Escalabilidade individual.
- Isolamento entre serviços.

**Desvantagens:**

- Maior complexidade operacional.
- Necessidade de gerenciamento de transações distribuídas.
- Maior custo de infraestrutura e observabilidade.
- Complexidade desproporcional ao escopo inicial.

### 2.3. Monólito modular com arquitetura hexagonal

Organização das funcionalidades em módulos independentes, executados inicialmente em uma única aplicação.

Cada módulo possui suas próprias responsabilidades e camadas arquiteturais.

**Vantagens:**

- Baixo acoplamento.
- Separação explícita de responsabilidades.
- Menor complexidade operacional.
- Facilidade de testes isolados.
- Possibilidade de extração futura de módulos para serviços independentes.
- Facilidade de definição de limites de atuação para agentes de inteligência artificial.

**Desvantagens:**

- Necessidade de disciplina arquitetural.
- Maior quantidade inicial de interfaces e adaptadores.
- Necessidade de mecanismos automatizados para impedir violações entre módulos.

## 3. Decisão

Adotar um monólito modular com arquitetura hexagonal, organizado por funcionalidades (Package by Feature).

A aplicação terá inicialmente os seguintes módulos:

- employee
- department
- position
- audit
- shared

Os módulos de negócio deverão ser organizados nas seguintes camadas:

- domain
- application
- infrastructure
- interfaces

## 4. Estrutura de referência

```text
com.douglasgd.peoplemanagement/
├── employee/
│   ├── domain/
│   ├── application/
│   ├── infrastructure/
│   └── interfaces/
├── department/
│   ├── domain/
│   ├── application/
│   ├── infrastructure/
│   └── interfaces/
├── position/
│   ├── domain/
│   ├── application/
│   ├── infrastructure/
│   └── interfaces/
├── audit/
└── shared/
```

A estrutura interna dos módulos transversais será definida conforme suas responsabilidades.

## 5. Restrições arquiteturais

- O domínio não deverá depender de frameworks.
- O domínio não deverá depender das camadas externas.
- A comunicação com recursos externos deverá ocorrer por meio de portas e adaptadores.
- Módulos não deverão acessar diretamente os detalhes internos de outros módulos.
- Não serão permitidas dependências circulares entre módulos.
- O módulo shared deverá conter apenas componentes genuinamente compartilhados, evitando tornar-se um repositório genérico de funcionalidades.
- As regras arquiteturais deverão ser verificadas automaticamente por testes com ArchUnit.

## 6. Consequências

A aplicação será inicialmente compilada e implantada como uma única unidade.

A separação lógica entre módulos deverá ser preservada independentemente da existência de um único processo de execução ou banco de dados.

A eventual extração de um módulo para um microsserviço deverá ser motivada por necessidades concretas de negócio, escalabilidade ou independência operacional.

## 7. Engenharia com agentes de IA

Esta decisão deverá servir como referência para a criação das skills responsáveis pela implementação e evolução dos módulos.

As skills deverão orientar os agentes quanto à localização dos arquivos, responsabilidades das camadas, dependências permitidas e restrições arquiteturais.

Os testes automatizados deverão impedir violações arquiteturais, independentemente de o código ter sido produzido por desenvolvedores ou agentes.

## 8. Participação da inteligência artificial

As alternativas arquiteturais foram analisadas com auxílio do ChatGPT.

A arquitetura de monólito modular foi proposta pelo agente e aprovada pelo responsável pelo projeto.

## 9. Referências

- docs/prd.md
- Especificação original do desafio técnico.