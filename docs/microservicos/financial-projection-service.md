# financial-projection-service

## Objetivo

Projetar saldo futuro, fluxo de caixa e evolução das obrigações.

Este serviço responde perguntas como:

-   quanto vou ter de saldo nos próximos meses?
-   quanto já comprometi do meu futuro?
-   quando termino de pagar minhas dívidas?
-   qual será meu saldo após receitas e compromissos previstos?

## Responsabilidades

-   saldo projetado;
-   fluxo de caixa futuro;
-   entradas e saídas por mês financeiro;
-   compromissos futuros;
-   receitas previstas;
-   simulações;
-   previsão de quitação de obrigações;
-   visão mensal por conta e por contexto.
-   visão por ciclo financeiro configurado.

## Fora do escopo

-   registrar compras;
-   cadastrar contas;
-   definir orçamento;
-   autenticar usuários;
-   consolidar dashboards históricos avançados.

## Modelo de domínio inicial

Entidades e conceitos:

-   `CashFlowProjection`
    -   projeção de fluxo de caixa por período.
-   `ProjectedCashFlow`
    -   compara entradas e saídas de um mês financeiro;
    -   indica saldo inicial, entradas, saídas e saldo final projetado.
-   `ProjectedMonth`
    -   mês projetado;
    -   saldo inicial;
    -   receitas previstas;
    -   compromissos previstos;
    -   saldo final.
-   `ProjectedFinancialCycle`
    -   ciclo financeiro projetado;
    -   pode começar e terminar em datas diferentes do mês calendário;
    -   considera datas de recebimento e datas recorrentes de pagamento.
-   `CommittedAmount`
    -   total já comprometido para um mês ou ciclo futuro;
    -   soma faturas, parcelas, assinaturas, contas fixas e outros
        compromissos com pagamento previsto no período.
-   `CostCenterProjection`
    -   visão projetada por centro de custo;
    -   permite identificar quanto cada centro de custo já consumiu ou
        consumirá em um período financeiro.
-   `FinancialPaymentPeriod`
    -   período de caixa futuro;
    -   representa tudo que será pago em um determinado mês financeiro,
        mesmo que a origem do gasto esteja em outro mês calendário.
-   `ProjectedBalance`
    -   saldo esperado por conta;
    -   saldo esperado por contexto.
-   `DebtEvolution`
    -   evolução de obrigações abertas.
-   `Scenario`
    -   simulação com alterações temporárias.

## Regras de domínio

-   projeções devem considerar compromissos pendentes;
-   projeções devem considerar receitas previstas;
-   projeções devem considerar salário e outras entradas recorrentes;
-   pagamentos realizados alteram a projeção;
-   compras parceladas impactam os meses futuros;
-   faturas de cartão impactam os ciclos futuros conforme vencimento ou
    data prevista de pagamento;
-   assinaturas e contas fixas devem ser somadas na projeção futura;
-   a projeção deve responder quanto já está comprometido para um mês
    futuro antes desse mês começar;
-   o período de origem da compra não é necessariamente o mesmo período
    de impacto no caixa;
-   compras feitas em julho podem compor o comprometido de agosto quando
    forem pagas na fatura de agosto;
-   contas fixas de agosto devem compor o comprometido de agosto por data
    de vencimento/pagamento;
-   mês financeiro deve ser calculado por impacto de caixa, não apenas
    por mês calendário;
-   para agosto, devem entrar compromissos que serão pagos em agosto,
    incluindo fatura de cartão, contas fixas, assinaturas e parcelas;
-   se a fatura de agosto contém compras do ciclo de 8 de julho a 7 de
    agosto, esses lançamentos compõem o comprometido de agosto;
-   compras parceladas entram no mês financeiro da fatura de cada
    parcela;
-   assinaturas no cartão entram no mês financeiro da fatura em que forem
    cobradas;
-   projeção deve suportar mês calendário e ciclo financeiro configurado;
-   o ciclo financeiro pode considerar recebimentos nos dias 10 e 15 e
    pagamento de contas após o dia 15;
-   a projeção deve mostrar o que entrou e o que saiu no mês financeiro;
-   a projeção deve indicar se as entradas do mês cobrem faturas,
    boletos, assinaturas, parcelas e demais compromissos previstos;
-   a projeção deve permitir visão por centro de custo;
-   faturas devem poder ser detalhadas por centro de custo a partir dos
    itens que compõem a fatura;
-   transferências não devem criar receita ou despesa;
-   cenários não devem alterar os dados reais;
-   a ordem dos meses projetados importa.

## Eventos consumidos

