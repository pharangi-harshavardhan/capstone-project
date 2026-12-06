# JPA E-Commerce API (PostgreSQL)

Migrated Spring Boot REST API using **Spring Data JPA**, **Hibernate**, **Flyway**, **PostgreSQL**, and **Spring Cache** — preserving all original endpoints and behavior from the collections version without H2.

## PostgreSQL Setup

1. Create the database in PostgreSQL (`localhost:5432`):
   ```sql
   CREATE DATABASE ecommercedb;
   ```
   *(Or start PostgreSQL with Docker: `docker compose up -d`)*
2. Update `src/main/resources/application.properties` (or set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`) if your PostgreSQL credentials differ from `postgres` / `postgres`.

## Run & Test

```bash
mvn clean test
mvn spring-boot:run
```

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Health Check: `http://localhost:8080/actuator/health`
