# Service Discovery

## Decisão atual

Não usar Discovery Service nos primeiros incrementos.

O `api-gateway` fará roteamento direto para URLs configuradas por
variável de ambiente, usando portas locais fixas.

Exemplo:

```text
api-gateway                  7070
financial-structure-service  7071
financial-commitment-service 7072
financial-projection-service 7073
financial-planning-service   7074
financial-analytics-service  7075
asset-service                7076
identity-service             7077
```

## Motivo

A arquitetura inicial terá:

-   poucos serviços;
-   execução local previsível;
-   portas fixas;
-   Docker Compose;
-   rotas configuradas por variável de ambiente;
-   foco principal em domínio, Clean Architecture, Spring Boot, banco,
    Flyway e Kafka.

Adicionar Eureka, Consul ou outro mecanismo de descoberta agora
aumentaria a complexidade operacional sem entregar valor imediato para o
os primeiros incrementos.

## Como o gateway resolve os serviços nos primeiros incrementos

O gateway usa URLs explícitas:

```yaml
FINANCIAL_STRUCTURE_SERVICE_URL=http://localhost:7071
FINANCIAL_COMMITMENT_SERVICE_URL=http://localhost:7072
FINANCIAL_PROJECTION_SERVICE_URL=http://localhost:7073
```

No ambiente local, essas URLs apontam para portas fixas.

Em ambiente online, podem apontar para:

-   host interno;
-   DNS privado;
-   service name do provedor;
-   serviço Kubernetes;
-   load balancer interno.

## Quando reavaliar

Reavaliar Discovery Service quando houver:

-   múltiplas instâncias do mesmo serviço;
-   escala horizontal;
-   serviços subindo e descendo dinamicamente;
-   hosts ou IPs variáveis;
-   necessidade de balanceamento entre instâncias;
-   deploy em infraestrutura sem DNS/service discovery próprio;
-   objetivo explícito de estudar service discovery.

## Opções futuras

### Continuar sem Discovery Service

Usar DNS, variáveis de ambiente e load balancers gerenciados.

Essa opção pode ser suficiente se o deploy for em uma plataforma que já
oferece descoberta de serviços.

### Kubernetes

Se o projeto for publicado em Kubernetes, o próprio cluster pode resolver
serviços por DNS interno.

Nesse cenário, Eureka pode ser desnecessário.

Exemplo:

```text
http://financial-structure-service:7071
http://financial-commitment-service:7072
```

### Eureka

Pode ser usado se o objetivo for estudar o ecossistema Spring Cloud
Netflix ou se a infraestrutura exigir descoberta dinâmica fora de
Kubernetes.

Impactos:

-   mais um serviço para subir;
-   dependência adicional;
-   configuração no gateway;
-   configuração nos microserviços;
-   mais um ponto de falha operacional.

### Consul

Pode ser considerado se houver interesse em service discovery,
health checks e configuração distribuída com ferramenta externa ao
ecossistema Spring.

## Relação com Clean Architecture

Service Discovery é detalhe de infraestrutura.

Ele não deve afetar:

-   domínio;
-   casos de uso;
-   entidades;
-   value objects;
-   regras financeiras.

Se for adicionado futuramente, a mudança deve ficar restrita a:

-   configuração do gateway;
-   configuração dos serviços;
-   infraestrutura de deploy;
-   clients/adapters de saída, se necessário.
