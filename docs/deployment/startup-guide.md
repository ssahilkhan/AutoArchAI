# Startup Guide

Step-by-step instructions for starting AutoArchAI for the first time.

---

## Table of Contents

1. [Docker Startup (Recommended)](#docker-startup-recommended)
2. [Local Development Setup](#local-development-setup)
3. [First-Time Setup](#first-time-setup)
4. [Verifying the Installation](#verifying-the-installation)
5. [Creating Your First Project](#creating-your-first-project)
6. [Running the AI Pipeline](#running-the-ai-pipeline)

---

## Docker Startup (Recommended)

This is the simplest way to get AutoArchAI running. Docker Compose handles the application, database, networking, and health checks automatically.

### Step 1: Clone the Repository

```bash
git clone https://github.com/your-org/autoarchai.git
cd autoarchai
```

### Step 2: Configure Environment (Optional for Dev)

For local development, the defaults work out of the box. To customize, create a `.env` file in the project root:

```bash
# .env
SERVER_PORT=8080
SPRING_PROFILES_ACTIVE=dev
DB_URL=jdbc:postgresql://db:5432/autoarchai
DB_USERNAME=autoarchai
DB_PASSWORD=autoarchai
JWT_ACCESS_SECRET=dev-access-secret-change-in-production-1234
JWT_REFRESH_SECRET=dev-refresh-secret-change-in-production-5678
OPENAI_API_KEY=sk-your-key-here
```

### Step 3: Start the Services

```bash
docker compose up -d
```

This starts two containers:

- `app` - The AutoArchAI application (port 8080)
- `db` - PostgreSQL 16 (port 5432)

The app waits for the database to pass its health check before starting.

### Step 4: Wait for Startup

```bash
docker compose logs -f app
```

Wait until you see the Spring Boot startup banner and a message indicating the application has started. The first startup takes longer as Flyway runs migrations V1 through V10.

### Step 5: Verify

```bash
curl http://localhost:8080/actuator/health
```

Expected response:

```json
{
  "status": "UP"
}
```

### Step 6: Access the Application

- API Base URL: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- API Documentation: `http://localhost:8080/api-docs`
- Custom Health: `http://localhost:8080/health`

---

## Local Development Setup

Use this approach if you prefer to run the application directly on your machine without Docker for the app.

### Step 1: Install Java 21

```bash
# Verify Java version
java -version
```

You need Eclipse Temurin JDK 21 or equivalent.

### Step 2: Install Maven

```bash
mvn --version
```

You need Maven 3.8 or later.

### Step 3: Start PostgreSQL

Either use Docker for just the database:

```bash
docker run -d \
  --name autoarchai-db \
  -e POSTGRES_DB=autoarchai \
  -e POSTGRES_USER=autoarchai \
  -e POSTGRES_PASSWORD=autoarchai \
  -p 5432:5432 \
  postgres:16-alpine
```

Or connect to an existing PostgreSQL 16 instance and create the database:

```sql
CREATE DATABASE autoarchai;
CREATE USER autoarchai WITH PASSWORD 'autoarchai';
GRANT ALL PRIVILEGES ON DATABASE autoarchai TO autoarchai;
```

### Step 4: Set Environment Variables

```bash
# Windows PowerShell
$env:DB_URL="jdbc:postgresql://localhost:5432/autoarchai"
$env:DB_USERNAME="autoarchai"
$env:DB_PASSWORD="autoarchai"

# Linux/macOS
export DB_URL=jdbc:postgresql://localhost:5432/autoarchai
export DB_USERNAME=autoarchai
export DB_PASSWORD=autoarchai
```

### Step 5: Build and Run

```bash
mvn clean package -DskipTests
java -jar target/autoarchai-*.jar
```

Or with the Spring Boot Maven plugin:

```bash
mvn spring-boot:run
```

### Step 6: Run Tests

```bash
mvn test
```

The test suite runs 530 tests. 523 pass. There are 7 pre-existing errors in `RequirementRepositoryTest` that do not affect the application.

---

## First-Time Setup

After starting the application for the first time, Flyway automatically applies all 10 database migrations (V1 through V10) to create the schema.

### What Happens on First Start

1. PostgreSQL database is created (if using Docker)
2. Application connects to the database
3. Flyway detects the empty schema and runs all migrations
4. Schema is created with `ddl-auto=validate` (validates, does not modify)
5. Application starts and is ready to accept requests

### Verifying Migrations

Check the logs for Flyway output:

```bash
docker compose logs app | grep -i flyway
```

You should see all 10 migrations applied successfully.

---

## Verifying the Installation

### Health Checks

```bash
# Actuator health
curl http://localhost:8080/actuator/health

# Custom health (returns version)
curl http://localhost:8080/health
```

### Actuator Endpoints

```bash
# Application info
curl http://localhost:8080/actuator/info

# Metrics
curl http://localhost:8080/actuator/metrics
```

### API Documentation

Open in a browser:

```
http://localhost:8080/swagger-ui.html
```

### Database Connection

```bash
# Connect to the database via Docker
docker compose exec db psql -U autoarchai autoarchai

# List tables
\dt

# Exit
\q
```

---

## Creating Your First Project

Once the application is running and verified, you can create your first project via the API.

### Using Swagger UI

1. Open `http://localhost:8080/swagger-ui.html`
2. Find the project creation endpoint
3. Click "Try it out"
4. Fill in the request body with your project details
5. Click "Execute"

### Using cURL

```bash
curl -X POST http://localhost:8080/api/projects \
  -H "Content-Type: application/json" \
  -d '{
    "name": "My First Project",
    "description": "A sample project for testing AutoArchAI"
  }'
```

---

## Running the AI Pipeline

The AI pipeline requires the `OPENAI_API_KEY` environment variable to be set.

### Set the API Key

```bash
# Docker: add to .env file
echo "OPENAI_API_KEY=sk-your-key-here" >> .env

# Restart the application
docker compose restart app

# Local development
export OPENAI_API_KEY=sk-your-key-here
```

### Trigger the Pipeline

Once the API key is configured, you can trigger the AI pipeline for any project through the API. The pipeline analyzes requirements and generates architecture recommendations.

### Verify AI Features

Check the logs for OpenAI API activity:

```bash
docker compose logs -f app | grep -i openai
```
