# financial-structure-service

## Objetivo

Gerenciar a estrutura financeira usada pelos demais serviços.

## Features refinadas

-   [[microservicos/financial-structure-service/features/financial-context|Gerenciar contexto financeiro]]
-   [[microservicos/financial-structure-service/clean-architecture-guia-de-estudo|Clean Architecture no financial-structure-service]]

Este serviço define as referências estruturais que permitem classificar,
organizar e validar operações financeiras em outros contextos do sistema.

Ele responde perguntas como:

-   quais contextos financeiros existem?
-   quais participantes podem atuar em cada contexto?
-   quais contas e cartões existem como meios financeiros?
-   quais categorias e centros de custo podem classificar uma operação?
-   uma estrutura ainda está ativa ou existe apenas para histórico?

## Fronteira do serviço

O `financial-structure-service` mantém estruturas financeiras e suas
regras de validade.

Ele define:

-   contextos financeiros;
-   participantes;
-   vínculos entre participantes e contextos;
-   contas bancárias;
-   cartões;
-   categorias;
-   centros de custo.

Ele não registra:

-   compras;
-   compromissos financeiros;
-   pagamentos;
-   receitas realizadas;
-   transferências;
-   reembolsos;
-   aportes;
-   projeções;
-   orçamento;
-   patrimônio.

Ele não calcula:

-   saldo atual;
-   saldo projetado;
-   fluxo de caixa;
-   evolução de dívidas;
-   previsto x realizado;
-   consumo de orçamento.

## Linguagem ubíqua

### Contexto financeiro

Um contexto financeiro representa algo com um objetivo financeiro claro.

Ele expressa uma área de organização onde podem existir saídas de
dinheiro e, eventualmente, entradas de dinheiro.

Exemplos iniciais:

-   Casa;
-   Empresa de Software;
-   Rezo;
-   Fran.

Um contexto financeiro não precisa representar uma pessoa jurídica,
pessoa física, CPF ou CNPJ. Ele pode representar uma pessoa, família,
empresa, empreendimento, projeto ou área da vida.

O contexto financeiro indica **para quem ou para qual objetivo financeiro
a operação pertence**.

Exemplo:

-   uma compra de insumos para cerimônia do Rezo pertence ao contexto
    financeiro Rezo, mesmo que tenha sido paga com o cartão de crédito de
    Jean.

### Participante

Participante é uma pessoa real que usa ou participa do sistema.

Exemplos:

-   Jean;
-   Fran.

No modelo inicial, todo participante deve estar vinculado a um usuário do
sistema.

### Conta bancária

Conta bancária representa um meio financeiro onde dinheiro pode entrar ou
sair.

Uma conta não pertence obrigatoriamente a um único contexto financeiro.
Ela pode ser usada por mais de um contexto.

O saldo inicial pode ser informado no cadastro, mas o saldo corrente não
é responsabilidade deste serviço.

### Cartão

Cartão representa um meio de pagamento.

Um cartão de crédito pertence a uma instituição e a uma pessoa. Ele pode
ser usado para despesas de outro contexto financeiro.

Exemplo:

-   cartão de Jean pagando uma despesa do Rezo.

### Categoria

Categoria classifica a natureza da operação financeira.

Categorias são globais no modelo inicial, podem ter hierarquia e devem
ser dinâmicas/configuráveis pelo usuário.

A quantidade e os nomes das categorias não devem ser fixos no código.

Exemplos:

-   Moradia;
-   Alimentação;
-   Software;
-   Marketing;
-   Impostos.

Exemplos para compras do Rezo:

-   Vela;
-   Lenha;
-   Flora;
-   Incenso;
-   Alimentos;
-   Materiais de cerimônia.

### Centro de custo

Centro de custo agrupa operações para análise gerencial.

Centro de custo é uma subdivisão gerencial dentro de um contexto ou de
uma iniciativa específica. Ele ajuda a responder onde o dinheiro foi
consumido dentro daquele contexto.

Exemplo:

-   contexto financeiro: Rezo;
-   centro de custo: Cerimônia de Julho;
-   categoria: Velas;
-   meio de pagamento: Cartão de crédito Jean.

