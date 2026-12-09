# ADR-0002 — Camadas e regras da arquitetura hexagonal

- **Status:** Aceito
- **Data:** 2026-12-09
- **Responsável:** Douglas Deschamps

## 1. Contexto

O People Management deverá possuir uma arquitetura que permita a evolução das regras de negócio independentemente das tecnologias utilizadas para persistência, comunicação, mensageria e disponibilização de interfaces.

A especificação original exige a separação explícita entre domínio, aplicação, infraestrutura e interfaces, além da independência do domínio em relação a frameworks.

A arquitetura também deverá estabelecer limites objetivos para a atuação dos agentes de inteligência artificial.

## 2. Alternativas consideradas

### 2.1. Arquitetura tradicional em camadas

Organização baseada em controllers, services e repositories, utilizando diretamente os recursos disponibilizados pelo Spring Boot.

**Vantagens:**

- Menor quantidade inicial de código.
- Implementação mais rápida de operações simples.
- Integração direta com o framework.

**Desvantagens:**

- Maior dependência do framework.
- Risco de concentração das regras de negócio em serviços.
- Dificuldade de isolar o domínio da persistência.
- Maior possibilidade de formação de modelos de domínio anêmicos.

### 2.2. Clean Architecture

Organização em camadas concêntricas, com dependências direcionadas para as regras de negócio.

**Vantagens:**

- Independência tecnológica.
- Isolamento das regras de negócio.
- Alta testabilidade.

**Desvantagens:**

- Maior quantidade de abstrações.
- Possibilidade de complexidade desnecessária quando aplicada de maneira excessivamente rígida.

### 2.3. Arquitetura hexagonal

Organização baseada em portas e adaptadores, separando o núcleo da aplicação dos mecanismos externos.

**Vantagens:**

- Independência do domínio.
- Substituição de tecnologias com impacto reduzido.
- Isolamento da persistência e da mensageria.
- Facilidade de testes unitários.
- Limites arquiteturais claros para desenvolvedores e agentes.

**Desvantagens:**

- Necessidade de implementar interfaces, adaptadores e conversões entre modelos.
- Maior quantidade inicial de código.
- Necessidade de mecanismos para garantir o respeito às fronteiras arquiteturais.

## 3. Decisão

Adotar a arquitetura hexagonal em cada módulo de negócio, conforme estabelecido no ADR-0001.

Cada módulo possuirá quatro camadas:

- domain
- application
- infrastructure
- interfaces

## 4. Responsabilidades das camadas

### 4.1. Domain — Domínio

Responsável pela representação e aplicação das regras de negócio.

Componentes previstos:

- Entidades de domínio.
- Agregados.
- Objetos de valor (Value Objects).
- Serviços de domínio.
- Eventos de domínio.
- Exceções de domínio.

Restrições:

- Não depender do Spring Boot.
- Não depender de JPA ou Hibernate.
- Não depender de Kafka.
- Não depender de mecanismos de serialização.
- Não depender das demais camadas.
- Não realizar diretamente operações de entrada e saída.
- Não expor mecanismos que permitam violar as invariantes do domínio.

As entidades deverão representar comportamentos de negócio, e não apenas estruturas de armazenamento de dados.

### 4.2. Application — Aplicação

Responsável pela execução e coordenação dos casos de uso.

Componentes previstos:

- Casos de uso.
- Portas de entrada.
- Portas de saída.
- Comandos e consultas.
- Modelos de entrada e saída dos casos de uso.

Responsabilidades:

- Coordenar operações envolvendo entidades de domínio.
- Acionar comportamentos de negócio.
- Utilizar portas para persistência e publicação de eventos.
- Coordenar operações que necessitem de outros módulos.
- Definir os limites lógicos das transações.

Restrições:

- Não acessar diretamente bancos de dados.
- Não utilizar diretamente produtores ou consumidores Kafka.
- Não depender de controllers.
- Não depender de implementações concretas de infraestrutura.
- Não duplicar regras pertencentes ao domínio.
- Manter os casos de uso independentes de frameworks.

### 4.3. Infrastructure — Infraestrutura

Responsável pela implementação dos mecanismos tecnológicos necessários à aplicação.

Componentes previstos:

- Entidades de persistência JPA.
- Repositórios Spring Data.
- Adaptadores de persistência.
- Adaptadores de publicação de eventos.
- Implementações do Transactional Outbox Pattern.
- Configurações do Spring Boot.
- Configurações transacionais.
- Conversores entre modelos de persistência e domínio.

Responsabilidades:

- Implementar as portas de saída.
- Realizar operações de persistência.
- Integrar a aplicação com Apache Kafka.
- Implementar mecanismos de confiabilidade e processamento assíncrono.
- Configurar e conectar os componentes da aplicação.

Restrições:

- Não definir regras de negócio.
- Não modificar diretamente as invariantes das entidades de domínio.
- Não expor entidades de persistência pela API.

### 4.4. Interfaces — Interfaces externas

Responsável pelo recebimento de solicitações externas e pela apresentação dos resultados.

Componentes previstos:

- Controllers REST.
- Objetos de requisição.
- Objetos de resposta.
- Adaptadores de entrada.
- Consumidores de mensagens.
- Validação dos dados recebidos.
- Tratamento de exceções.
- Documentação OpenAPI.

Responsabilidades:

- Receber requisições HTTP e mensagens.
- Validar o formato dos dados recebidos.
- Converter entradas externas em comandos ou consultas.
- Acionar as portas de entrada da aplicação.
- Converter resultados para os formatos externos.
- Retornar códigos HTTP apropriados.

Restrições:

- Não implementar regras de negócio.
- Não acessar diretamente repositórios.
- Não acessar diretamente o banco de dados.
- Não depender de implementações concretas dos adaptadores de saída.

## 5. Regras de dependência

As dependências devem ser direcionadas para o núcleo da aplicação.

| Camada | Domain | Application | Infrastructure | Interfaces |
|---|---|---|---|---|
| Domain | Permitido | Proibido | Proibido | Proibido |
| Application | Permitido | Permitido | Proibido | Proibido |
| Infrastructure | Permitido | Permitido | Permitido | Proibido |
| Interfaces | Permitido | Permitido | Proibido | Permitido |

A camada de infraestrutura poderá realizar a composição dos componentes por meio de configurações específicas do Spring Boot.

Dependências circulares não serão permitidas.

## 6. Portas e adaptadores

### 6.1. Portas de entrada (Inbound Ports)

Definem as operações disponibilizadas pela aplicação.

Exemplos:

- CreateEmployeeUseCase
- DeactivateEmployeeUseCase
- ListEmployeesUseCase
- SearchEmployeesUseCase

### 6.2. Portas de saída (Outbound Ports)

Definem as necessidades da aplicação em relação aos mecanismos externos.

Exemplos:

- EmployeeRepository
- DepartmentLookupPort
- PositionLookupPort
- EventPublisher
- AuditPublisher

Os nomes apresentados são exemplos iniciais e poderão ser refinados na especificação técnica.

### 6.3. Adaptadores de entrada (Inbound Adapters)

Convertem solicitações externas em operações compreendidas pela aplicação.

Exemplos:

- REST Controllers.
- Kafka Consumers.

### 6.4. Adaptadores de saída (Outbound Adapters)

Implementam as portas de saída utilizando tecnologias concretas.

Exemplos:

- JPA Repository Adapters.
- Kafka Producer Adapters.
- Outbox Persistence Adapters.

## 7. Fluxo de execução

```text
HTTP Request / Kafka Message
            |
            v
     Inbound Adapter
            |
            v
       Inbound Port
            |
            v
         Use Case ----------> Domain
            |
            v
       Outbound Port
            ^
            | implements
     Outbound Adapter
            |
            v
    PostgreSQL / Kafka
```

O caso de uso conhece a abstração da porta de saída, mas não sua implementação concreta.

A associação entre portas e adaptadores será realizada por injeção de dependências.

## 8. Separação dos modelos

Serão utilizados modelos distintos conforme suas responsabilidades:

| Modelo | Responsabilidade |
|---|---|
| Domain Model | Regras e comportamentos de negócio |
| Application Model | Entrada e saída dos casos de uso |
| Persistence Model | Representação dos dados persistidos |
| API Model | Representação dos contratos HTTP |
| Integration Event Model | Contratos de comunicação assíncrona |

Essa separação deverá impedir que alterações no banco de dados ou nos contratos externos afetem diretamente as regras de negócio.

Não deverão ser criados modelos adicionais sem uma responsabilidade concreta.

## 9. Verificação automatizada

As restrições arquiteturais deverão ser verificadas por testes automatizados utilizando ArchUnit.

Os testes deverão verificar, entre outros aspectos:

- Independência do domínio em relação a frameworks.
- Independência dos casos de uso em relação à infraestrutura.
- Ausência de dependências circulares.
- Respeito aos limites entre módulos.
- Proibição de acesso direto à persistência por controllers.
- Localização apropriada dos componentes.
- Isolamento das entidades JPA.

Violações arquiteturais deverão provocar falhas na integração contínua.

## 10. Engenharia com agentes de IA

As skills deverão incorporar as regras estabelecidas neste documento.

Todo agente responsável pela criação ou alteração de código deverá:

- Identificar o módulo e a camada envolvidos.
- Respeitar as responsabilidades de cada camada.
- Utilizar as portas existentes quando apropriado.
- Evitar dependências proibidas.
- Executar os testes arquiteturais após alterações.
- Reportar necessidades de alteração arquitetural antes de implementá-las.

Alterações nas regras arquiteturais deverão ser aprovadas pelo responsável pelo projeto e registradas em um ADR.

## 11. Consequências

A aplicação terá maior separação entre regras de negócio e detalhes tecnológicos.

A quantidade inicial de interfaces, adaptadores e conversores será superior à de uma aplicação tradicional em camadas.

Essa complexidade será controlada evitando abstrações sem necessidade concreta.

A arquitetura deverá permitir a substituição de tecnologias de persistência, mensageria e comunicação sem alterações nas regras de negócio, desde que seus contratos e garantias sejam preservados.

## 12. Participação da inteligência artificial

A inteligência artificial auxiliou na elaboração das responsabilidades das camadas, na definição das regras de dependência e na identificação das salvaguardas arquiteturais.

A decisão arquitetural deverá ser revisada e validada pelo responsável pelo projeto.

## 13. Referências

- docs/prd.md
- docs/adr/0001-modular-monolith.md
- Especificação original do desafio técnico.