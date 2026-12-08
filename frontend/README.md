# Frontend — Dark Kitchen (SRS)

Angular 17 + TypeScript, Bootstrap 5 (CSS), Reactive Forms, Router com
guards de autenticacao/perfil, HttpClient com interceptor Bearer e
redirecionamento em 401, Chart.js via ng2-charts. Layout responsivo
(desktop/tablet/mobile), loading global e toasts.

## Rodar localmente

Requer Node 20+.

```bash
npm install
npm start          # http://localhost:4200
npm run build      # producao em dist/dark-kitchen-frontend/browser
npm test           # Jest + jsdom (sem Chrome)
```

O backend esperado e `http://localhost:8080` (ver
`src/environments/environment.ts`). Os servicos chamam
`${environment.apiUrl}/api/...`.

## Docker

```bash
docker build -t dark-kitchen-frontend .
docker run --rm -p 8081:80 dark-kitchen-frontend
```

A URL da API e configuravel **em build** (fica embutida no bundle):

```bash
# navegador chama a API direto
docker build --build-arg API_URL=https://api.exemplo.com .

# vazio: chamadas relativas /api/... via proxy do nginx para backend:8080
# (util no docker compose, sem expor a porta do backend)
docker build --build-arg API_URL= .
```

O nginx serve o build com fallback de SPA (`try_files ... /index.html`)
e proxy opcional de `/api/` (ver `nginx.conf`).

## Estrutura

- `src/app/core/` — modelos/helpers defensivos de DTO, auth, carrinho
  (localStorage), API, interceptor, guards, toasts/loading, componentes
  compartilhados (paginacao, badge de status, timeline do pedido).
- `src/app/pages/` — cardapio, detalhe do prato, carrinho, login/cadastro,
  checkout (pagamento simulado), meus pedidos e acompanhamento.
- `src/app/admin/` — layout com RBAC e badge de alertas de estoque,
  dashboard (KPIs/graficos), pedidos, CRUD generico (categorias, pratos,
  ingredientes, fornecedores, usuarios), ficha tecnica com food cost,
  estoque, fornecedor (catalogo/cotacao/historico) e compras.

Perfis na UI: `ADMIN` tudo; `GERENTE` sem usuarios; `COZINHEIRO` somente
pedidos; `CLIENTE` sem painel. O backend continua sendo a autoridade.