Nesse exemplo, o contexto financeiro não é o cartão e também não é
exatamente a categoria. O contexto diz que a compra pertence ao Rezo. O
centro de custo indica em qual iniciativa do Rezo a compra foi usada. A
categoria indica a natureza do gasto.

O sistema deve permitir visão por centro de custo para entender quanto
cada iniciativa, área ou frente consumiu em um período financeiro.

Centros de custo devem ser dinâmicos e configuráveis pelo usuário. A
quantidade e os nomes não devem ser fixos no código.

Centro de custo pode representar:

-   uma frente permanente dentro de um contexto;
-   uma iniciativa temporária;
-   uma pessoa dentro de um contexto;
-   um evento específico;
-   um agrupamento gerencial amplo.

Exemplos possíveis:

-   Empréstimos;
-   Rezo;
-   Empresa;
-   Assinaturas Jean;
-   Assinaturas Fran;
-   Cerimônia;
-   Viagem Julho 2026;
-   Casa;
-   Operação geral.

Um centro de custo pode representar uma iniciativa temporária, como uma
viagem específica, e receber despesas de categorias diferentes.

Exemplo:

-   centro de custo: Viagem Julho 2026;
-   categorias usadas nesse centro de custo:
    -   Alimentação;
    -   Hospedagem;
    -   Transporte;
    -   Passeios;
    -   Compras.

## Modelo de domínio inicial

Agregados e entidades candidatas:

-   `FinancialContext`;
-   `Participant`;
-   `ContextParticipant`;
-   `BankAccount`;
-   `Card`;
-   `Category`;
-   `CostCenter`.

Value objects candidatos:

-   `FinancialContextName`;
-   `FinancialContextType`;
-   `FinancialContextStatus`;
-   `ParticipantName`;
-   `FiscalDocument`;
-   `BankAccountName`;
-   `InitialBalance`;
-   `CardLimit`;
-   `BillingCycle`;
-   `CategoryName`.

## Decisões de domínio

### Contextos financeiros

-   contextos iniciais: Casa, Empresa de Software, Rezo e Fran;
-   contexto financeiro tem nome obrigatório;
-   contexto financeiro tem tipo obrigatório;
-   tipos de contexto são dinâmicos e cadastráveis;
-   tipos sugeridos para carga inicial:
    -   Pessoal;
    -   Família;
    -   Empresa;
    -   Empreendimento informal;
    -   Projeto;
-   contexto não precisa ter CPF ou CNPJ;
-   dois contextos ativos não podem ter o mesmo nome;
-   contexto pode ser desativado;
-   contexto desativado continua disponível para histórico;
-   contexto só pode ser excluído se não tiver registros vinculados;
-   se tiver registros vinculados, deve ser apenas desativado.
-   contexto financeiro pode existir como principal eixo de análise;
-   em alguns casos, um contexto como Rezo pode funcionar sozinho como
    agrupamento financeiro sem exigir um centro de custo específico;
-   quando houver necessidade de detalhe dentro do contexto, centros de
    custo adicionais podem ser criados, como Retiro, Cerimônia ou Evento
    específico.
-   não criar contexto financeiro específico para Lazer no incremento
    inicial;
-   lazer, viagens e passeios devem ser modelados como centro de custo ou
    categoria dentro do contexto Casa.

### Participantes

-   participante é uma pessoa real;
-   participante é usuário do sistema;
-   uma pessoa pode participar de vários contextos;
-   um contexto pode ter vários participantes;
-   vínculo entre participante e contexto pode ter papel;
-   papéis candidatos:
    -   `OWNER`;
    -   `MEMBER`;
    -   `VIEWER`;
    -   `PAYER`.

### Contas bancárias

-   conta bancária não pertence obrigatoriamente a um contexto;
-   conta pode ser compartilhada entre contextos;
-   conta pode ter saldo inicial;
-   saldo corrente deve ficar em outro serviço;
-   conta pode ser desativada;
-   conta desativada deve permanecer disponível para histórico.

### Cartões

