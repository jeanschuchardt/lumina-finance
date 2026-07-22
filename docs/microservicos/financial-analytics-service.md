# financial-analytics-service

## Objetivo

Gerar dashboards, indicadores e análises históricas.

Este serviço transforma dados operacionais e eventos em leitura gerencial.

## Responsabilidades

-   dashboards;
-   indicadores financeiros;
-   previsto x realizado;
-   custos por contexto;
-   custos por categoria;
-   evolução histórica;
-   análise de compromissos;
-   análise de receitas.

## Fora do escopo

-   registrar compromissos;
-   alterar orçamento;
-   cadastrar estruturas financeiras;
-   calcular projeção operacional em tempo real.

## Modelo de domínio inicial

Entidades e conceitos:

-   `FinancialIndicator`
    -   indicador calculado.
-   `ContextCostSummary`
    -   custos por contexto.
-   `CategoryCostSummary`
    -   custos por categoria.
-   `ExpectedVsActualSummary`
    -   comparação entre previsto e realizado.
-   `DebtEvolutionSummary`
    -   evolução das obrigações.

## Regras de domínio

-   analytics deve consumir eventos e montar modelos de leitura;
-   indicadores não devem ser fonte de verdade operacional;
-   divergências devem poder ser reconstruídas a partir dos eventos ou
    dados operacionais;
-   dashboards devem separar contexto, categoria, centro de custo e
    responsável.

## Eventos consumidos

-   `FinancialContextCreated`
-   `CommitmentCreated`
-   `CommitmentSettled`
-   `IncomeExpected`
-   `IncomeReceived`
-   `BudgetDefined`
-   `PaymentRegistered`
-   `ReimbursementRegistered`
-   `ContributionRegistered`

## Eventos publicados

-   `IndicatorUpdated`
-   `MonthlySummaryUpdated`

## BDD

### Funcionalidade: Custos por contexto

Cenário: Consultar custos do Rezo

-   Dado que existem compromissos pagos e pendentes do Rezo
-   Quando Jean consulta os custos por contexto
-   Então o sistema deve apresentar o total do Rezo
-   E deve separar custos pagos, pendentes e previstos

### Funcionalidade: Previsto x realizado

Cenário: Comparar receita prevista com receita realizada

-   Dado que existiam receitas previstas para um mês
-   E algumas receitas foram realizadas
-   Quando Jean consulta o previsto x realizado
-   Então o sistema deve exibir diferença por contexto e por mês

### Funcionalidade: Evolução das obrigações

Cenário: Ver evolução das dívidas

-   Dado que existem compromissos de empréstimos e parcelas
-   Quando Jean consulta a evolução das obrigações
-   Então o sistema deve mostrar redução ou aumento das obrigações ao
    longo do tempo

## Questões em aberto

-   analytics será alimentado apenas por eventos ou também por consultas
    batch?
-   qual granularidade dos indicadores nos primeiros incrementos?
-   haverá snapshots mensais?
-   dashboards serão servidos por API própria ou via BFF no frontend?

