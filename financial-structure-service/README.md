# financial-structure-service

Porta local: `7071`.

Gerencia contextos financeiros, contas, cartões, categorias, centros de
custo e participantes.

Estrutura interna:

```text
domain -> regras e modelo financeiro puro
application -> casos de uso e portas
adapter -> web, persistence, messaging e clients
infrastructure -> configuração Spring, segurança e observabilidade
```

