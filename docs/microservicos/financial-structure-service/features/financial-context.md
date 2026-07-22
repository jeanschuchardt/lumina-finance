# Feature: Gerenciar contexto financeiro

## Objetivo

Permitir cadastrar, consultar e desativar contextos financeiros.

Contexto financeiro é o eixo principal de organização do dinheiro. Ele indica para qual área, pessoa, empreendimento ou objetivo maior uma operação pertence.

Exemplos iniciais:

-   Casa;
-   Empresa de Software;
-   Rezo;
-   Fran.

## Escopo

Inclui:

-   criar tipo de contexto financeiro;
-   criar contexto financeiro;
-   listar contextos financeiros;
-   buscar contexto financeiro por ID;
-   desativar contexto financeiro.

Não inclui no primeiro ciclo:

-   excluir fisicamente contexto;
-   vincular participante;
-   vincular conta;
-   vincular cartão;
-   publicar eventos Kafka;
-   validar registros vinculados em outros serviços.

## Linguagem de domínio

### FinancialContext

Representa uma área de responsabilidade ou organização financeira.

Um contexto pode existir mesmo sem CPF ou CNPJ.

### FinancialContextType

Tipo de contexto financeiro.

Deve ser dinâmico e cadastrável. Não deve ser enum fixo no código.

Tipos sugeridos para carga inicial:

-   Pessoal;
-   Família;
-   Empresa;
-   Empreendimento informal;
-   Projeto.

### FinancialContextStatus

Status operacional do contexto.

Valores:

-   `ACTIVE`;
-   `INACTIVE`.

Pode ser enum no código, porque representa estado interno do ciclo de vida.

### FiscalDocument

Documento opcional do contexto.

Pode representar CPF, CNPJ ou outro identificador futuro, mas não é obrigatório.

## Regras de negócio

-   contexto financeiro deve ter nome obrigatório;
-   nome deve ser normalizado para comparação de duplicidade;
-   contexto financeiro deve ter tipo obrigatório;
-   tipo do contexto deve existir;
-   tipo do contexto deve estar ativo;
-   contexto financeiro nasce com status `ACTIVE`;
-   contexto financeiro pode existir sem documento;
-   dois contextos ativos não podem ter o mesmo nome;
-   contexto inativo não deve ser usado em novas operações;
-   contexto inativo deve continuar disponível para histórico;
-   desativar contexto não apaga dados;
-   exclusão física fica para incremento posterior.

## Casos de uso

### CreateFinancialContextType

Cria um tipo de contexto financeiro.

Regras:

-   nome obrigatório;
-   não permitir dois tipos ativos com o mesmo nome;
-   tipo nasce ativo.

### CreateFinancialContext

Cria um contexto financeiro.

Entrada:

-   nome;
-   ID do tipo;
-   documento opcional.

Regras:

-   nome obrigatório;
-   tipo obrigatório;
-   tipo deve existir;
-   tipo deve estar ativo;
-   não permitir outro contexto ativo com o mesmo nome;
-   contexto nasce ativo.

### ListFinancialContexts

Lista contextos financeiros.

Primeiro ciclo:

-   listar todos;
-   permitir filtrar por status se simples.

### GetFinancialContextById

Busca contexto financeiro por ID.

Regra:

-   se não existir, retornar erro de aplicação.

### DeactivateFinancialContext

Desativa contexto financeiro.

Regras:

-   contexto deve existir;
-   se já estiver inativo, a operação deve ser idempotente;
-   preencher `deactivatedAt`;
-   manter histórico.

## BDD

### Funcionalidade: Tipos de contexto financeiro

Cenário: Criar tipo de contexto financeiro

-   Dado que não existe tipo de contexto ativo chamado Família
-   Quando eu crio o tipo de contexto Família
-   Então o tipo deve ser criado
-   E deve nascer ativo

Cenário: Não permitir tipo de contexto sem nome

-   Quando eu tento criar um tipo de contexto sem nome
-   Então a criação deve ser recusada
-   E o motivo deve indicar que o nome do tipo é obrigatório

Cenário: Não permitir dois tipos ativos com o mesmo nome

-   Dado que existe tipo de contexto ativo chamado Família
-   Quando eu tento criar outro tipo de contexto chamado Família
-   Então a criação deve ser recusada
-   E o motivo deve indicar que já existe tipo ativo com esse nome

### Funcionalidade: Criar contexto financeiro

Cenário: Criar contexto financeiro pessoal

-   Dado que existe o tipo de contexto Pessoal ativo
-   E não existe contexto financeiro ativo chamado Casa
-   Quando eu crio um contexto financeiro chamado Casa do tipo Pessoal
-   Então o contexto financeiro deve ser criado
-   E deve nascer com status ACTIVE
-   E deve referenciar o tipo Pessoal
-   E deve possuir data de criação

Cenário: Criar contexto financeiro sem documento

-   Dado que existe o tipo de contexto Empreendimento informal ativo
-   E o Rezo ainda não possui CNPJ
-   Quando eu crio um contexto financeiro chamado Rezo sem documento
-   Então o contexto financeiro deve ser criado
-   E não deve exigir CPF ou CNPJ

Cenário: Não permitir contexto financeiro sem nome

-   Dado que existe o tipo de contexto Pessoal ativo
-   Quando eu tento criar um contexto financeiro sem nome
-   Então a criação deve ser recusada
-   E o motivo deve indicar que o nome é obrigatório

Cenário: Não permitir contexto financeiro sem tipo

-   Quando eu tento criar um contexto financeiro chamado Casa sem tipo
-   Então a criação deve ser recusada
-   E o motivo deve indicar que o tipo é obrigatório

Cenário: Não permitir contexto financeiro com tipo inexistente

