# financial-commitment-service

## Objetivo

Gerenciar compromissos financeiros, receitas, pagamentos e movimentações.

Este é o serviço central do domínio. Ele transforma eventos financeiros
em obrigações futuras e registra a execução dessas obrigações.

## Responsabilidades

-   compras;
-   parcelas;
-   lançamentos futuros;
-   faturas de cartão;
-   compromissos financeiros;
-   empréstimos;
-   assinaturas;
-   contas recorrentes;
-   receitas previstas;
-   receitas realizadas;
-   entradas previstas de salário;
-   pagamentos;
-   transferências;
-   reembolsos;
-   aportes.

## Fora do escopo

-   cadastrar contas, cartões e categorias;
-   autenticar usuários;
-   gerar dashboards consolidados;
-   definir orçamento mensal;
-   controlar patrimônio.

## Modelo de domínio inicial

Entidades e conceitos:

-   `FinancialCommitment`
    -   obrigação financeira futura;
    -   valor;
    -   data de vencimento;
    -   status;
    -   contexto financeiro;
    -   categoria;
    -   centro de custo;
    -   responsável;
    -   meio de pagamento.
-   `Purchase`
    -   compra à vista;
    -   compra parcelada.
-   `Installment`
    -   parcela gerada a partir de uma compra.
-   `CardStatement`
    -   fatura de cartão por período;
    -   fechamento;
    -   vencimento;
    -   lançamentos incluídos.
-   `CardStatementEntry`
    -   lançamento que entra em uma fatura;
    -   pode representar parcela, compra à vista ou assinatura.
-   `BillingCycle`
    -   ciclo da fatura do cartão;
    -   define a partir de qual dia uma compra entra em determinada
        fatura.
-   `FinancialCycle`
    -   ciclo financeiro usado para organizar receitas, contas e
        compromissos;
    -   não precisa ser igual ao mês calendário.
-   `PaymentMonth`
    -   mês/ciclo em que o compromisso vai pesar no caixa;
    -   pode ser diferente do mês em que a compra foi feita.
-   `FinancialPaymentPeriod`
    -   período financeiro definido pelo conjunto de compromissos que
        serão pagos em um mês de caixa;
    -   combina faturas de cartão, contas fixas, assinaturas,
        parcelamentos e outros vencimentos.
-   `Loan`
    -   empréstimo com parcelas e data de quitação prevista.
-   `Subscription`
    -   compromisso recorrente.
-   `Income`
    -   receita prevista;
    -   receita realizada.
-   `SalaryIncome`
    -   entrada recorrente de salário;
    -   pode ocorrer em datas específicas do mês, como dias 10 e 15.
-   `Payment`
    -   execução de um compromisso.
-   `Transfer`
    -   movimentação entre contas.
-   `Reimbursement`
    -   devolução de valor pago por outro contexto ou participante.
-   `Contribution`
    -   aporte feito em um contexto.

## Regras de domínio

-   toda obrigação futura deve ser representada como
    `FinancialCommitment`;
-   uma compra parcelada deve gerar um compromisso por parcela;
-   cada parcela de cartão deve ser associada à fatura correta de acordo
    com a regra de fechamento e vencimento do cartão;
-   o ciclo da fatura pode começar em um dia específico do mês;
-   uma compra feita após o início/fechamento definido do cartão deve
    entrar na fatura correspondente ao período correto;
-   uma compra parcelada deve permitir visualizar o que entra na fatura
    atual e o que entra nas faturas futuras;
-   uma assinatura deve gerar compromissos recorrentes;
-   assinatura paga no cartão deve gerar lançamentos futuros no cartão;
-   lançamentos futuros devem poder ser consultados por cartão;
-   lançamentos futuros devem poder ser consultados por mês;
-   lançamentos futuros devem poder ser filtrados por contexto,
    categoria, centro de custo e responsável;
-   itens dentro de uma fatura devem preservar centro de custo para
    análise, mesmo que a saída de caixa agregada seja o pagamento da
    fatura;
-   compromissos podem ser consultados por mês calendário ou por ciclo
    financeiro configurado;
-   o ciclo financeiro pessoal pode ter datas de referência próprias,
    como recebimentos nos dias 10 e 15 e pagamento de contas após o dia
    15;
-   uma compra feita em julho pode gerar impacto financeiro em agosto se
    entrar na fatura paga em agosto;
-   uma conta fixa deve impactar o mês/ciclo em que vence ou será paga;
-   a visão de "quanto já tenho gasto para agosto" deve considerar todos
    os compromissos com pagamento previsto em agosto, mesmo que tenham
    origem em julho;
-   o mês financeiro de agosto não é necessariamente de 1 de agosto a 31
    de agosto;
-   para visão de caixa, "agosto" representa tudo que será pago em
    agosto;
-   se o cartão tem ciclo de 8 de julho a 7 de agosto e a fatura será
    paga em agosto, os lançamentos desse ciclo pertencem ao comprometido
    de agosto;
