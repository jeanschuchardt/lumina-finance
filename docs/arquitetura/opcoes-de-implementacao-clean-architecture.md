# Clean Architecture e opções de implementação

## Objetivo

Definir como implementar os serviços Spring Boot usando **Clean
Architecture desde o início**, preservando o domínio financeiro
independente de frameworks.

A intenção é usar Spring Boot como tecnologia de entrega, infraestrutura
e integração, sem deixar regras de negócio dependentes de Spring, JPA,
Kafka ou HTTP.

O objetivo do projeto também é estudo prático de Clean Architecture.
Por isso, a arquitetura será aplicada onde existir regra de domínio ou
caso de uso real, mesmo que isso adicione um pouco mais de estrutura no
começo.

## Decisão

Usar Clean Architecture como arquitetura padrão dos microserviços.

Aplicação obrigatória desde o início:

-   `financial-structure-service`;
-   `financial-commitment-service`;
-   `financial-projection-service`;
-   `financial-planning-service`.

Aplicação simplificada:

-   adapters simples quando o serviço só expuser CRUD básico;
-   menos camadas quando não houver regra de negócio relevante;
-   ainda assim, domínio e aplicação não devem depender de Spring, JPA,
    Kafka ou HTTP.

## Princípio central

O domínio não deve conhecer o framework.

Dependências devem apontar para dentro:

```text
adapters -> application -> domain
```

O domínio não importa classes de:

-   Spring;
-   JPA;
-   Hibernate;
-   Kafka;
-   Jackson;
-   Servlet;
-   banco de dados;
-   frameworks de mensageria.

## Clean Architecture por microserviço

Cada microserviço Spring Boot é organizado em camadas internas:

```text
src/main/java/.../
  domain/
    model/
    valueobject/
    event/
    exception/
    service/

  application/
    usecase/
    command/
    query/
    port/

  adapter/
    in/
      web/
      messaging/
    out/
      persistence/
      messaging/
      client/

  infrastructure/
    config/
    security/
    observability/
```

### Papel das camadas

`domain`

-   entidades de domínio;
-   value objects;
-   regras puras;
-   eventos de domínio;
-   exceções de domínio;
-   serviços de domínio quando a regra não pertence naturalmente a uma
    entidade.

`application`

-   casos de uso;
-   comandos;
-   queries;
-   portas de entrada e saída;
-   orquestração de regras;
-   controle transacional por caso de uso.

`adapter/in`

-   controllers REST;
-   consumidores Kafka;
-   mapeamento HTTP para commands;
-   validações de entrada superficiais.

`adapter/out`

-   repositórios JPA;
-   produtores Kafka;
-   clients HTTP para outros serviços;
-   mapeamento entre entidades JPA e domínio.

`infrastructure`

-   configuração Spring;
-   segurança;
-   beans;
-   observabilidade;
-   configuração de banco e mensageria.

## Exemplo de fluxo

Registro de compra parcelada:

```text
HTTP Controller
  -> RegisterInstallmentPurchaseUseCase
    -> domínio gera Purchase + FinancialCommitments
    -> CommitmentRepositoryPort salva
    -> DomainEventPublisherPort publica evento
  -> HTTP Response
```

O caso de uso conhece portas. O adapter implementa portas.

## Exemplo de estrutura de pacote por serviço

```text
com.jean.finance.commitment
  CommitmentApplication.java

  domain
    model
      FinancialCommitment.java
      Purchase.java
      Installment.java
    valueobject
      Money.java
      DueDate.java
      CompetenceMonth.java
    event
      CommitmentCreated.java
    exception
      InvalidInstallmentPlanException.java

  application
    command
      RegisterPurchaseCommand.java
    usecase
      RegisterPurchaseUseCase.java
      RegisterPurchaseService.java
    port
      CommitmentRepository.java
      EventPublisher.java

  adapter
    in
      web
        PurchaseController.java
        RegisterPurchaseRequest.java
        CommitmentResponse.java
      messaging
        StructureEventsConsumer.java
    out
      persistence
        CommitmentJpaEntity.java
        CommitmentJpaRepository.java
        CommitmentRepositoryAdapter.java
      messaging
        KafkaEventPublisher.java

  infrastructure
    config
      TransactionConfig.java
      JacksonConfig.java
    security
      SecurityConfig.java
```

## Java moderno nessa abordagem

Uso recomendado:

-   `record` para commands, queries, DTOs, responses e eventos;
-   classes normais para entidades JPA;
-   classes normais ou records para value objects, conforme necessidade;
-   `sealed interface` para hierarquias fechadas do domínio;
-   `switch` com pattern matching para regras sobre tipos conhecidos;
-   text blocks em testes;
-   virtual threads em serviços MVC bloqueantes.

Exemplo:

```java
public record RegisterPurchaseCommand(
    String contextId,
    String cardId,
    String responsibleParticipantId,
    String description,
    Money amount,
    int installments
) {
}
```

## Opção 2: Arquitetura Hexagonal

Muito próxima da Clean Architecture.

Nomes comuns:

-   domínio;
-   aplicação;
-   portas;
-   adapters.

É uma boa opção se quisermos simplificar a comunicação do desenho:

```text
domain + application no centro
ports definem contratos
adapters conectam web, banco, Kafka e serviços externos
```