-   Dado que não existe tipo de contexto com o ID informado
-   Quando eu tento criar um contexto financeiro usando esse tipo
-   Então a criação deve ser recusada
-   E o motivo deve indicar que o tipo de contexto não existe

Cenário: Não permitir contexto financeiro com tipo inativo

-   Dado que existe tipo de contexto Pessoal inativo
-   Quando eu tento criar um contexto financeiro chamado Casa com esse tipo
-   Então a criação deve ser recusada
-   E o motivo deve indicar que o tipo de contexto está inativo

Cenário: Não permitir dois contextos ativos com o mesmo nome

-   Dado que existe contexto financeiro ativo chamado Casa
-   E existe o tipo de contexto Pessoal ativo
-   Quando eu tento criar outro contexto financeiro ativo chamado Casa
-   Então a criação deve ser recusada
-   E o motivo deve indicar que já existe contexto financeiro ativo com esse nome

### Funcionalidade: Consultar contexto financeiro

Cenário: Listar contextos financeiros

-   Dado que existem os contextos Casa, Rezo e Empresa de Software
-   Quando eu listo os contextos financeiros
-   Então o sistema deve retornar os contextos cadastrados

Cenário: Buscar contexto financeiro por ID

-   Dado que existe o contexto financeiro Casa
-   Quando eu busco o contexto pelo ID
-   Então o sistema deve retornar os dados do contexto Casa

Cenário: Buscar contexto inexistente

-   Dado que não existe contexto financeiro com o ID informado
-   Quando eu busco o contexto pelo ID
-   Então a consulta deve retornar erro indicando que o contexto não foi encontrado

### Funcionalidade: Desativar contexto financeiro

Cenário: Desativar contexto financeiro ativo

-   Dado que existe contexto financeiro ativo chamado Rezo
-   Quando eu desativo o contexto financeiro Rezo
-   Então o contexto deve ficar com status INACTIVE
-   E deve registrar data de desativação
-   E deve continuar disponível para consulta histórica

Cenário: Desativar contexto financeiro já inativo

-   Dado que existe contexto financeiro inativo chamado Rezo
-   Quando eu solicito a desativação do contexto Rezo novamente
-   Então a operação deve ser concluída sem alterar o estado
-   E o contexto deve continuar inativo

Cenário: Não usar contexto inativo em novas operações

-   Dado que existe contexto financeiro inativo chamado Rezo
-   Quando outro serviço validar esse contexto para uma nova operação
-   Então o contexto deve ser considerado inválido para novas operações
-   E deve continuar válido para leitura histórica

## Ordem dos testes

### Ciclo 1: Domínio puro

1.  criar `FinancialContextType` válido;
2.  recusar `FinancialContextType` sem nome;
3.  criar `FinancialContext` válido;
4.  criar `FinancialContext` sem documento;
5.  recusar `FinancialContext` sem nome;
6.  recusar `FinancialContext` sem tipo;
7.  desativar `FinancialContext`.

### Ciclo 2: Casos de uso com repositório fake

1.  criar tipo de contexto;
2.  recusar tipo duplicado;
3.  criar contexto;
4.  recusar contexto com tipo inexistente;
5.  recusar contexto com tipo inativo;
6.  recusar contexto duplicado ativo;
7.  listar contextos;
8.  buscar contexto por ID;
9.  desativar contexto.

### Ciclo 3: Adapters

1.  migration Flyway;
2.  entidade JPA;
3.  repository adapter;
4.  controller REST;
5.  testes de integração com MySQL/Testcontainers;
6.  eventos de domínio sem Kafka;
7.  adapter Kafka em incremento posterior.

## Modelo de domínio esperado

Classes candidatas:

-   `FinancialContext`;
-   `FinancialContextType`;
-   `FinancialContextStatus`;
-   `FinancialContextName`;
-   `FinancialContextTypeName`;
-   `FiscalDocument`;
-   `DomainEvent`.

Eventos de domínio candidatos:

-   `FinancialContextTypeCreated`;
-   `FinancialContextCreated`;
-   `FinancialContextDeactivated`.

## Portas

### Entrada

-   `CreateFinancialContextTypeUseCase`;
-   `CreateFinancialContextUseCase`;
-   `ListFinancialContextsUseCase`;
-   `GetFinancialContextByIdUseCase`;
-   `DeactivateFinancialContextUseCase`.

### Saída

-   `FinancialContextTypeRepository`;
-   `FinancialContextRepository`;
-   `DomainEventPublisher`.

No primeiro ciclo, `DomainEventPublisher` pode ser fake/no-op.

## Persistência futura

### financial_context_types

-   `id`;
-   `name`;
-   `status`;
-   `created_at`;
-   `updated_at`;
-   `deactivated_at`.

### financial_contexts

-   `id`;
-   `name`;
-   `type_id`;
-   `status`;
-   `document`;
-   `created_at`;
-   `updated_at`;
-   `deactivated_at`.

## Endpoints futuros

### Tipos de contexto

-   `POST /financial-context-types`;
-   `GET /financial-context-types`;
-   `PATCH /financial-context-types/{id}/deactivation`.

### Contextos financeiros

-   `POST /financial-contexts`;
-   `GET /financial-contexts`;
-   `GET /financial-contexts/{id}`;
-   `PATCH /financial-contexts/{id}/deactivation`.

## Critérios para começar implementação

-   tipo de contexto é dinâmico;
-   status do contexto é enum;
-   contexto nasce ativo;
-   contexto pode existir sem documento;
-   nome duplicado entre ativos é proibido;
-   desativação é o comportamento inicial;
-   exclusão física fica para depois;
-   Kafka fica fora do primeiro ciclo;
-   testes começam pelo domínio e casos de uso.

