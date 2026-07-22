# Lúmina Finance

Sistema de planejamento financeiro pessoal orientado a compromissos
financeiros, projeção de saldo e clareza sobre o futuro financeiro.

Repositório de implementação:

-   `/home/softvaro/git-jean/lumina-finance`

## Documentos relacionados

-   [[ambiente/desenvolvimento-local|Desenvolvimento local]]
-   [[arquitetura/opcoes-de-implementacao-clean-architecture|Opções de implementação e Clean Architecture]]
-   [[arquitetura/ordem-de-construcao|Ordem de construção dos serviços]]
-   [[arquitetura/service-discovery|Service Discovery]]
-   [[microservicos/financial-structure-service|financial-structure-service]]
-   [[microservicos/financial-commitment-service|financial-commitment-service]]
-   [[microservicos/financial-projection-service|financial-projection-service]]
-   [[microservicos/financial-planning-service|financial-planning-service]]
-   [[microservicos/financial-analytics-service|financial-analytics-service]]
-   [[microservicos/asset-service|asset-service]]
-   [[microservicos/identity-keycloak|identity-service e Keycloak]]

------------------------------------------------------------------------

## Objetivo

Criar um sistema de planejamento financeiro utilizando **Java, Spring
Boot e microserviços**, focado em projeções, compromissos futuros,
orçamento e análise financeira.

O projeto também tem como objetivo estudar e aplicar **Clean
Architecture** desde o início, mantendo domínio e casos de uso
independentes de frameworks sempre que fizer sentido.

Spring Boot será usado como tecnologia de entrega, configuração,
segurança e infraestrutura, mas as regras de negócio não devem depender
de Spring, JPA, Kafka ou HTTP.

## Evolução do domínio

### Ideia inicial

O projeto começou como um gerenciador financeiro pessoal.

Durante a modelagem, o foco mudou para um **ERP Financeiro Pessoal**,
cujo objetivo é responder perguntas como:

-   Quanto vou ter de saldo nos próximos meses?
-   Quanto vou receber em cada mês financeiro?
-   Quanto já está comprometido para pagar em cada mês financeiro?
-   O salário do mês cobre as contas, faturas e compromissos previstos?
-   Quanto já comprometi do meu futuro?
-   Quando termino de pagar minhas dívidas?
-   Quanto custa manter cada área da minha vida?
-   Quanto cada empreendimento gera ou consome?

------------------------------------------------------------------------

## Contextos financeiros

Inicialmente definidos:

-   Casa
-   Empresa de Software
-   Rezo

Regras:

-   Novos empreendimentos poderão ser adicionados futuramente.
-   O Rezo atualmente não possui CNPJ, mas poderá possuir no futuro.
-   Cada contexto possui receitas, despesas, projeções e participantes.

------------------------------------------------------------------------

## Casa

Representa as finanças pessoais.

Características:

-   várias contas bancárias;
-   Nubank é a conta operacional principal;
-   outras contas recebem receitas específicas ou pagam
    cartões/empréstimos;
-   empréstimos pertencem à Casa;
-   Jean e Fran são participantes.

Controla:

-   cartões
-   empréstimos
-   assinaturas
-   despesas recorrentes
-   receitas
-   orçamento
-   patrimônio (futuro)

------------------------------------------------------------------------

## Empresa de Software

Conta PJ separada.

Escopo inicial:

Entradas

-   contratos
-   clientes
-   consultorias

Saídas

-   impostos
-   contador
-   pró-labore
-   distribuição de lucros

------------------------------------------------------------------------

## Rezo

Empreendimento independente.

Características:

-   conta exclusiva para recebimentos;
-   despesas normalmente pagas pelos cartões pessoais de Jean ou Fran;
-   poderá possuir CNPJ futuramente.

Conceitos importantes:

-   despesas operacionais;
-   reembolsos;
-   aportes.

------------------------------------------------------------------------

## Separação entre contexto e meio de pagamento

Uma compra deve registrar:

-   contexto financeiro;
-   cartão utilizado;
-   responsável;
-   categoria;
-   centro de custo.

Exemplo:

Contexto: Rezo

Cartão: Nubank Jean

Responsável: Jean

O cartão não determina quem "consumiu" a despesa.

------------------------------------------------------------------------

## Conceito central: Compromisso Financeiro

A maior evolução do domínio foi substituir a visão de "dívidas" por
"compromissos financeiros".

Tudo que gera obrigação futura torna-se um compromisso:

-   parcelas
-   empréstimos
-   assinaturas
-   contas recorrentes
-   despesas previstas

Exemplo:

Notebook 12x

↓

12 compromissos mensais

------------------------------------------------------------------------

## Planejamento x Execução

Planejamento

-   receitas previstas
-   orçamento
-   metas
-   cenários

Execução

-   pagamentos
-   compras
-   receitas realizadas
-   transferências

Análise

-   fluxo de caixa
-   projeções
-   patrimônio
-   evolução das dívidas
-   previsto x realizado

Conceito importante:

-   o sistema deve permitir visão de fluxo de caixa mês a mês;
-   cada mês financeiro deve comparar entradas previstas/realizadas com
    saídas previstas/realizadas;
-   entradas incluem salário e outras receitas;
-   saídas incluem faturas de cartão, boletos, contas fixas,
    assinaturas, parcelas, empréstimos e demais compromissos;
-   a alocação das saídas deve respeitar ciclos de cartão, datas de
    vencimento e datas planejadas de pagamento;
-   a visão financeira deve se adequar às datas reais de entrada de
    dinheiro, como recebimentos nos dias 10 e 15.

------------------------------------------------------------------------

## Objetivos do sistema

-   Categorizar custos por contexto.
-   Categorizar custos por categoria.
-   Planejar receitas futuras.
-   Planejar despesas futuras.
-   Controlar orçamento.
-   Projetar saldo mensal.
-   Quitar dívidas.
-   Medir evolução das obrigações.
-   Controlar patrimônio (fase futura).

------------------------------------------------------------------------

## Serviços (microserviços)

### identity-service

-   autenticação
-   autorização
-   usuários

### financial-structure-service

Responsável por:

-   contextos
-   contas
-   cartões
-   categorias
-   centros de custo
-   participantes

### financial-commitment-service

Responsável por:

-   compras
-   parcelas
-   empréstimos
-   assinaturas
-   receitas
-   pagamentos
-   transferências
-   reembolsos
-   aportes

Entidade central:

FinancialCommitment

### financial-planning-service

Responsável por:

-   orçamento
-   metas
-   planejamento mensal
-   cenários

### financial-projection-service

Responsável por:

-   saldo projetado
-   compromissos futuros
-   previsão de caixa
-   simulações
-   data prevista para quitar obrigações

### financial-analytics-service (fase seguinte)

Responsável por:

-   dashboards
-   indicadores
-   previsto x realizado
-   custos por contexto
-   custos por categoria
-   análises históricas

### asset-service (fase futura)

Responsável por:

-   patrimônio
-   imóveis
-   veículos
-   equipamentos

------------------------------------------------------------------------

## Comunicação

REST

-   operações síncronas

Kafka

-   propagação de eventos
-   consistência eventual

Eventos sugeridos:

-   CommitmentCreated
-   CommitmentSettled
-   IncomeReceived
-   BudgetDefined
-   LoanRegistered

------------------------------------------------------------------------

## Banco de dados

O banco escolhido para o projeto é **MySQL**.

Cada serviço possui seu próprio banco/schema.

Não compartilhar tabelas entre serviços.

Cada projeto Spring Boot possui seu próprio Flyway e gerencia somente as
migrations do banco/schema daquele serviço.

Estratégia local:

-   subir o MySQL via Docker Compose;
-   usar um único container MySQL local;
-   criar vários databases dentro do mesmo container;
-   criar um usuário de banco por serviço;
-   cada serviço acessa somente o seu próprio database.

Exemplo local:

-   container: finance-mysql
-   financial_structure_db
-   financial_commitment_db
-   financial_planning_db
-   financial_projection_db

Usuários sugeridos:

-   financial_structure_user
-   financial_commitment_user
-   financial_planning_user
-   financial_projection_user

Separação importante:

-   um serviço não acessa tabelas do outro;
-   cada serviço tem seu próprio database/schema;
-   cada serviço tem seu próprio usuário;
-   cada serviço tem seu próprio Flyway;
-   cada serviço usa sua própria variável de conexão (`DB_URL`,
    `DB_USER`, `DB_PASSWORD`).

Estratégia para ambientes online:

-   ambiente de teste/dev online separado do ambiente de produção;
-   produção pode iniciar com uma instância MySQL gerenciada contendo
    vários databases e usuários separados;
-   serviços mais críticos poderão ser movidos futuramente para
    instâncias MySQL separadas sem mudar o modelo da aplicação.

Boas práticas:

-   não usar `root` na aplicação;
-   não versionar senhas ou secrets;
-   usar variáveis de ambiente por ambiente;
-   não usar `spring.jpa.hibernate.ddl-auto=update` em ambiente real;
-   usar `spring.jpa.hibernate.ddl-auto=validate`;
-   versionar alterações de schema com Flyway;
-   testar migrations com Testcontainers usando MySQL real.

------------------------------------------------------------------------

## Primeiro incremento funcional

1.  Criar contexto Casa.
2.  Cadastrar conta Nubank.
3.  Cadastrar cartão.
4.  Registrar compra parcelada.
5.  Gerar compromissos futuros.
6.  Registrar receita prevista.
7.  Criar orçamento.
8.  Projetar saldo futuro.

------------------------------------------------------------------------

## Stack

-   Java 25 LTS
-   Spring Boot 4.1.0
-   MySQL
-   Kafka
-   Keycloak
-   Spring Cloud Gateway
-   Docker Compose
-   Flyway
-   Testcontainers
-   Micrometer
-   Prometheus
-   Grafana
-   OpenTelemetry

------------------------------------------------------------------------

## Diagrama da arquitetura

```mermaid
flowchart TB
    user[Usuário]
    frontend[Frontend Web / Mobile]

    subgraph edge[Camada de entrada]
        gateway[Spring Cloud Gateway]
        keycloak[Keycloak]
    end

    subgraph services[Microserviços Spring Boot]
        identity[identity-service]
        structure[financial-structure-service]
        commitment[financial-commitment-service]
        planning[financial-planning-service]
        projection[financial-projection-service]
        analytics[financial-analytics-service]
        assets[asset-service]
    end

    subgraph messaging[Mensageria]
        kafka[(Kafka)]
    end

    subgraph databases[MySQL]
        identityDb[(identity_db)]
        structureDb[(financial_structure_db)]
        commitmentDb[(financial_commitment_db)]
        planningDb[(financial_planning_db)]
        projectionDb[(financial_projection_db)]
        analyticsDb[(financial_analytics_db)]
        assetsDb[(asset_db)]
    end

    subgraph observability[Observabilidade]
        actuator[Spring Actuator]
        prometheus[Prometheus]
        grafana[Grafana]
        otel[OpenTelemetry]
    end

    user --> frontend
    frontend --> gateway
    gateway --> keycloak
    gateway --> identity
    gateway --> structure
    gateway --> commitment
    gateway --> planning
    gateway --> projection
    gateway --> analytics
    gateway --> assets

    identity --> identityDb
    structure --> structureDb
    commitment --> commitmentDb
    planning --> planningDb
    projection --> projectionDb
    analytics --> analyticsDb
    assets --> assetsDb

    structure -. eventos .-> kafka
    commitment -. eventos .-> kafka
    planning -. eventos .-> kafka
    projection -. consome eventos .-> kafka
    analytics -. consome eventos .-> kafka

    identity --> actuator
    structure --> actuator
    commitment --> actuator
    planning --> actuator
    projection --> actuator
    analytics --> actuator
    assets --> actuator

    actuator --> prometheus
    prometheus --> grafana
    identity --> otel
    structure --> otel
    commitment --> otel
    planning --> otel
    projection --> otel
    analytics --> otel
    assets --> otel
```