-   cartão de crédito pertence a uma instituição e a uma pessoa;
-   cartão pode ser usado em despesas de outro contexto;
-   cartões não possuem restrição especial por contexto no modelo
    inicial;
-   qualquer cartão cadastrado pode ser usado como meio de pagamento em
    qualquer contexto financeiro;
-   dados mínimos do cartão no início:
    -   nome do cartão;
    -   banco/instituição;
    -   pessoa titular/usuária;
    -   últimos dígitos do cartão, opcional;
-   cartão pode ter limite;
-   cartão pode ter dia de fechamento;
-   cartão pode ter dia de vencimento;
-   configuração estrutural do cartão fica neste serviço;
-   cálculo de fatura, parcelas e lançamentos futuros fica no
    `financial-commitment-service`.

### Categorias e centros de custo

-   categoria é global no modelo inicial;
-   categoria é dinâmica e configurável pelo usuário;
-   centro de custo é dinâmico e configurável pelo usuário;
-   quantidade de categorias e centros de custo não deve ser fixa no
    código;
-   categoria pode ter hierarquia;
-   tags ficam fora dos primeiros incrementos;
-   categoria deve ter pelo menos uma categoria básica após a
    classificação;
-   categoria pode ser criada facilmente sempre que uma nova necessidade
    aparecer;
-   centro de custo é opcional;
-   operação sem categoria deve aparecer como pendente de classificação;
-   operação sem centro de custo não necessariamente é pendente;
-   itens incompletos devem poder ser visualizados e atualizados depois;
-   centro de custo sempre pertence a um contexto financeiro;
-   o mesmo nome de centro de custo pode existir em contextos diferentes;
-   uma operação pode ter contexto financeiro, centro de custo e
    categoria ao mesmo tempo;
-   contexto financeiro, centro de custo, categoria e meio de pagamento
    são dimensões diferentes da operação.
-   centro de custo deve ser usado como dimensão de análise em projeções,
    faturas, compromissos e relatórios.

### Integração

-   outros serviços podem guardar IDs das estruturas quando necessário;
-   este serviço pode publicar eventos quando estruturas forem criadas ou
    alteradas;
-   outros serviços podem consultar este serviço para validar IDs quando
    necessário.
-   Kafka não entra no primeiro ciclo de implementação;
-   eventos de domínio podem existir como objetos do domínio/aplicação,
    mas adapter Kafka fica para incremento posterior.

### Participante x usuário

-   autenticação, senha, login e JWT ficam no Keycloak;
-   `Participant` fica neste serviço;
-   vínculo entre participante e contexto fica neste serviço;
-   participante pode referenciar o usuário autenticado por
    `externalUserId`;
-   `identity-service` fica fora dos primeiros incrementos e só será
    retomado se houver necessidade de perfil avançado, preferências,
    convites ou gestão de identidade complementar.

### Exclusão e histórico

-   exclusão física de contexto não entra no primeiro ciclo;
-   o primeiro comportamento suportado será desativação;
-   contexto desativado não pode ser usado em novas operações;
-   contexto desativado continua disponível para histórico;
-   validação distribuída de registros vinculados fica para incremento
    posterior.

### Viagens e participantes

-   viagem compartilhada por Jean e Fran deve ser modelada dentro do
    contexto Casa;
-   exemplo: centro de custo Viagem Julho 2026 no contexto Casa;
-   participantes envolvidos não precisam ficar no centro de custo no
    primeiro ciclo;
-   participante responsável fica na operação/compromisso.

## Ordem de refinamento

1.  `FinancialContext`;
2.  `Participant`;
3.  vínculo `Participant` x `FinancialContext`;
4.  `BankAccount`;
5.  `Card`;
6.  `Category`;
7.  `CostCenter`.

## Casos de uso candidatos

### FinancialContext

-   criar contexto financeiro;
-   listar contextos financeiros;
-   buscar contexto financeiro por ID;
-   renomear contexto financeiro;
-   desativar contexto financeiro;
-   excluir contexto financeiro sem registros vinculados em incremento
    posterior.

### Participant

