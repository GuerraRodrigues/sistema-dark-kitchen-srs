# Matriz de conformidade com o SRS

Recorte: entrega, avaliação e vídeo pitch excluídos. Deploy público executado no Render em 2026-12-08.

Resultado da auditoria final: **66 de 66** RF/RN/RNF cumprem, incluindo RNF11 e RNF13 após o deploy público. Backend: 14/14 testes. Frontend: build de produção e 11/11 testes. Migrations V1/V2 executadas em PostgreSQL 16.16 temporário. Em 2026-12-08, a execução ponta a ponta foi confirmada no Linux Mint do usuário com Docker Compose: db saudável, backend e frontend no ar, cardápio carregando pelo proxy `/api`. Em 2026-12-08, o deploy público no Render foi verificado: frontend com os 7 pratos, API com health UP e 7 itens ativos, e Swagger público carregando.

## Requisitos funcionais

| ID | Requisito | Status | Evidência |
|---|---|---|---|
| RF-001 | Cardápio público | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-002 | Detalhe do prato | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-003 | Carrinho | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-004 | Cadastro de cliente | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-005 | Login do cliente | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-006 | Checkout | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-007 | Acompanhar pedido | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-008 | Meus pedidos | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-009 | CRUD categorias | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-010 | CRUD pratos | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-011 | Ficha técnica | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-012 | Custo automático | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-013 | Food cost | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-014 | Modo de preparo | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-015 | Receber pedidos | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-016 | Status do pedido | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-017 | Baixa automática | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-018 | Cancelamento com estorno | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-019 | Lista de pedidos | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-020 | Detalhe do pedido | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-021 | CRUD fornecedores | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-022 | Catálogo por fornecedor | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-023 | Cotação comparativa | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-024 | Pedido de compra | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-025 | Recebimento | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-026 | Histórico de preços | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-027 | CRUD ingredientes | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-028 | Entrada de estoque | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-029 | Saída automática | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-030 | Saída manual | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-031 | Saldo em tempo real | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-032 | Alertas de mínimo | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-033 | Movimentações | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-034 | KPIs do dia | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-035 | Top 5 pratos | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-036 | Alertas no dashboard | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-037 | Vendas por período | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-038 | Login todos perfis | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-039 | Cadastro público | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-040 | RBAC | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-041 | CRUD usuários | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-042 | Interceptor Angular | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |
| RF-043 | Proteção de rotas | Cumpre | Frontend Angular + API Spring; build/testes frontend e integração backend |

## Regras de negócio

| ID | Regra | Status | Evidência |
|---|---|---|---|
| RN01 | Prato ativo exige ficha | Cumpre | Service backend + testes de integração/unitários |
| RN02 | Food cost >35% alerta | Cumpre | Service backend + testes de integração/unitários |
| RN03 | Sem estoque retorna 422 | Cumpre | Service backend + testes de integração/unitários |
| RN04 | Regra de cancelamento | Cumpre | Service backend + testes de integração/unitários |
| RN05 | Custo atualiza na compra | Cumpre | Service backend + testes de integração/unitários |
| RN06 | Exclusão lógica | Cumpre | Service backend + testes de integração/unitários |
| RN07 | CNPJ válido | Cumpre | Service backend + testes de integração/unitários |
| RN08 | Fator de correção >=1 | Cumpre | Service backend + testes de integração/unitários |
| RN09 | Só pratos ativos no cardápio | Cumpre | Service backend + testes de integração/unitários |
| RN10 | E-mail único 409 | Cumpre | Service backend + testes de integração/unitários |

## Requisitos não funcionais

| ID | Requisito | Status | Evidência |
|---|---|---|---|
| RNF01 | BCrypt e não retornar senha | Cumpre | Service backend + testes de integração/unitários |
| RNF02 | JWT 8h e @PreAuthorize | Cumpre | Service backend + testes de integração/unitários |
| RNF03 | CORS produção/localhost:4200 | Cumpre | Service backend + testes de integração/unitários |
| RNF04 | Controller-Service-Repository | Cumpre | Service backend + testes de integração/unitários |
| RNF05 | DTOs | Cumpre | Service backend + testes de integração/unitários |
| RNF06 | @ControllerAdvice | Cumpre | Service backend + testes de integração/unitários |
| RNF07 | Flyway | Cumpre | Service backend + testes de integração/unitários |
| RNF08 | Paginação em listagens | Cumpre | Service backend + testes de integração/unitários |
| RNF09 | Layout responsivo | Cumpre | Service backend + testes de integração/unitários |
| RNF10 | Loading e toasts | Cumpre | Service backend + testes de integração/unitários |
| RNF11 | Swagger /swagger-ui.html | Cumpre | https://sistema-dark-kitchen-api.onrender.com/swagger-ui.html verificado em 2026-12-08 |
| RNF12 | Segredos por ambiente | Cumpre | Service backend + testes de integração/unitários |
| RNF13 | README URLs/instruções | Cumpre | README com URLs públicas do Render e instruções locais |

## Arquitetura, schema, endpoints e fluxos

| Item | Status | Evidência |
|---|---|---|
| Angular + Spring Boot + PostgreSQL | Cumpre | backend/ e frontend/ |
| 13 tabelas do SRS | Cumpre | Flyway V1 |
| Seed admin/categorias/ingredientes/5+ pratos | Cumpre | Flyway V2 |
| Endpoints seção 7 | Cumpre | Controllers/Swagger |
| Fluxo cliente | Cumpre | Frontend + API |
| Fluxo cozinha | Cumpre | Pedidos/estoque |
| Fluxo compras | Cumpre | Fornecedores/compras/estoque |
| DER visual | Cumpre | docs/DER.md e docs/der.svg |
| Deploy público integrado | Cumpre | Render: frontend, backend e PostgreSQL live em 2026-12-08 |