Leitura do diagrama:

-   o frontend acessa os serviços por meio do Spring Cloud Gateway;
-   autenticação e autorização ficam centralizadas no Keycloak;
-   cada microserviço Spring Boot possui seu próprio database MySQL;
-   cada serviço gerencia suas próprias migrations com Flyway;
-   comunicação síncrona ocorre via REST;
-   integração assíncrona ocorre via Kafka;
-   projeções e analytics consomem eventos dos serviços operacionais;
-   observabilidade usa Actuator, Prometheus, Grafana e OpenTelemetry.

------------------------------------------------------------------------

## Diretrizes de uso do Java moderno

Como o projeto usará **Java 25 LTS**, a implementação deve explorar
recursos modernos da linguagem quando eles melhorarem a clareza do
domínio, reduzirem boilerplate ou aumentarem a segurança de tipos.

Diretriz geral:

-   usar recursos modernos quando eles deixarem o domínio financeiro mais
    explícito;
-   evitar uso apenas por novidade;
-   evitar APIs preview/incubator no core dos primeiros incrementos;
-   manter compatibilidade com Spring Boot, JPA, Jackson, Flyway e
    ferramentas de teste.

Recursos recomendados:

-   `record`
    -   DTOs;
    -   commands;
    -   responses;
    -   eventos de domínio;
    -   mensagens Kafka;
    -   value objects simples.
-   `sealed interface` e `sealed class`
    -   hierarquias fechadas do domínio;
    -   tipos de compromisso financeiro;
    -   tipos de movimentação;
    -   cenários onde o conjunto de variações é conhecido.
-   pattern matching
    -   tratamento seguro de tipos;
    -   regras com hierarquias seladas;
    -   redução de casts manuais.
-   switch expressions
    -   regras de negócio baseadas em status, tipo ou categoria;
    -   mapeamentos claros de enum;
    -   retornos expressivos sem `switch` imperativo.
-   `var` local
    -   somente quando o tipo for óbvio pelo lado direito da atribuição;
    -   evitar quando reduzir legibilidade.
-   text blocks
    -   JSON em testes;
    -   payloads de eventos;
    -   SQL de apoio em testes;
    -   exemplos de request/response.
-   Sequenced Collections
    -   projeções mensais;
    -   parcelas em ordem;
    -   linhas de extrato;
    -   qualquer coleção onde primeira/última posição tenha significado.
-   virtual threads
    -   APIs Spring MVC;
    -   operações bloqueantes com JPA;
    -   chamadas REST síncronas;
    -   habilitar quando compatível com o desenho do serviço.

Exemplo de configuração para virtual threads:

```properties
spring.threads.virtual.enabled=true
```

Uso recomendado por camada:

-   entidades JPA: preferir classes normais, não `record`;
-   value objects: usar `record` quando forem imutáveis e simples;
-   DTOs de entrada/saída: preferir `record`;
-   commands e queries: preferir `record`;
-   eventos de domínio/Kafka: preferir `record`;
-   serviços de domínio: classes normais com métodos expressivos;
-   regras com variações conhecidas: considerar `sealed interface` +
    `switch` com pattern matching.

Uso com cautela:

-   structured concurrency;
-   scoped values;
-   recursos preview;
-   recursos incubator.

Esses recursos só devem entrar no core do sistema quando houver suporte
estável na versão usada e ganho claro de simplicidade ou segurança.

------------------------------------------------------------------------

## Visão arquitetural

O sistema deixou de ser um gerenciador financeiro baseado em transações
e passou a ser um sistema orientado a compromissos financeiros e
planejamento.

A principal unidade do domínio é o compromisso financeiro.

As transações representam a execução desses compromissos.

Os serviços são organizados por capacidades de negócio (bounded
contexts), e não por entidades isoladas.
