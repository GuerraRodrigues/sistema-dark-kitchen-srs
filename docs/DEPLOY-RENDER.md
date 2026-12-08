# Deploy público no Render

O arquivo `render.yaml` na raiz define os três recursos:

- `sistema-dark-kitchen-srs`: frontend Angular como site estático.
- `sistema-dark-kitchen-api`: backend Spring Boot via `backend/Dockerfile`.
- `sistema-dark-kitchen-db`: PostgreSQL gerenciado.

## Como publicar

1. Crie uma conta no Render e conecte o GitHub.
2. No painel, escolha **New → Blueprint**.
3. Selecione o repositório `GuerraRodrigues/sistema-dark-kitchen-srs` e a branch `main`.
4. Confira os três recursos do Blueprint e confirme a criação.
5. Aguarde o banco, o backend e o frontend ficarem com status **Live**.
6. Abra o frontend e confira o cardápio. A primeira chamada pode demorar
   porque o backend free dorme após inatividade.
7. Confira o Swagger em
   `https://sistema-dark-kitchen-api.onrender.com/swagger-ui.html`.
8. Atualize o README com as URLs reais geradas, caso o Render acrescente
   sufixo aos nomes por já existirem serviços com o mesmo nome. Se isso
   acontecer, ajuste também `FRONTEND_URL` no backend e a `apiUrl` no
   `buildCommand` do frontend no `render.yaml`.

## Segredos

- `JWT_SECRET` é gerado pelo Render (`generateValue: true`).
- Usuário e senha do banco vêm do PostgreSQL gerenciado via `fromDatabase`.
- Nenhum segredo real fica versionado no repositório.

## Limites do plano free

Os planos `free` servem para demonstração: o backend dorme após
inatividade (a primeira requisição demora) e o PostgreSQL free expira
após o período do plano. Para uso contínuo, troque `plan: free` do
backend e do banco por planos pagos no `render.yaml` ou no painel.