-   criar participante;
-   vincular participante a contexto;
-   alterar papel do participante no contexto;
-   remover participante de contexto;
-   listar participantes por contexto.

### BankAccount

-   criar conta bancária;
-   informar saldo inicial;
-   vincular conta a contextos permitidos;
-   desativar conta;
-   listar contas disponíveis.

### Card

-   criar cartão;
-   informar instituição, titular, limite, fechamento e vencimento;
-   desativar cartão;
-   listar cartões disponíveis como meio de pagamento.

### Category

-   criar categoria;
-   criar subcategoria;
-   renomear categoria;
-   desativar categoria;
-   listar categorias ativas;
-   listar operações pendentes de classificação em outro serviço.

### CostCenter

-   criar centro de custo;
-   renomear centro de custo;
-   desativar centro de custo;
-   listar centros de custo.

## BDD

## Prioridade para TDD

Primeiro ciclo:

1.  criar contexto financeiro pessoal;
2.  criar contexto financeiro sem documento;
3.  recusar contexto sem nome;
4.  recusar contexto sem tipo;
5.  recusar nome duplicado entre contextos ativos.

Segundo ciclo:

1.  desativar contexto financeiro;
2.  validar contexto inativo para novas operações;
3.  excluir contexto sem registros vinculados;
4.  recusar exclusão com registros vinculados.

Terceiro ciclo:

1.  participante;
2.  vínculo participante x contexto;
3.  contas;
4.  cartões;
5.  categorias;
6.  centros de custo.

### Funcionalidade: Criar contexto financeiro

Cenário: Criar contexto financeiro pessoal

-   Dado que não existe contexto financeiro ativo chamado Casa
-   Quando eu crio um contexto financeiro chamado Casa do tipo PERSONAL
-   Então o contexto financeiro deve ser criado
-   E deve nascer com status ACTIVE
-   E deve possuir data de criação

Cenário: Criar contexto financeiro sem documento

-   Dado que o Rezo ainda não possui CNPJ
-   Quando eu crio um contexto financeiro chamado Rezo do tipo
    INFORMAL_BUSINESS sem documento fiscal
-   Então o contexto financeiro deve ser criado
-   E não deve exigir CPF ou CNPJ

Cenário: Não permitir contexto financeiro sem nome

-   Quando eu tento criar um contexto financeiro sem nome
-   Então a criação deve ser recusada
-   E o motivo deve indicar que o nome é obrigatório

Cenário: Não permitir contexto financeiro sem tipo

-   Quando eu tento criar um contexto financeiro chamado Casa sem tipo
-   Então a criação deve ser recusada
-   E o motivo deve indicar que o tipo é obrigatório

Cenário: Não permitir dois contextos ativos com o mesmo nome

-   Dado que existe contexto financeiro ativo chamado Casa
-   Quando eu tento criar outro contexto financeiro ativo chamado Casa
-   Então a criação deve ser recusada
-   E o motivo deve indicar que já existe contexto financeiro ativo com
    esse nome

### Funcionalidade: Desativar contexto financeiro

Cenário: Desativar contexto financeiro existente

-   Dado que existe contexto financeiro ativo chamado Rezo
-   Quando eu desativo o contexto financeiro Rezo
-   Então o contexto deve ficar com status INACTIVE
-   E deve continuar disponível para consulta histórica

Cenário: Não usar contexto desativado em novas operações

-   Dado que existe contexto financeiro inativo chamado Rezo
-   Quando outro serviço tentar usar o contexto Rezo em uma nova operação
-   Então o contexto deve ser considerado inválido para novas operações
-   E deve continuar válido para leitura histórica

### Funcionalidade: Excluir contexto financeiro

Cenário: Excluir contexto financeiro sem registros vinculados

-   Dado que existe contexto financeiro sem registros vinculados
-   Quando eu excluo esse contexto financeiro
-   Então o contexto deve ser removido

Cenário: Não excluir contexto financeiro com registros vinculados

-   Dado que existe contexto financeiro com registros vinculados
-   Quando eu tento excluir esse contexto financeiro
-   Então a exclusão deve ser recusada
-   E o sistema deve orientar a desativação do contexto

