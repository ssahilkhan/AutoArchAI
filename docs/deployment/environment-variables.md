# Environment Variables Reference

Complete reference for all environment variables used by AutoArchAI.

---

## Table of Contents

1. [Overview](#overview)
2. [Server Configuration](#server-configuration)
3. [Database Configuration](#database-configuration)
4. [JWT Security](#jwt-security)
5. [AI Configuration](#ai-configuration)
6. [Logging](#logging)
7. [Spring Profile Behavior](#spring-profile-behavior)

---

## Overview

Environment variables can be set via:

- Shell exports: `export VAR_NAME=value`
- `.env` file (Docker Compose reads this automatically)
- Docker Compose `environment` section
- Kubernetes ConfigMaps or Secrets

Variables marked as **Required in Production** must be set before deploying to production. The application will start with defaults in `dev` profile but will fail or be insecure without proper values in `prod`.

---

## Server Configuration

| Variable | Default | Required | Description | Profile |
|---|---|---|---|---|
| `SERVER_PORT` | `8080` | No | HTTP port the application listens on | dev, prod |

---

## Database Configuration

| Variable | Default | Required | Description | Profile |
|---|---|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/autoarchai` | No | PostgreSQL JDBC connection URL | dev, prod |
| `DB_USERNAME` | `autoarchai` | Yes (prod) | Database username | dev, prod |
| `DB_PASSWORD` | `autoarchai` | Yes (prod) | Database password | dev, prod |
| `DB_POOL_SIZE` | `10` | No | Maximum number of connections in the HikariCP pool | dev, prod |
| `DB_MIN_IDLE` | `5` | No | Minimum number of idle connections maintained in the pool | dev, prod |

### Notes

- In `dev` profile, the default credentials (`autoarchai`/`autoarchai`) are used for convenience
- In `prod` profile, you **must** provide your own database credentials. The application will not start with default credentials when `SPRING_PROFILES_ACTIVE=prod`
- The `DB_URL` uses the hostname `db` when running inside Docker Compose (the service name resolves via the Docker network). Use `localhost` for local development
- Flyway runs 10 migrations (V1 through V10) on startup with `baseline-on-migrate` enabled. The schema is managed via `ddl-auto=validate` in both profiles

---

## JWT Security

| Variable | Default | Required | Description | Profile |
|---|---|---|---|---|
| `JWT_ACCESS_SECRET` | _(none)_ | Yes (prod) | Secret key for signing access tokens | dev, prod |
| `JWT_REFRESH_SECRET` | _(none)_ | Yes (prod) | Secret key for signing refresh tokens | dev, prod |
| `JWT_ACCESS_EXPIRATION` | `900000` | No | Access token expiration in milliseconds (15 minutes) | dev, prod |
| `JWT_REFRESH_EXPIRATION` | `604800000` | No | Refresh token expiration in milliseconds (7 days) | dev, prod |

### Notes

- Both secrets **must** be set for production deployments. Using default or missing secrets is a critical security vulnerability
- Secrets should be at least 32 characters of random data
- Access tokens expire after 15 minutes by default. Refresh tokens expire after 7 days
- Generate secure secrets with: `openssl rand -base64 48`

---

## AI Configuration

| Variable | Default | Required | Description | Profile |
|---|---|---|---|---|
| `OPENAI_API_KEY` | _(none)_ | No | API key for OpenAI services | dev, prod |

### Notes

- This variable is optional. Without it, the AI pipeline features will not function
- The key is used for architecture generation and analysis features
- Never commit API keys to version control

---

## Logging

| Variable | Default | Required | Description | Profile |
|---|---|---|---|---|
| `LOG_LEVEL_ROOT` | `INFO` | No | Root logging level for all frameworks | dev, prod |
| `LOG_LEVEL_APP` | `DEBUG` | No | Logging level for application packages | dev, prod |
| `LOG_DIR` | `logs` | No | Directory for log file output | dev, prod |

### Notes

- In `dev` profile, `LOG_LEVEL_APP` defaults to `DEBUG` for verbose output during development
- In `prod` profile, application logging is `WARN`/`INFO` level for reduced noise
- Log files are written to the `LOG_DIR` directory. When running in Docker, this directory is bind-mounted to `./logs` on the host

---

## Spring Profile Behavior

The `SPRING_PROFILES_ACTIVE` variable controls which profile is active. The `dev` profile is used by default.

| Variable | Default | Description |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | `dev` | Active Spring profile (`dev` or `prod`) |

### Dev Profile

| Setting | Value |
|---|---|
| SQL logging | `show-sql=true` |
| Schema management | `ddl-auto=validate` |
| Application logging | `DEBUG` |
| Database credentials | Default values accepted |

### Prod Profile

| Setting | Value |
|---|---|
| SQL logging | `show-sql=false` |
| Schema management | `ddl-auto=validate` |
| Application logging | `WARN`/`INFO` |
| Database credentials | Defaults rejected. You must provide your own |

---

## Complete Variable Summary

```
SERVER_PORT=8080
SPRING_PROFILES_ACTIVE=dev
DB_URL=jdbc:postgresql://localhost:5432/autoarchai
DB_USERNAME=autoarchai
DB_PASSWORD=autoarchai
DB_POOL_SIZE=10
DB_MIN_IDLE=5
JWT_ACCESS_SECRET=<set-in-production>
JWT_REFRESH_SECRET=<set-in-production>
JWT_ACCESS_EXPIRATION=900000
JWT_REFRESH_EXPIRATION=604800000
LOG_LEVEL_ROOT=INFO
LOG_LEVEL_APP=DEBUG
LOG_DIR=logs
OPENAI_API_KEY=<optional>
```
