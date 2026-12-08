# Comanda Digital — Backend (Dark Kitchen / SRS v3.2)

Java 17+ · Spring Boot 3 · Maven · Spring Data JPA/Hibernate · Spring Security + JWT (8h) ·
Bean Validation · SpringDoc Swagger (`/swagger-ui.html`) · Flyway + PostgreSQL.

## Rodar localmente
1. Suba um PostgreSQL e crie o banco `comanda_digital`.
2. Defina as variáveis de ambiente (ver `.env.example`): `SPRING_DATASOURCE_URL`,
   `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `JWT_SECRET` (mín. 32 caracteres)
   e, opcionalmente, `FRONTEND_URL` (CORS; `http://localhost:4200` já é liberado) e `PORT`.
3. `mvn spring-boot:run`. As migrations Flyway (schema + seed) rodam na subida.

Seed: `admin@email.com` / `senha123` (ADMIN), além de gerente/cozinheiro/cliente de exemplo com a mesma senha.

## Testes
`mvn test` — testes unitários e de integração (H2, profile `test`, Flyway desligado).

## Docker
`docker build -t comanda-digital-backend .` e rode passando as variáveis de ambiente acima.
