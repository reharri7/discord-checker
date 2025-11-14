# discord-checker

Discord Checker is a Spring Boot 3 / Java 21 service scaffold for verifying Discord roles and recording checks in PostgreSQL. It uses Flyway for database migrations and provides separate dev/prod Docker Compose setups.

## Features
- Spring Boot service scaffold (Java 21)
- PostgreSQL integration via Spring Data JPA
- Database migrations with Flyway
- Separate dev and prod profiles
- Multi-stage Dockerfile and Docker Compose for dev/prod
- Optional Actuator health endpoints

## Tech Stack
- Java 21, Spring Boot
- Spring Data JPA, Hibernate
- PostgreSQL 16
- Flyway
- Docker / Docker Compose
- Maven

## Prerequisites
- Java 21 (if building/running without Docker)
- Maven (if building locally)
- Docker and Docker Compose (recommended)

## Environment Variables
Create a `.env` file (or `.env.dev` / `.env.prod`) from this template and do NOT commit real values to Git.

```
# --- POSTGRES ---
DB_HOST=postgres
DB_PORT=5432
DB_NAME=discorddb
DB_USER=postgres
DB_PASSWORD=change_me
POSTGRES_DB=discorddb
POSTGRES_USER=postgres
POSTGRES_PASSWORD=change_me

# --- SPRING ---
# Set to dev for local dev compose; prod for production
SPRING_PROFILES_ACTIVE=dev

# --- DISCORD ---
DISCORD_TOKEN=your_discord_bot_token
DISCORD_GUILD_ID=your_guild_id
DISCORD_ROLE_ID=your_role_id
```

Notes:
- For prod, set `SPRING_PROFILES_ACTIVE=prod` and use strong secrets.
- Compose files also set `SPRING_PROFILES_ACTIVE`, which overrides the env file.
- This repo’s `.gitignore` ignores `.env` files by default; you can commit an `.env.example` only.

## Local Development (Docker Compose)
Prereqs: Docker and Docker Compose.

1. Copy the environment template into `.env.dev` and fill in safe dev values.
2. Start the stack:
   ```bash
   docker compose -f docker-compose.dev.yml up --build
   ```
3. The app will be available at `http://localhost:8080`. Postgres is exposed on `localhost:5432`.
4. Flyway applies database migrations automatically on startup.

To stop and remove containers/volumes (data will be removed if volumes aren’t named):
```bash
docker compose -f docker-compose.dev.yml down
```

## Production (Docker Compose)
1. Prepare `.env.prod` with strong secrets and `SPRING_PROFILES_ACTIVE=prod`.
2. Start the stack:
   ```bash
   docker compose -f docker-compose.prod.yml up -d --build
   ```
3. The app listens on port `8080`. Postgres stores data in the named volume `postgres_prod_data` (see compose file).

## Building Locally (without Docker)
1. Ensure PostgreSQL is running and accessible per your `application-*.properties`.
2. Build the jar:
   ```bash
   ./mvnw clean package -DskipTests
   ```
3. Run the application:
   ```bash
   java -jar target/*.jar
   ```
   Optionally set the active profile: `SPRING_PROFILES_ACTIVE=dev` or `prod`.

## Database & Migrations
- Flyway migrations live under `src/main/resources/db/migration`.
- Initial migration `V1__init.sql` creates the `member_role_check` table and an index for lookups by guild and discord ID.

## Configuration Notes
- Common datasource defaults are defined in `application.properties` and overridden by `application-dev.properties` or `application-prod.properties`.
- JPA is configured with `ddl-auto=validate` to ensure the schema matches migrations.

## Health Checks (optional)
If you want HTTP health endpoints, add the following to your profile properties (`application-dev.properties` and/or `application-prod.properties`):
```
management.endpoints.web.exposure.include=health,info
management.endpoint.health.probes.enabled=true
```
Then you can check:
```
GET /actuator/health
```