### Funcionalidade: Participantes

Cenário: Vincular participante a vários contextos

-   Dado que existe o participante Jean
-   E existem os contextos Casa e Rezo
-   Quando Jean é vinculado aos dois contextos
-   Então Jean deve participar de Casa
-   E Jean deve participar de Rezo

Cenário: Vincular vários participantes ao mesmo contexto

-   Dado que existem os participantes Jean e Fran
-   E existe o contexto Casa
-   Quando Jean e Fran são vinculados ao contexto Casa
-   Então Casa deve possuir Jean e Fran como participantes

Cenário: Definir papel do participante no contexto

-   Dado que Jean participa do contexto Casa
-   Quando Jean recebe o papel OWNER nesse contexto
-   Então o vínculo entre Jean e Casa deve registrar o papel OWNER

### Funcionalidade: Contas bancárias

Cenário: Criar conta sem contexto exclusivo

-   Quando eu crio uma conta bancária Nubank
-   Então a conta deve ser criada sem exigir contexto exclusivo
-   E deve poder ser compartilhada com contextos permitidos

Cenário: Informar saldo inicial da conta

-   Quando eu crio uma conta bancária com saldo inicial
-   Então o saldo inicial deve ser registrado como referência inicial
-   E o saldo corrente não deve ser calculado por este serviço

Cenário: Desativar conta bancária

-   Dado que existe uma conta bancária ativa
-   Quando eu desativo essa conta
-   Então ela não deve ser usada em novas operações
-   E deve continuar disponível para histórico

### Funcionalidade: Cartões

Cenário: Criar cartão de crédito para participante

-   Dado que existe o participante Jean
-   Quando eu crio um cartão de crédito Nubank para Jean
-   Então o cartão deve registrar instituição e titular
-   E deve ficar disponível como meio de pagamento

Cenário: Usar cartão em outro contexto

-   Dado que existe o cartão Nubank Jean
-   E existe o contexto Rezo
-   Quando uma despesa futura do Rezo usar o cartão Nubank Jean
-   Então o cartão deve ser aceito como meio de pagamento
-   E o contexto da despesa deve continuar sendo Rezo

### Funcionalidade: Classificação multidimensional da operação

Cenário: Classificar compra do Rezo paga com cartão pessoal

-   Dado que existe o contexto financeiro Rezo
-   E existe o participante Jean
-   E existe o cartão de crédito de Jean
-   E existe o centro de custo Cerimônia de Julho no contexto Rezo
-   E existe a categoria Velas
-   Quando uma compra de insumos para cerimônia for registrada no cartão
    de Jean
-   Então a compra deve poder ser marcada como pertencente ao contexto
    Rezo
-   E deve poder ser associada ao centro de custo Cerimônia de Julho
-   E deve poder ser categorizada como Velas
-   E o meio de pagamento deve continuar sendo o cartão de crédito de
    Jean

### Funcionalidade: Categorias

Cenário: Criar categoria global

-   Quando eu crio a categoria Alimentação
-   Então ela deve ficar disponível para todos os contextos financeiros

Cenário: Criar subcategoria

-   Dado que existe a categoria Alimentação
-   Quando eu crio a subcategoria Mercado
-   Então Mercado deve ficar abaixo de Alimentação

Cenário: Criar categoria dinâmica

-   Quando eu crio uma nova categoria chamada Flora
-   Então a categoria deve ficar disponível para classificar operações
-   E o nome Flora não deve precisar existir previamente no código

Cenário: Operação sem categoria fica pendente de classificação

-   Quando uma operação for registrada sem categoria em outro serviço
-   Então ela deve poder ser visualizada como pendente de classificação
-   E deve poder ser atualizada depois

### Funcionalidade: Centros de custo dinâmicos

Cenário: Criar centro de custo para assinaturas de Jean

-   Quando eu crio um centro de custo chamado Assinaturas Jean
-   Então ele deve ficar disponível para classificar compromissos
-   E o nome Assinaturas Jean não deve precisar existir previamente no
    código

Cenário: Criar centro de custo para empréstimos

