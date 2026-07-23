# Clean Architecture no financial-structure-service

## Objetivo

Este documento explica como estamos aplicando Clean Architecture no
`financial-structure-service`.

A ideia é estudar os conceitos usando um domínio conhecido: contextos
financeiros, tipos de contexto, cartões, contas, categorias e centros de
custo.

## Ideia central

Clean Architecture organiza o código para que as regras de negócio fiquem
no centro da aplicação.

Frameworks, banco de dados, HTTP, Kafka e ferramentas externas ficam nas
bordas.

Regra principal:

```text
dependências apontam para dentro
```

No nosso serviço:

```text
adapter -> application -> domain
```

O domínio não conhece:

-   Spring;
-   JPA;
-   Hibernate;
-   Jackson;
-   Kafka;
-   HTTP;
-   MySQL.

## Camadas do serviço

Estrutura planejada:

```text
financial-structure-service
  src/main/java/com/lumina/finance/structure
    domain
    application
    adapter
    infrastructure
```

## Domain

O pacote `domain` contém as regras de negócio puras.

Ele deve ser testável sem subir Spring, banco, Kafka ou servidor web.

No nosso serviço, exemplos de domínio:

```text
FinancialContext
FinancialContextType
FinancialContextName
FinancialContextTypeName
FiscalDocument
FinancialContextStatus
FinancialContextTypeStatus
```

### O que já implementamos

Implementamos value objects e entidades de domínio.

Value objects:

```text
FinancialContextName
FinancialContextTypeName
FiscalDocument
```

Entidades:

```text
FinancialContextType
FinancialContext
```

Enums de estado:

```text
FinancialContextTypeStatus
FinancialContextStatus
```

## Value Object

Value object representa um conceito identificado pelo valor, não por um
ID.

Exemplo:

```text
FinancialContextName
```

Ele não é apenas uma `String`, porque carrega regras:

-   nome é obrigatório;
-   nome não pode ser vazio;
-   espaços extras são normalizados;
-   chave normalizada é usada para comparação.

Exemplo:

```java
FinancialContextName.of("  Casa   Principal  ");
```

Resultado:

```text
value: Casa Principal
normalizedKey: casa principal
```

Sem esse value object, a regra ficaria espalhada por controllers, use
cases e adapters.

Com o value object, o domínio impede valores inválidos desde a criação.

## Entity

Entidade representa algo com identidade própria.

Exemplo:

```text
FinancialContext
```

Mesmo que o nome mude no futuro, o contexto continua sendo o mesmo se o
ID for o mesmo.

Regras da entidade:

-   contexto deve ter ID;
-   contexto deve ter nome;
-   contexto deve ter tipo;
-   tipo deve estar ativo;
-   contexto nasce ativo;
-   contexto pode existir sem documento fiscal;
-   contexto pode ser desativado;
-   desativação é idempotente.

## Factory Method

Usamos métodos de criação para impedir estados inválidos.

Exemplo:

```java
FinancialContext.create(id, name, type, fiscalDocument, clock);
```

Isso é melhor do que permitir qualquer construtor público, porque a
entidade controla suas invariantes.

Invariantes são regras que sempre precisam ser verdadeiras.

Exemplo:

```text
FinancialContext não pode existir sem nome.
FinancialContext não pode existir com tipo inativo.
```

## Por que usar Clock?

Estamos passando `Clock` para métodos que geram datas.

Exemplo:

```java
FinancialContext.create(id, name, type, fiscalDocument, clock);
```

Isso permite testar datas de forma determinística.

No teste:

```java
Clock.fixed(Instant.parse("2026-07-22T12:00:00Z"), ZoneOffset.UTC);
```

Sem isso, o teste dependeria do horário real da máquina.

## Domain Event

Evento de domínio representa algo relevante que aconteceu.

Exemplos planejados:

```text
FinancialContextTypeCreated
FinancialContextCreated
FinancialContextDeactivated
```

Importante:

```text
evento de domínio não é Kafka
```

Kafka é só um adapter de saída.

O domínio pode dizer:

```text
um contexto financeiro foi criado
```

Mas não deve saber se isso será publicado em Kafka, salvo em banco,
logado ou ignorado.

## Application

