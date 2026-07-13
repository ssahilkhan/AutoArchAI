# Docker Guide

Detailed guide for building, running, and managing AutoArchAI with Docker.

---

## Table of Contents

1. [Dockerfile Walkthrough](#dockerfile-walkthrough)
2. [docker-compose.yml Walkthrough](#docker-composeyml-walkthrough)
3. [Building Images](#building-images)
4. [Managing Containers](#managing-containers)
5. [Volumes](#volumes)
6. [Networks](#networks)
7. [Customizing the Build](#customizing-the-build)
8. [Health Checks](#health-checks)

---

## Dockerfile Walkthrough

AutoArchAI uses a multi-stage Dockerfile to produce a minimal production image.

### Stage 1: Build

```dockerfile
FROM eclipse-temurin:21-jdk-alpine AS build
```

- Base image: Eclipse Temurin JDK 21 on Alpine Linux
- Installs Maven dependencies and compiles the application
- Runs `mvn clean package -DskipTests` to produce the JAR
- Skips tests during image build for faster builds; run tests separately

### Stage 2: Runtime

```dockerfile
FROM eclipse-temurin:21-jre-alpine AS runtime
```

- Base image: Eclipse Temurin JRE 21 on Alpine Linux (significantly smaller than JDK)
- Copies the built JAR from the build stage
- Entrypoint: `java -jar app.jar`
- Exposes port 8080

### Why Multi-Stage?

| Aspect | Single Stage | Multi-Stage |
|---|---|---|
| Final image size | ~500 MB+ | ~200 MB |
| Contains build tools | Yes | No |
| Attack surface | Larger | Smaller |
| Build time | Same | Same |

The build stage is discarded after compilation. Only the JRE and the JAR are kept in the final image.

### Build the Image

```bash
docker build -t autoarchai:latest .
```

To specify a custom tag:

```bash
docker build -t autoarchai:10.10.0 .
```

To build without cache:

```bash
docker build --no-cache -t autoarchai:latest .
```

---

## docker-compose.yml Walkthrough

### Services

#### `app` (AutoArchAI Application)

```yaml
app:
  build: .
  ports:
    - "8080:8080"
  environment:
    - SERVER_PORT=8080
    - SPRING_PROFILES_ACTIVE=dev
    - DB_URL=jdbc:postgresql://db:5432/autoarchai
    - DB_USERNAME=autoarchai
    - DB_PASSWORD=autoarchai
  volumes:
    - ./logs:/app/logs
  depends_on:
    db:
      condition: service_healthy
  restart: unless-stopped
```

- Builds from the local Dockerfile
- Maps port 8080
- Mounts local `./logs` directory into the container for persistent log access
- Waits for the database to be healthy before starting

#### `db` (PostgreSQL)

```yaml
db:
  image: postgres:16-alpine
  environment:
    - POSTGRES_DB=autoarchai
    - POSTGRES_USER=autoarchai
    - POSTGRES_PASSWORD=autoarchai
  ports:
    - "5432:5432"
  volumes:
    - postgres-data:/var/lib/postgresql/data
  healthcheck:
    test: ["CMD-SHELL", "pg_isready -U autoarchai"]
    interval: 10s
    timeout: 5s
    retries: 5
  restart: unless-stopped
```

- Uses PostgreSQL 16 Alpine image
- Stores data in the `postgres-data` named volume
- Health check verifies the database is accepting connections

---

## Building Images

### Standard Build

```bash
docker build -t autoarchai:latest .
```

### Build with Build Arguments

```bash
docker build \
  --build-arg SPRING_PROFILES_ACTIVE=prod \
  -t autoarchai:latest .
```

### Verify the Image

```bash
docker images autoarchai
docker run --rm autoarchai:latest java -version
```

---

## Managing Containers

### Start

```bash
docker compose up -d
```

### Stop

```bash
docker compose stop
```

### Restart

```bash
docker compose restart app
```

### View Logs

```bash
# All services
docker compose logs -f

# App only
docker compose logs -f app

# Database only
docker compose logs -f db

# Last 100 lines
docker compose logs --tail=100 app
```

### Execute Commands in Running Containers

```bash
# Open a shell in the app container
docker compose exec app sh

# Check the JAR
docker compose exec app ls /app/app.jar

# Database shell
docker compose exec db psql -U autoarchai autoarchai
```

### Remove Containers

```bash
# Stop and remove containers
docker compose down

# Stop and remove containers and volumes
docker compose down -v

# Stop and remove everything including images
docker compose down -v --rmi all
```

---

## Volumes

### Named Volumes

The `postgres-data` volume persists PostgreSQL data across container restarts.

```bash
# List all volumes
docker volume ls

# Inspect the volume
docker volume inspect autoarchai_postgres-data

# Check volume size
docker system df -v
```

### Bind Mounts

The `./logs` directory is bind-mounted into the app container at `/app/logs`. This allows you to access application logs directly from the host filesystem.

```bash
# View logs from the host
ls ./logs/
tail -f ./logs/autoarchai.log
```

### Backup and Restore

```bash
# Backup database
docker exec $(docker compose ps -q db) pg_dump -U autoarchai autoarchai > backup_$(date +%Y%m%d).sql

# Restore database
docker exec -i $(docker compose ps -q db) psql -U autoarchai autoarchai < backup_20260712.sql
```

---

## Networks

All services communicate over the `autoarchai-network` bridge network.

```bash
# List networks
docker network ls

# Inspect the network
docker network inspect autoarchai_autoarchai-network

# Check which containers are connected
docker network inspect autoarchai_autoarchai-network | grep -A 5 "Containers"
```

The app connects to PostgreSQL using the hostname `db` (the Compose service name) within this network. The JDBC URL inside the container is:

```
jdbc:postgresql://db:5432/autoarchai
```

---

## Customizing the Build

### Change the Base Image

Edit the Dockerfile to use a different JDK version:

```dockerfile
# Use a specific version
FROM eclipse-temurin:21-jdk-alpine AS build
```

### Add System Dependencies

If the build requires additional tools, add them in the build stage:

```dockerfile
FROM eclipse-temurin:21-jdk-alpine AS build
RUN apk add --no-cache <package>
```

### Modify Maven Settings

To use a custom Maven settings file for private repositories:

```dockerfile
COPY settings.xml /root/.m2/settings.xml
```

### Change the Exposed Port

If you need to run on a different port, update both the Dockerfile and docker-compose.yml:

```dockerfile
EXPOSE 9090
```

And update the environment variable:

```yaml
environment:
  - SERVER_PORT=9090
```

---

## Health Checks

### Built-in Health Checks

The Docker Compose configuration includes a health check for the PostgreSQL service:

```yaml
healthcheck:
  test: ["CMD-SHELL", "pg_isready -U autoarchai"]
  interval: 10s
  timeout: 5s
  retries: 5
```

- **Interval**: Check every 10 seconds
- **Timeout**: Fail if no response within 5 seconds
- **Retries**: Mark unhealthy after 5 consecutive failures

### Application Health Check

The `app` service uses `depends_on` with `condition: service_healthy` to wait for the database:

```yaml
depends_on:
  db:
    condition: service_healthy
```

### Custom Health Endpoint

The application exposes a custom health endpoint at `/health` that returns:

```json
{
  "status": "UP",
  "version": "10.10.0"
}
```

### Actuator Health Endpoint

Spring Actuator provides detailed health information at `/actuator/health`:

```bash
curl http://localhost:8080/actuator/health
```

### Add a Health Check for the App Container

To add a health check for the application container itself in docker-compose.yml:

```yaml
app:
  healthcheck:
    test: ["CMD", "wget", "--spider", "-q", "http://localhost:8080/actuator/health"]
    interval: 30s
    timeout: 10s
    retries: 3
    start_period: 60s
```

The `start_period` gives the application time to start before health checks begin failing.
