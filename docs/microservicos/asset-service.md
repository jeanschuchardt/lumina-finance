# asset-service

## Objetivo

Gerenciar patrimônio e ativos financeiros ou físicos.

Este serviço é fase futura e complementa a visão de fluxo de caixa com
visão patrimonial.

## Responsabilidades

-   patrimônio;
-   imóveis;
-   veículos;
-   equipamentos;
-   investimentos futuros;
-   depreciação ou valorização;
-   vínculo de ativos com contextos financeiros.

## Fora do escopo

-   registrar compras do dia a dia;
-   controlar orçamento;
-   autenticar usuários;
-   calcular fluxo de caixa operacional.

## Modelo de domínio inicial

Entidades e conceitos:

-   `Asset`
    -   ativo patrimonial.
-   `Property`
    -   imóvel.
-   `Vehicle`
    -   veículo.
-   `Equipment`
    -   equipamento.
-   `AssetValuation`
    -   avaliação de valor ao longo do tempo.
-   `AssetOwnership`
    -   vínculo entre ativo, contexto e participante.

## Regras de domínio

-   um ativo pode pertencer a um contexto financeiro;
-   um ativo pode ter valor de aquisição e valor atual estimado;
-   um ativo pode ser financiado por compromissos financeiros;
-   patrimônio não deve ser confundido com saldo de caixa;
-   venda de ativo pode gerar receita realizada.

## Eventos consumidos

-   `CommitmentCreated`
-   `CommitmentSettled`
-   `IncomeReceived`

## Eventos publicados

-   `AssetRegistered`
-   `AssetValuationUpdated`
-   `AssetSold`

## BDD

### Funcionalidade: Cadastro de ativo

Cenário: Cadastrar veículo

-   Dado que Jean possui um veículo
-   Quando ele cadastra o veículo como ativo
-   Então o sistema deve registrar valor de aquisição, contexto e
    responsável

### Funcionalidade: Atualização de valor patrimonial

Cenário: Atualizar valor estimado de um imóvel

-   Dado que existe um imóvel cadastrado
-   Quando Jean informa um novo valor estimado
-   Então o sistema deve manter o histórico de avaliação

### Funcionalidade: Ativo financiado

Cenário: Relacionar ativo a financiamento

-   Dado que existe um ativo cadastrado
-   E existem compromissos financeiros de financiamento
-   Quando Jean vincula o financiamento ao ativo
-   Então o sistema deve permitir acompanhar patrimônio e obrigação
    relacionada

## Questões em aberto

-   investimentos entram neste serviço ou em serviço separado?
-   patrimônio entra depois de analytics ou antes?
-   haverá integração com compromissos para financiamento nos primeiros incrementos futuro?

