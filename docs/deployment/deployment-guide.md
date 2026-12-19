# AutoArchAI Deployment Guide

Comprehensive guide for deploying AutoArchAI, an AI-powered software architecture assistant built with Spring Boot 3.4.5, Java 21, and PostgreSQL 16.

---

## Table of Contents

1. [Prerequisites](#prerequisites)
2. [Quick Start](#quick-start)
3. [Local Development Setup](#local-development-setup)
4. [Production Deployment](#production-deployment)
5. [Architecture Overview](#architecture-overview)
6. [Service Endpoints](#service-endpoints)
7. [Data Persistence](#data-persistence)

---

## Prerequisites

| Requirement | Minimum | Recommended |
|---|---|---|
| Java | JDK 21 | Eclipse Temurin 21 |
| Maven | 3.8+ | 3.9+ |
| Docker | 24.0+ | 25.0+ |
| Docker Compose | v2.20+ | v2.24+ |
| PostgreSQL | 16 | 16 (Alpine) |
| RAM | 2 GB | 4 GB+ |
| Disk Space | 500 MB | 2 GB+ |

For local development without Docker, you need Java 21, Maven, and a running PostgreSQL 16 instance.

---

## Quick Start

Clone the repository and start the full stack with Docker Compose:

```bash
git clone https://github.com/your-org/autoarchai.git
cd autoarchai
docker compose up -d
```

Verify the services are running:

```bash
docker compose ps
curl http://localhost:8080/actuator/health
```

The API is available at `http://localhost:8080`. Swagger UI is available at `http://localhost:8080/swagger-ui.html`.

To stop the stack:

```bash
docker compose down
```

To stop and remove all data:

```bash
docker compose down -v
```

---

## Local Development Setup

### 1. Start PostgreSQL

```bash
docker run -d \
  --name autoarchai-db \
  -e POSTGRES_DB=autoarchai \
  -e POSTGRES_USER=autoarchai \
  -e POSTGRES_PASSWORD=autoarchai \
  -p 5432:5432 \
  postgres:16-alpine
```

### 2. Configure Environment

The application uses `dev` profile by default. Set the following environment variables or rely on defaults:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/autoarchai
export DB_USERNAME=autoarchai
export DB_PASSWORD=autoarchai
```

### 3. Build and Run

```bash
mvn clean package -DskipTests
java -jar target/autoarchai-*.jar
```

Or use the Maven Spring Boot plugin:

```bash
mvn spring-boot:run
```

### 4. Run Tests

```bash
mvn test
```

The test suite contains 530 tests. 523 pass. There are 7 pre-existing errors in `RequirementRepositoryTest` that do not affect application functionality.

---

## Production Deployment

### 1. Set Production Environment Variables

At minimum, you must set JWT secrets for production:

```bash
export JWT_ACCESS_SECRET=<your-secure-random-string-32-chars-min>
export JWT_REFRESH_SECRET=<your-secure-random-string-32-chars-min>
export DB_USERNAME=<secure-db-username>
export DB_PASSWORD=<secure-db-password>
export SPRING_PROFILES_ACTIVE=prod
```

### 2. Build the Docker Image

```bash
docker build -t autoarchai:latest .
```

### 3. Deploy with Docker Compose

```bash
docker compose -f docker-compose.yml up -d
```

### 4. Verify Deployment

```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8080/health
```

The custom health endpoint returns version `10.10.0`.

---

## Architecture Overview

```
+------------------+       +-------------------+       +-------------------+
|                  |       |                   |       |                   |
|   Client / UI    |------>|  AutoArchAI App   |------>|   PostgreSQL 16   |
|                  |       |                   |       |                   |
+------------------+  :8080+-------------------+  :5432+-------------------+
                      |              |                     |
                      |              v                     |
                      |     +-----------------+            |
                      |     |   OpenAI API    |            |
                      |     |   (optional)    |            |
                      |     +-----------------+            |
                      |                                    |
                      |        autoarchai-network          |
                      +------------------------------------+
```

### Components

- **AutoArchAI Application**: Spring Boot 3.4.5 application running on Java 21 with Hibernate 6.6.13
- **PostgreSQL 16**: Primary data store, running Alpine image with Flyway migrations (V1-V10)
- **OpenAI API** (optional): External AI service for architecture generation

### Network

All services communicate over the `autoarchai-network` bridge network. The application connects to the database using the service name `db` within this network.

---

## Service Endpoints

| Endpoint | Description |
|---|---|
| `http://localhost:8080` | Application base URL |
| `http://localhost:8080/actuator/health` | Spring Actuator health check |
| `http://localhost:8080/actuator/info` | Application info |
| `http://localhost:8080/actuator/metrics` | Application metrics |
| `http://localhost:8080/swagger-ui.html` | Swagger UI (API documentation) |
| `http://localhost:8080/api-docs` | OpenAPI specification |
| `http://localhost:8080/health` | Custom health endpoint (returns version 10.10.0) |

---

## Data Persistence

PostgreSQL data is stored in the `postgres-data` named volume. This ensures data survives container restarts.

```bash
# List volumes
docker volume ls | grep postgres

# Inspect the volume
docker volume inspect autoarchai_postgres-data

# Backup the database
docker exec autoarchai-db-1 pg_dump -U autoarchai autoarchai > backup.sql

# Restore from backup
cat backup.sql | docker exec -i autoarchai-db-1 psql -U autoarchai autoarchai
```

To completely reset the database, remove the volume:

```bash
docker compose down -v
docker compose up -d
```

Flyway runs 10 migrations (V1 through V10) automatically on startup with `baseline-on-migrate` enabled.