-   contas fixas como luz, água, telefone e internet pertencem ao mês de
    pagamento/vencimento, por exemplo agosto quando vencem a partir do
    dia 10 de agosto;
-   assinaturas recorrentes no cartão entram na fatura conforme o ciclo
    do cartão;
-   compras parceladas pertencem ao mês da fatura de cada parcela;
-   uma receita prevista não é o mesmo que uma receita realizada;
-   salário pode ser cadastrado como receita recorrente prevista;
-   receitas recorrentes devem compor a visão futura do mês financeiro;
-   pagar um compromisso não apaga o compromisso original;
-   o contexto financeiro é independente do cartão usado;
-   o cartão define o meio de pagamento e a fatura, mas não define o
    contexto financeiro, categoria ou centro de custo da compra;
-   transferências entre contas não devem ser tratadas como despesa;
-   reembolso reduz o impacto financeiro de quem pagou originalmente;
-   aporte aumenta o saldo disponível de um contexto.

## Eventos publicados

-   `CommitmentCreated`
-   `CommitmentSettled`
-   `CommitmentCancelled`
-   `InstallmentsGenerated`
-   `IncomeExpected`
-   `IncomeReceived`
-   `PaymentRegistered`
-   `TransferRegistered`
-   `ReimbursementRegistered`
-   `ContributionRegistered`
-   `LoanRegistered`

## BDD

### Funcionalidade: Compra parcelada

Cenário: Registrar compra de notebook em 12 parcelas

-   Dado que existe o contexto Casa
-   E existe o cartão Nubank Jean
-   Quando Jean registra uma compra de notebook em 12 parcelas
-   Então o sistema deve gerar 12 compromissos financeiros mensais
-   E cada compromisso deve ter valor, vencimento, categoria, contexto e
    meio de pagamento

Cenário: Registrar compra do Rezo com cartão pessoal

-   Dado que existe o contexto Rezo
-   E existe o cartão Nubank Jean
-   Quando Jean registra uma compra para o Rezo usando o cartão Nubank
    Jean
-   Então o compromisso deve pertencer ao contexto Rezo
-   E o meio de pagamento deve ser o cartão Nubank Jean
-   E o responsável pelo pagamento deve ser Jean

### Funcionalidade: Fatura de cartão e lançamentos futuros

Cenário: Compra entra na fatura conforme ciclo do cartão

-   Dado que o cartão Nubank Jean inicia o ciclo da fatura no dia 8
-   E possui dia de vencimento configurado
-   Quando Jean registra uma compra no cartão após o dia 8
-   Então a compra deve entrar na fatura correspondente ao novo ciclo do
    cartão
-   E não deve ser agrupada apenas pelo mês calendário da data da compra

Cenário: Compra parcelada entra na fatura atual e nas próximas faturas

-   Dado que existe o cartão Nubank Jean com regra de fechamento e
    vencimento
-   Quando Jean registra uma compra parcelada em 3 vezes nesse cartão
-   Então o sistema deve gerar 3 lançamentos futuros
-   E cada lançamento deve ser associado ao mês de fatura correspondente
-   E deve ser possível identificar qual parcela entra na fatura atual
-   E deve ser possível identificar quais parcelas entram nas próximas
    faturas

Cenário: Consultar lançamentos futuros totais por cartão

-   Dado que existem compras parceladas e assinaturas no cartão Nubank
    Jean
-   Quando Jean consulta os lançamentos futuros desse cartão
-   Então o sistema deve retornar todos os lançamentos futuros do cartão
-   E deve separar lançamentos por mês de fatura
-   E deve informar o total futuro por mês

Cenário: Consultar lançamentos futuros por mês

-   Dado que existem lançamentos futuros em vários cartões
-   Quando Jean consulta os lançamentos futuros de um mês
-   Então o sistema deve retornar os lançamentos previstos para aquele
    mês
-   E deve permitir agrupar por cartão
-   E deve permitir agrupar por contexto financeiro
-   E deve permitir agrupar por categoria

Cenário: Consultar compromissos futuros do próximo ciclo financeiro

-   Dado que Jean está no ciclo financeiro de julho
-   E existem assinaturas previstas para agosto
-   E existem contas fixas da Casa previstas para agosto
-   E existem parcelas de cartão que entram nas faturas de agosto
-   Quando Jean consulta o que já está comprometido para agosto
-   Então o sistema deve somar assinaturas previstas
-   E deve somar contas fixas previstas
-   E deve somar parcelas e lançamentos futuros de cartão
-   E deve apresentar o total comprometido por contexto, cartão e
    categoria

Cenário: Consultar quanto já está comprometido para agosto estando em julho

-   Dado que Jean está em julho
-   E existem compras feitas no cartão em julho que serão pagas na fatura
    de agosto
-   E existem boletos de luz, água, telefone e internet com vencimento em
    agosto