O pacote `application` conterá os casos de uso.

Exemplos planejados:

```text
CreateFinancialContextTypeUseCase
CreateFinancialContextUseCase
ListFinancialContextsUseCase
GetFinancialContextByIdUseCase
DeactivateFinancialContextUseCase
```

O caso de uso orquestra a regra.

Exemplo: criar contexto financeiro.

Fluxo esperado:

```text
recebe command
busca tipo de contexto
valida se tipo existe e está ativo
verifica duplicidade de nome
cria entidade de domínio
salva usando uma porta de repositório
registra/publica evento de domínio
retorna resultado
```

## Command

Command representa a intenção de executar um caso de uso.

Exemplo planejado:

```java
public record CreateFinancialContextCommand(
    String name,
    UUID typeId,
    String fiscalDocument
) {
}
```

Commands podem ser `record`, porque são dados imutáveis de entrada.

## Port

Porta é uma interface que o caso de uso usa para falar com o mundo
externo sem depender de detalhes.

Exemplo:

```java
public interface FinancialContextRepository {
    boolean existsActiveByNormalizedName(String normalizedName);
    FinancialContext save(FinancialContext context);
}
```

O caso de uso depende da interface, não do banco.

Isso permite testar com repositório fake em memória.

## Adapter

Adapter implementa uma porta ou traduz uma entrada externa para um caso
de uso.

Tipos de adapter neste serviço:

```text
adapter/in/web
adapter/out/persistence
adapter/out/messaging
```

Exemplos futuros:

```text
FinancialContextController
FinancialContextJpaRepository
FinancialContextRepositoryAdapter
KafkaDomainEventPublisher
```

## Infrastructure

Infrastructure contém configuração técnica.

Exemplos:

```text
SecurityConfig
JacksonConfig
TransactionConfig
ObservabilityConfig
```

Essa camada sabe que estamos usando Spring.

O domínio não sabe.

## TDD nessa arquitetura

Estamos seguindo esta ordem:

```text
1. teste de domínio
2. implementação de domínio
3. teste de caso de uso com fake repository
4. implementação do caso de uso
5. adapter REST
6. adapter JPA
7. teste de integração
```

O primeiro ciclo não usa Spring.

Exemplo já feito:

```text
FinancialContextNameTest
FinancialContextTypeNameTest
FiscalDocumentTest
FinancialContextTypeTest
FinancialContextTest
```

## O que o domínio pode importar

Permitido:

```java
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import java.util.Optional;
```

Evitar no domínio:

```java
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.Entity;
import com.fasterxml.jackson.annotation.JsonProperty;
```

## Exemplo de fluxo completo futuro

Criar contexto financeiro via API:

```text
POST /financial-contexts
  -> FinancialContextController
    -> CreateFinancialContextCommand
      -> CreateFinancialContextUseCase
        -> FinancialContextTypeRepository
        -> FinancialContextRepository
        -> FinancialContext.create(...)
        -> DomainEventPublisher
      -> FinancialContextResponse
```

Separação das responsabilidades:

-   controller traduz HTTP;
-   command transporta entrada;
-   use case coordena;
-   domínio valida regra;
-   repository port abstrai persistência;
-   adapter JPA salva no MySQL;
-   event publisher abstrai publicação de evento.

## Benefício prático

Essa arquitetura permite:

-   testar regra de negócio sem Spring;
-   trocar banco sem reescrever domínio;
-   evoluir REST/Kafka sem alterar entidades;
-   manter regras em um lugar claro;
-   evitar que controller vire lugar de regra;
-   evitar que entidade JPA vire todo o domínio;
-   construir o sistema por incrementos.

## Como avaliar se estamos seguindo Clean Architecture

Checklist:

-   domínio não importa framework;
-   caso de uso não conhece controller;
-   caso de uso não conhece JPA;
-   adapter depende da aplicação, não o contrário;
-   regras ficam no domínio;
-   validações técnicas ficam na borda;
-   testes de domínio são rápidos;
-   testes de caso de uso usam fakes;
-   integração com banco aparece só nos adapters.

## Próximo conceito a estudar

Depois do domínio puro, o próximo passo será estudar:

```text
Use Case + Port + Fake Repository
```

Esse será o início do pacote `application`.

