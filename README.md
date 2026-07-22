# Lúmina Finance

Sistema de planejamento financeiro pessoal orientado a compromissos
financeiros, projeções, orçamento e análise.

## Objetivo

Construir um ERP financeiro pessoal usando Java, Spring Boot,
microserviços e Clean Architecture.

O sistema deve responder perguntas como:

- quanto vou ter de saldo nos próximos meses?
- quanto já comprometi do meu futuro?
- quando termino de pagar minhas dívidas?
- quanto custa manter cada área da minha vida?
- quanto cada empreendimento gera ou consome?

## Stack inicial

- Java 25 LTS
- Spring Boot 4.1.0
- MySQL
- Flyway
- Kafka
- Keycloak
- Spring Cloud Gateway
- Docker Compose
- Testcontainers
- Micrometer
- Prometheus
- Grafana
- OpenTelemetry

## Arquitetura

O projeto será construído com Clean Architecture desde o início, mantendo
domínio e casos de uso independentes de Spring, JPA, Kafka e HTTP.

Direção das dependências:

```text
adapters -> application -> domain
```

Cada serviço é um projeto Spring Boot independente e possui seu próprio
`pom.xml`. Não há POM Maven pai no repositório.

## Serviços planejados

- `financial-structure-service`
- `financial-commitment-service`
- `financial-projection-service`
- `financial-planning-service`
- `financial-analytics-service`
- `asset-service`
- integração com Keycloak

## Ordem inicial de construção

1. Plataforma local
2. `financial-structure-service`
3. `financial-commitment-service`
4. `financial-projection-service`
5. Integração básica com Keycloak e Spring Security

## Portas locais

Infraestrutura:

```text
MySQL: 3307
Kafka: 19092
Keycloak: 18080
```

Serviços:

```text
api-gateway: 7070
financial-structure-service: 7071
financial-commitment-service: 7072
financial-projection-service: 7073
financial-planning-service: 7074
financial-analytics-service: 7075
asset-service: 7076
identity-service: 7077
```

## Documentação

A documentação de domínio e arquitetura está versionada no próprio
repositório:

```text
docs/
```

Documento principal:

```text
docs/Projeto-ERP-Financeiro-Pessoal-Evolucao.md
```
