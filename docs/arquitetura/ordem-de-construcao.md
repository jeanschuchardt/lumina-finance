# Ordem de construção dos serviços

## Objetivo

Construir o sistema em uma ordem que valide o domínio cedo, reduza
retrabalho e permita uma evolução incremental funcional.

## Ordem recomendada

1.  plataforma local;
2.  `financial-structure-service`;
3.  `financial-commitment-service`;
4.  `financial-projection-service`;
5.  integração básica com Keycloak e Spring Security;
6.  `financial-planning-service`;
7.  `financial-analytics-service`;
8.  `asset-service`.

## 1. Plataforma local

Antes dos serviços de negócio:

-   Docker Compose;
-   MySQL;
-   databases por serviço;
-   usuários de banco por serviço;
-   Kafka;
-   Keycloak;
-   profiles Spring;
-   `.env.example`;
-   Actuator;
-   logs;
-   health checks.

## 2. financial-structure-service

Primeiro serviço de domínio.

Motivo:

-   define contextos financeiros;
-   define contas;
-   define cartões;
-   define categorias;
-   define centros de custo;
-   define participantes.

Os demais serviços dependem dessas referências.

## 3. financial-commitment-service

Serviço central do domínio.

Motivo:

-   registra compras;
-   gera parcelas;
-   cria compromissos futuros;
-   registra receitas previstas;
-   registra pagamentos;
-   representa o conceito principal do sistema.

## 4. financial-projection-service

Entrega a principal pergunta de negócio:

```text
quanto vou ter de saldo nos próximos meses?
```

Motivo:

-   usa estruturas financeiras;
-   usa compromissos futuros;
-   usa receitas previstas;
-   valida o valor prático dos primeiros incrementos.

## 5. Keycloak e Spring Security básico

Nos primeiros incrementos, usar Keycloak diretamente.

Evitar `identity-service` completo no começo, a menos que exista
necessidade de:

-   perfil complementar;
-   vínculo usuário-participante;
-   convites;
-   gestão de organizações.

## 6. financial-planning-service

Depois da projeção básica:

-   orçamento mensal;
-   metas;
-   limites por categoria;
-   cenários.

## 7. financial-analytics-service

Depois que houver dados e eventos:

-   dashboards;
-   indicadores;
-   previsto x realizado;
-   custos por contexto;
-   custos por categoria;
-   histórico.

## 8. asset-service

Fase futura:

-   patrimônio;
-   imóveis;
-   veículos;
-   equipamentos;
-   evolução patrimonial.

## Estratégia de implementação

Criar um padrão sólido no primeiro serviço e replicar:

-   estrutura de pacotes;
-   Clean Architecture;
-   Flyway;
-   Dockerfile;
-   Testcontainers;
-   Actuator;
-   exceptions;
-   logs;
-   OpenAPI;
-   pipeline.
