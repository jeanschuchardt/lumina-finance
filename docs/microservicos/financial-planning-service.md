# financial-planning-service

## Objetivo

Gerenciar orçamento, metas e planejamento financeiro mensal.

Este serviço responde perguntas como:

-   quanto posso gastar em cada categoria?
-   quanto planejei para cada contexto?
-   estou acima ou abaixo do orçamento?
-   quais metas financeiras quero atingir?

## Responsabilidades

-   orçamento mensal;
-   metas financeiras;
-   limites por categoria;
-   limites por contexto;
-   cenários de planejamento;
-   acompanhamento de planejado x comprometido.

## Fora do escopo

-   registrar compras;
-   pagar compromissos;
-   cadastrar cartões;
-   calcular dashboards históricos completos;
-   controlar patrimônio.

## Modelo de domínio inicial

Entidades e conceitos:

-   `MonthlyBudget`
    -   orçamento de um mês;
    -   contexto financeiro;
    -   receitas planejadas;
    -   despesas planejadas.
-   `BudgetLine`
    -   categoria;
    -   centro de custo;
    -   limite planejado.
-   `FinancialGoal`
    -   meta de reserva;
    -   meta de quitação;
    -   meta de investimento futuro.
-   `PlanningScenario`
    -   cenário pessimista;
    -   cenário realista;
    -   cenário otimista.

## Regras de domínio

-   orçamento pertence a um mês e a um contexto;
-   uma linha de orçamento pode estar associada a categoria e centro de
    custo;
-   compromissos futuros podem consumir orçamento planejado;
-   metas devem ter valor alvo e prazo;
-   cenários de planejamento não devem alterar a execução real.

## Eventos consumidos

-   `CommitmentCreated`
-   `CommitmentSettled`
-   `IncomeExpected`
-   `IncomeReceived`

## Eventos publicados

-   `BudgetDefined`
-   `BudgetExceeded`
-   `GoalCreated`
-   `GoalAchieved`
-   `PlanningScenarioCreated`

## BDD

### Funcionalidade: Orçamento mensal

Cenário: Criar orçamento para a Casa

-   Dado que existe o contexto Casa
-   Quando Jean cria o orçamento do mês
-   Então o sistema deve registrar limites por categoria
-   E deve permitir comparar o planejado com compromissos assumidos

Cenário: Compromisso futuro consome orçamento

-   Dado que existe orçamento definido para uma categoria
-   Quando um compromisso financeiro é criado nessa categoria
-   Então o valor comprometido deve ser considerado no acompanhamento do
    orçamento

### Funcionalidade: Meta financeira

Cenário: Criar meta de quitar dívida

-   Dado que existem compromissos futuros de empréstimo
-   Quando Jean cria uma meta de quitação
-   Então o sistema deve acompanhar o progresso até o valor alvo

### Funcionalidade: Cenário de planejamento

Cenário: Criar cenário pessimista

-   Dado que Jean quer avaliar risco financeiro
-   Quando ele cria um cenário com redução de receita
-   Então o sistema deve permitir comparar o cenário com o planejamento
    base

## Questões em aberto

-   orçamento será anual com divisão mensal ou mensal independente?
-   metas entram nos primeiros incrementos ou na fase seguinte?
-   acompanhamento de orçamento será por evento ou consulta ao serviço de
    compromissos?
-   orçamento deve bloquear registros ou apenas alertar?

