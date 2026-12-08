# Comanda Digital — Dark Kitchen alinhada ao SRS

Implementação original em Angular + Spring Boot + PostgreSQL, criada em pasta separada da versão Node.js anterior.

## Execução local com Docker Compose

```bash
cp .env.example .env
# Edite senhas e JWT_SECRET no .env
docker compose up --build
```

- Frontend: http://localhost:4200
- Backend: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html
- Admin de demonstração definido pelo SRS: `admin@email.com` / `senha123`

O Flyway cria o schema e o seed na primeira inicialização.

## Execução sem Compose

Backend (Java 17+ e PostgreSQL):

```bash
cd backend
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/comanda_digital
export SPRING_DATASOURCE_USERNAME=comanda
export SPRING_DATASOURCE_PASSWORD='sua-senha-local'
export JWT_SECRET='chave-local-com-pelo-menos-32-caracteres'
mvn spring-boot:run
```

Frontend (Node 20+):

```bash
cd frontend
npm ci
npm start
```

## Deploy público (Render)

O `render.yaml` na raiz define frontend estático, backend Docker e
PostgreSQL gerenciado. Passo a passo em
[docs/DEPLOY-RENDER.md](docs/DEPLOY-RENDER.md).

URLs previstas após a publicação:

- Frontend: https://sistema-dark-kitchen-srs.onrender.com
- Backend: https://sistema-dark-kitchen-api.onrender.com
- Swagger: https://sistema-dark-kitchen-api.onrender.com/swagger-ui.html

Atualize estas URLs com os endereços reais gerados pelo Render após o
primeiro deploy.

## Documentação

- [Matriz de conformidade](docs/CONFORMIDADE-SRS.md)
- [DER](docs/DER.md)