-   E existem assinaturas recorrentes com cobrança prevista em agosto
-   Quando Jean consulta quanto já está comprometido para agosto
-   Então o sistema deve somar a fatura de cartão prevista para agosto
-   E deve somar boletos e contas fixas com vencimento em agosto
-   E deve somar assinaturas previstas para agosto
-   E deve separar os valores por contexto financeiro
-   E deve permitir detalhar os valores por centro de custo
-   E deve permitir detalhar a origem de cada compromisso

Cenário: Definir comprometido de agosto pelo ciclo da fatura e vencimentos

-   Dado que o cartão de crédito possui ciclo de 8 de julho a 7 de agosto
-   E a fatura desse ciclo será paga em agosto
-   E existem contas fixas com vencimento em agosto a partir do dia 10
-   E existem assinaturas recorrentes cobradas no cartão durante esse
    ciclo
-   E existem compras parceladas com parcelas entrando na fatura de
    agosto
-   Quando Jean consulta o mês financeiro de agosto
-   Então o sistema deve incluir todos os lançamentos do cartão que
    pertencem à fatura de agosto
-   E deve incluir contas fixas com vencimento/pagamento em agosto
-   E deve incluir assinaturas recorrentes que entram na fatura de agosto
-   E deve incluir parcelas pertencentes à fatura de agosto
-   E deve permitir detalhar os lançamentos por centro de custo
-   E não deve limitar a consulta ao intervalo de 1 a 31 de agosto

### Funcionalidade: Assinaturas no cartão

Cenário: Assinatura pessoal recorrente no cartão

-   Dado que existe o contexto Casa
-   E existe a categoria Assinaturas Pessoais
-   E existe o cartão Nubank Jean
-   Quando Jean cadastra uma assinatura da Netflix paga no cartão Nubank
    Jean
-   Então o sistema deve gerar lançamentos recorrentes futuros no cartão
-   E cada lançamento deve pertencer ao contexto Casa
-   E cada lançamento deve usar a categoria Assinaturas Pessoais

Cenário: Assinatura de outro contexto paga no cartão pessoal

-   Dado que existe o contexto Rezo
-   E existe o cartão Nubank Jean
-   Quando Jean cadastra uma assinatura usada pelo Rezo e paga no cartão
    Nubank Jean
-   Então os lançamentos recorrentes devem pertencer ao contexto Rezo
-   E o meio de pagamento deve continuar sendo o cartão Nubank Jean
-   E os lançamentos devem aparecer nas faturas futuras do cartão

### Funcionalidade: Pagamento de compromisso

Cenário: Pagar uma parcela em aberto

-   Dado que existe um compromisso financeiro pendente
-   Quando Jean registra o pagamento desse compromisso
-   Então o compromisso deve mudar para pago
-   E o pagamento deve ser registrado com data, valor e conta de saída

### Funcionalidade: Receita prevista e realizada

Cenário: Registrar salário recorrente

-   Dado que Jean recebe salário em datas específicas do mês
-   Quando ele cadastra uma receita recorrente de salário nos dias 10 e
    15
-   Então o sistema deve gerar entradas previstas para os meses futuros
-   E essas entradas devem compor a visão de fluxo de caixa

Cenário: Registrar receita prevista

-   Dado que Jean espera receber um contrato no próximo mês
-   Quando ele registra uma receita prevista
-   Então essa receita deve entrar na projeção futura
-   E ainda não deve ser considerada receita realizada

Cenário: Realizar uma receita prevista

-   Dado que existe uma receita prevista pendente
-   Quando o valor é recebido em uma conta
-   Então a receita deve ser marcada como realizada
-   E deve gerar evento para projeção e analytics

### Funcionalidade: Empréstimo

Cenário: Registrar empréstimo da Casa

-   Dado que o contexto Casa existe
-   Quando Jean cadastra um empréstimo com parcelas mensais
-   Então o sistema deve gerar compromissos futuros para cada parcela
-   E deve permitir calcular a data prevista de quitação

## Questões em aberto

-   `FinancialCommitment` deve ser entidade única com tipo ou hierarquia
    selada de tipos de compromisso?
-   compras e parcelas ficam na mesma raiz agregada?
-   receitas previstas devem ser compromissos positivos ou conceito
    separado?
-   pagamentos parciais serão permitidos nos primeiros incrementos?
-   correção de juros de empréstimos entra nos primeiros incrementos?
-   regra de fechamento e vencimento do cartão fica copiada no
    compromisso ou consultada no `financial-structure-service`?
-   fatura de cartão será entidade persistida ou visão calculada a partir
    dos compromissos?
-   assinatura gera compromissos futuros antecipadamente ou sob demanda
    por janela de projeção?
-   ciclo financeiro será configurado por participante, por contexto ou
    global para a Casa?
-   "mês financeiro" deve ser persistido como configuração própria ou
    calculado a partir de datas de referência?