Na prática, para este projeto, Clean Architecture e Hexagonal podem ser
implementadas com a mesma estrutura.

Como o objetivo é estudar Clean Architecture, a nomenclatura principal
será Clean Architecture, usando ports e adapters como mecanismo de
inversão de dependência.

## Opção 3: Modular monolith primeiro

Alternativa pragmática: começar com um único Spring Boot modular e depois
extrair microserviços.

Vantagens:

-   menos infraestrutura no começo;
-   menos custo operacional;
-   transações mais simples;
-   refatoração de domínio mais rápida;
-   menor complexidade para primeiros incrementos.

Riscos:

-   pode virar monólito acoplado;
-   exige disciplina forte de módulos;
-   extração futura precisa ser planejada desde cedo.

Estrutura possível:

```text
finance-platform
  modules
    financial-structure
    financial-commitment
    financial-projection
    financial-planning
```

Regra obrigatória:

-   módulos não acessam tabelas internas uns dos outros;
-   comunicação entre módulos por portas/eventos internos;
-   migrations separadas por módulo;
-   boundaries iguais aos futuros microserviços.

## Opção 4: Microserviços desde o início

Vantagens:

-   boundaries explícitos desde o começo;
-   deploy independente;
-   bancos separados naturalmente;
-   melhor alinhamento com o objetivo final.

Riscos:

-   mais infraestrutura;
-   mais boilerplate;
-   mais tempo para montar local;
-   debugging distribuído mais trabalhoso;
-   consistência eventual aparece cedo.

Essa opção faz sentido se o objetivo principal também for aprendizado de
microserviços, Spring Cloud, Kafka, segurança e observabilidade.

## Recomendação inicial

Para este projeto, a recomendação é:

```text
microserviços desde o início, escopo inicial reduzido e Clean Architecture desde o primeiro serviço
```

Construir primeiro:

1.  plataforma local;
2.  `financial-structure-service`;
3.  `financial-commitment-service`;
4.  `financial-projection-service`.

E deixar para depois:

-   analytics avançado;
-   asset-service;
-   identity-service próprio.

## Regras práticas de implementação

-   controllers não contêm regra de negócio;
-   entidades JPA não devem ser o modelo de domínio quando isso acoplar
    o domínio ao banco;
-   casos de uso recebem commands e retornam responses ou modelos de
    aplicação;
-   repositórios são portas no application/domain e adapters na
    infraestrutura;
-   Kafka é detalhe de infraestrutura;
-   Spring Security é detalhe de entrada/infrastructure;
-   validações de formato ficam na borda;
-   validações de regra ficam no domínio;
-   transações ficam no application service;
-   eventos de domínio nascem no domínio, mas são publicados por porta.

## Exemplo de dependências proibidas no domínio

Evitar no pacote `domain`:

```java
import jakarta.persistence.Entity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.fasterxml.jackson.annotation.JsonProperty;
```

## Exemplo de dependências aceitáveis no domínio

Preferir apenas Java e tipos próprios:

```java
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
```

## Decisões pendentes

-   usar modelo de domínio separado das entidades JPA desde o início?
-   usar multi-module Maven por serviço ou projeto simples por serviço?
-   criar biblioteca compartilhada para `Money`, erros e observabilidade
    ou duplicar inicialmente?
-   usar MapStruct para adapters ou mapeamento manual?
-   usar OpenAPI contract-first ou code-first?
-   usar Spring MVC com virtual threads ou WebFlux?

## Posição inicial sobre decisões pendentes

-   modelo de domínio separado de JPA nos serviços centrais;
-   projeto simples por microserviço no começo;
-   evitar biblioteca compartilhada de domínio;
-   permitir biblioteca compartilhada apenas para infraestrutura comum,
    se a duplicação ficar clara;
-   mapeamento manual nos primeiros incrementos;
-   OpenAPI code-first no início;
-   Spring MVC com virtual threads para reduzir complexidade.

## Onde aplicar Clean Architecture com mais rigor

Aplicar com mais rigor quando houver:

-   regra de negócio;
-   cálculo financeiro;
-   geração de compromissos;
-   projeção de saldo;
-   orçamento;
-   decisão de autorização por contexto;
-   publicação ou consumo de eventos relevantes.

Exemplos:

-   geração de parcelas;
-   cálculo de saldo projetado;
-   quitação de compromisso;
-   registro de receita prevista;
-   separação entre contexto financeiro e meio de pagamento;
-   acompanhamento de orçamento.

## Onde pode ser mais simples

Pode ser mais simples quando houver apenas:

-   cadastro com pouca regra;
-   consulta direta;
-   endpoint administrativo;
-   configuração de infraestrutura.

Mesmo nesses casos:

-   controller não acessa JPA diretamente se isso espalhar regra;
-   entidades JPA não devem vazar para a API;
-   regras de domínio não ficam no controller.

## Critério de estudo

Cada serviço deve deixar visível:

-   qual é o domínio;
-   quais são os casos de uso;
-   quais são as portas;
-   quais adapters existem;
-   quais dependências apontam para dentro;
-   quais partes são puramente Java;
-   quais partes pertencem ao Spring.

O código deve ser organizado para permitir testar casos de uso sem subir
Spring, banco ou Kafka.
