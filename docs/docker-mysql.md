# Docker + MySQL environment

Local MySQL 8 environment for the employee service, plus a multi-stage image for the application.

## Requirements

- Docker Engine 24+ with Compose v2 (Docker Desktop on macOS or Windows).

## Quick start: database only

```bash
cp .env.example .env
docker compose up -d mysql
docker compose ps
```

The database is exposed on `localhost:${MYSQL_PORT:-3307}`.

Run the application from the IDE or Maven against this database:

```bash
source "$HOME/.sdkman/bin/sdkman-init.sh"
sdk use java 17.0.12-tem
SPRING_PROFILES_ACTIVE=mysql \
SPRING_DATASOURCE_URL='jdbc:mysql://localhost:3307/employees?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC' \
SPRING_DATASOURCE_PASSWORD=employee \
./mvnw spring-boot:run
```

Flyway applies `src/main/resources/db/migration` at startup. The base configuration uses `ddl-auto: validate`, so add the migration before opening the application.

## Full stack: application + database

```bash
docker compose up --build -d
curl http://localhost:8080/actuator/health
curl -u employee:employee http://localhost:8080/employees
```

The application image is multi-stage and runs as a non-root user. Health checks stay public; every `/employees` endpoint uses HTTP Basic with the credentials from `APP_SECURITY_USERNAME` and `APP_SECURITY_PASSWORD`.

## Optional database UI

```bash
docker compose --profile tools up -d adminer
```

Open http://localhost:8081 and use:

- System: MySQL
- Server: `mysql`
- Username: `employee`
- Password: `employee`
- Database: `employees`

## Connection details

| Setting | Value |
| --- | --- |
| Host from the host machine | `localhost` |
| Port | `3307` (`MYSQL_PORT`) |
| Database | `employees` |
| User | `employee` |
| Password | `employee` |
| Root password | `root` |
| API basic-auth user | `employee` (`APP_SECURITY_USERNAME`) |
| API basic-auth password | `employee` (`APP_SECURITY_PASSWORD`) |

Inside Compose, the application connects to `mysql:3306`.

## Reset

```bash
docker compose down -v
```

This removes the MySQL volume and its data.

## Troubleshooting

- Port in use: change `MYSQL_PORT` in `.env` and export `SPRING_DATASOURCE_URL` when running the application locally.
- Schema validation: the schema is created only by Flyway. Add `V1__...sql` before starting the application with the `mysql` profile.
- `Instant` columns on MySQL: use `DATETIME(6)` if Hibernate validation rejects `TIMESTAMP` for `hire_date`.
- `401` on `/employees`: send the Basic credentials with `curl -u`, or check `APP_SECURITY_USERNAME` and `APP_SECURITY_PASSWORD` in `.env`.
- The credentials in this setup are for local development only.