-   Quando eu crio um centro de custo chamado Empréstimos
-   Então ele deve ficar disponível para agrupar parcelas de empréstimos
    e financiamentos

Cenário: Renomear centro de custo

-   Dado que existe um centro de custo chamado Assinaturas Jean
-   Quando eu renomeio esse centro de custo
-   Então os compromissos históricos devem continuar vinculados ao mesmo
    centro de custo
-   E novas consultas devem exibir o novo nome

Cenário: Criar centro de custo para uma viagem específica

-   Quando eu crio um centro de custo chamado Viagem Julho 2026
-   Então ele deve poder agrupar despesas de categorias diferentes
-   E deve permitir despesas de alimentação, hospedagem, transporte e
    passeios dentro do mesmo centro de custo

Cenário: Registrar viagem dentro do contexto Casa

-   Dado que existe o contexto financeiro Casa
-   Quando eu crio um centro de custo chamado Viagem Julho 2026
-   Então a viagem deve ser tratada como agrupamento dentro da Casa
-   E não deve exigir um contexto financeiro próprio para Lazer

Cenário: Criar centros de custo pessoais dentro da Casa

-   Dado que existe o contexto financeiro Casa
-   Quando eu crio os centros de custo Gastos Jean, Gastos Fran e Contas
    da Casa
-   Então deve ser possível classificar despesas pessoais de Jean
-   E deve ser possível classificar despesas pessoais de Fran
-   E deve ser possível classificar contas gerais da Casa

Cenário: Não exigir centro de custo em toda operação

-   Dado que centro de custo é opcional
-   Quando uma operação é classificada com categoria, mas sem centro de
    custo
-   Então a operação deve ser considerada classificada
-   E não deve ficar pendente apenas pela ausência de centro de custo

Cenário: Exigir categoria básica para classificação

-   Quando uma operação não possui categoria
-   Então ela deve ser exibida como pendente de classificação
-   E deve poder receber uma categoria criada dinamicamente

Cenário: Usar qualquer cartão em qualquer contexto

-   Dado que existe o cartão de Jean
-   E existe o contexto financeiro Rezo
-   Quando uma compra do Rezo é paga com o cartão de Jean
-   Então o cartão deve ser aceito como meio de pagamento
-   E não deve existir permissão especial do cartão para o contexto

## Endpoints futuros

Os endpoints serão criados depois da validação dos casos de uso.

Candidatos:

-   `POST /financial-contexts`;
-   `GET /financial-contexts`;
-   `GET /financial-contexts/{id}`;
-   `PATCH /financial-contexts/{id}/name`;
-   `PATCH /financial-contexts/{id}/deactivation`;
-   `DELETE /financial-contexts/{id}` em incremento posterior;
-   `POST /participants`;
-   `POST /financial-contexts/{contextId}/participants`;
-   `POST /bank-accounts`;
-   `POST /cards`;
-   `POST /categories`;
-   `POST /cost-centers`.

## Persistência futura

Tabelas candidatas:

-   `financial_contexts`;
-   `participants`;
-   `context_participants`;
-   `bank_accounts`;
-   `bank_account_contexts`;
-   `cards`;
-   `categories`;
-   `cost_centers`.

Campos candidatos para `financial_contexts`:

-   `id`;
-   `name`;
-   `type`;
-   `status`;
-   `document`;
-   `created_at`;
-   `updated_at`;
-   `deactivated_at`.

## Eventos publicados

-   `FinancialContextCreated`;
-   `FinancialContextRenamed`;
-   `FinancialContextDeactivated`;
-   `FinancialContextDeleted` em incremento posterior;
-   `ParticipantCreated`;
-   `ParticipantLinkedToContext`;
-   `ParticipantRoleChanged`;
-   `BankAccountCreated`;
-   `BankAccountDeactivated`;
-   `CardCreated`;
-   `CardDeactivated`;
-   `CategoryCreated`;
-   `CostCenterCreated`.

## Questões em aberto

-   operações pendentes de classificação serão consultadas por este
    serviço ou pelo serviço dono da operação?
-   quais eventos de domínio serão necessários em cada feature completa?
