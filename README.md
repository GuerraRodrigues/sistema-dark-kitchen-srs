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

## Preparação para deploy

Esta etapa não publicou o sistema. Para publicar:

1. Provisione PostgreSQL gerenciado e configure `SPRING_DATASOURCE_URL`, usuário e senha no backend.
2. Configure `JWT_SECRET` forte e `FRONTEND_URL` com o domínio público do Angular.
3. Publique o backend usando `backend/Dockerfile` e confirme `/swagger-ui.html`.
4. Gere o frontend com `API_URL` apontando para o backend público e publique `frontend/Dockerfile` ou o build estático.
5. Atualize este README com as URLs públicas reais após o deploy.

## Documentação

- [Matriz de conformidade](docs/CONFORMIDADE-SRS.md)
- [DER](docs/DER.md)