-   `CommitmentCreated`
-   `CommitmentSettled`
-   `CommitmentCancelled`
-   `IncomeExpected`
-   `IncomeReceived`
-   `PaymentRegistered`
-   `TransferRegistered`
-   `LoanRegistered`

## Eventos publicados

-   `ProjectionUpdated`
-   `DebtPayoffDateCalculated`
-   `NegativeBalanceForecasted`

## BDD

### Funcionalidade: Projeção de saldo futuro

Cenário: Projetar saldo dos próximos meses

-   Dado que existem receitas previstas
-   E existem compromissos futuros pendentes
-   Quando Jean solicita a projeção dos próximos 6 meses
-   Então o sistema deve retornar o saldo projetado mês a mês
-   E deve considerar receitas, compromissos e saldo inicial

Cenário: Comparar salário do mês com contas previstas

-   Dado que Jean possui entradas de salário previstas para os dias 10 e
    15
-   E existem faturas de cartão previstas
-   E existem boletos e contas fixas previstas
-   E existem assinaturas e parcelas previstas
-   Quando Jean consulta o fluxo de caixa do mês financeiro
-   Então o sistema deve apresentar o total de entradas previstas
-   E deve apresentar o total de saídas previstas
-   E deve indicar o saldo projetado após os pagamentos
-   E deve permitir detalhar as saídas por cartão, boleto, assinatura,
    contexto, centro de custo e categoria

Cenário: Projetar compromissos do próximo ciclo financeiro

-   Dado que Jean recebe nos dias 10 e 15
-   E paga contas após o dia 15
-   E existem assinaturas previstas
-   E existem contas fixas da Casa previstas
-   E existem parcelas de cartão para o próximo ciclo
-   Quando Jean consulta o ciclo financeiro de agosto
-   Então o sistema deve apresentar o total já comprometido para agosto
-   E deve somar assinaturas, contas fixas e parcelas de cartão
-   E deve separar o resultado por contexto financeiro
-   E deve separar o resultado por cartão quando houver lançamentos de
    cartão

Cenário: Saber em julho quanto já está comprometido para agosto

-   Dado que Jean está em julho
-   E existem compras de cartão feitas em julho que serão pagas em agosto
-   E existem contas fixas com vencimento em agosto
-   E existem assinaturas recorrentes previstas para agosto
-   Quando Jean consulta o comprometido de agosto
-   Então a projeção deve retornar o total já comprometido para agosto
-   E deve incluir fatura de cartão prevista
-   E deve incluir boletos e contas fixas previstas
-   E deve incluir assinaturas previstas
-   E deve permitir detalhar o total por contexto, categoria e cartão
-   E deve permitir detalhar o total por centro de custo

Cenário: Projetar agosto por impacto de caixa e não por mês calendário

-   Dado que o cartão possui ciclo de 8 de julho a 7 de agosto
-   E a fatura desse ciclo será paga em agosto
-   E existem contas fixas com vencimento em agosto
-   E existem assinaturas recorrentes no cartão
-   E existem compras parceladas com parcelas na fatura de agosto
-   Quando Jean consulta a projeção financeira de agosto
-   Então a projeção deve somar a fatura de agosto
-   E deve somar contas fixas com vencimento em agosto
-   E deve somar assinaturas incluídas na fatura de agosto
-   E deve somar parcelas incluídas na fatura de agosto
-   E deve detalhar quanto cada centro de custo representa no
    comprometido de agosto
-   E deve tratar agosto como mês de pagamento, não apenas como intervalo
    de 1 a 31 de agosto

Cenário: Compra parcelada altera projeção futura

-   Dado que existe uma projeção para os próximos meses
-   Quando uma compra parcelada é registrada
-   Então a projeção deve considerar as parcelas nos respectivos meses

### Funcionalidade: Alerta de saldo negativo

Cenário: Detectar saldo negativo futuro

-   Dado que os compromissos futuros superam receitas e saldo disponível
-   Quando a projeção é recalculada
-   Então o sistema deve indicar o primeiro mês com saldo negativo

### Funcionalidade: Simulação

Cenário: Simular quitação antecipada

-   Dado que existe um empréstimo com parcelas futuras
-   Quando Jean simula quitar o empréstimo antecipadamente
-   Então o sistema deve recalcular o fluxo de caixa simulado
-   E não deve alterar os compromissos reais

## Questões em aberto

-   projeção será recalculada sob demanda ou materializada por eventos?
-   a projeção por conta e por contexto será entregue nos primeiros incrementos?
-   projeção por ciclo financeiro entra nos primeiros incrementos ou depois da projeção por
    mês calendário?
-   ciclo financeiro é configurado no `financial-structure-service`,
    `financial-planning-service` ou neste serviço?
-   como tratar atraso de pagamento?
-   cenários serão persistidos ou temporários?
