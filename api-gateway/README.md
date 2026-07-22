# api-gateway

Entrada HTTP da plataforma Lúmina Finance.

Porta local: `7070`.

Responsabilidades:

- rotear chamadas para os microserviços;
- validar tokens JWT emitidos pelo Keycloak;
- centralizar políticas de entrada;
- expor health checks.

