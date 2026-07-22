# identity-service e Keycloak

## Objetivo

Centralizar autenticação, autorização e identidade técnica dos usuários.

Para os primeiros incrementos, a recomendação é usar Keycloak como provedor principal de
identidade e evitar criar um `identity-service` completo antes de haver
necessidade real.

## Responsabilidades do Keycloak

-   autenticação;
-   emissão de JWT;
-   usuários;
-   grupos;
-   roles;
-   clients;
-   login;
-   refresh token.

## Possível responsabilidade futura do identity-service

-   perfil complementar do usuário;
-   preferências da aplicação;
-   vínculo entre usuário autenticado e participante financeiro;
-   auditoria de acesso;
-   convites;
-   gestão de relacionamento entre usuários e contextos.

## Fora do escopo inicial

-   implementar login próprio;
-   armazenar senha na aplicação;
-   emitir JWT manualmente;
-   duplicar cadastro completo do usuário do Keycloak.

## Modelo de domínio inicial

Conceitos:

-   `AuthenticatedUser`
    -   usuário vindo do token JWT.
-   `ApplicationRole`
    -   papel dentro do sistema financeiro.
-   `ParticipantLink`
    -   vínculo entre usuário autenticado e participante financeiro.

## Regras de domínio

-   serviços devem validar JWT emitido pelo Keycloak;
-   serviços não devem armazenar senha de usuário;
-   autorização deve considerar roles e vínculo com contexto financeiro;
-   participante financeiro não é necessariamente igual a usuário
    autenticado.

## BDD

### Funcionalidade: Acesso autenticado

Cenário: Acessar API com token válido

-   Dado que Jean está autenticado no Keycloak
-   Quando ele chama uma API protegida com token válido
-   Então o serviço deve aceitar a requisição
-   E deve identificar o usuário autenticado

Cenário: Bloquear API sem token

-   Dado que uma API exige autenticação
-   Quando uma requisição é feita sem token
-   Então o serviço deve retornar acesso não autorizado

### Funcionalidade: Vínculo com participante financeiro

Cenário: Usuário autenticado vinculado a participante

-   Dado que Jean possui usuário no Keycloak
-   E existe o participante Jean no contexto Casa
-   Quando o vínculo é criado
-   Então as ações financeiras podem ser associadas ao participante Jean

## Questões em aberto

-   o vínculo usuário-participante fica no `financial-structure-service`
    ou em um `identity-service` futuro?
-   quais roles existem nos primeiros incrementos?
-   haverá múltiplas famílias/organizações no mesmo ambiente?

