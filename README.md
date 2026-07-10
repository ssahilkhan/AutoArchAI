# AutoArchAI

**Intelligent Software Architecture Recommendation System using Hybrid AI and Rule-Based Reasoning**

## Project Overview

AutoArchAI is a research-grade system that recommends software architectures by combining AI-driven analysis with rule-based reasoning. It analyzes project requirements, constraints, and patterns to suggest optimal architectural decisions.

## Technology Stack

| Category       | Technology                                  |
| -------------- | ------------------------------------------- |
| Language       | Java 21 (LTS)                               |
| Framework      | Spring Boot 3.x                             |
| Build Tool     | Maven 3.9+                                  |
| Database       | PostgreSQL 16+                              |
| Migrations     | Flyway                                      |
| API Docs       | Springdoc OpenAPI (Swagger UI)              |
| Container      | Docker & Docker Compose                     |
| Testing        | JUnit 5, Mockito, Testcontainers            |
| PDF Processing | Apache PDFBox 3.x                           |
| Office Docs    | Apache POI 5.x                              |
| Mapping        | MapStruct                                   |

## Folder Structure

```
AutoArchAI/
├── src/
│   ├── main/
│   │   ├── java/com/autoarchai/
│   │   │   ├── config/          # Spring configuration classes
│   │   │   ├── common/          # Common utilities & API response
│   │   │   ├── exception/       # Global exception handling
│   │   │   ├── controller/      # REST controllers
│   │   │   ├── service/         # Business logic layer
│   │   │   ├── repository/      # Data access layer
│   │   │   ├── entity/          # JPA entities
│   │   │   ├── dto/             # Data transfer objects
│   │   │   ├── mapper/          # MapStruct mappers
│   │   │   ├── util/            # Utility classes
│   │   │   ├── validation/      # Custom validators
│   │   │   ├── docs/            # Documentation resources
│   │   │   └── AutoArchAiApplication.java
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       ├── application-prod.yml
│   │       ├── logback-spring.xml
│   │       └── db/migration/    # Flyway migrations
│   └── test/java/com/autoarchai/
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

## Prerequisites

- Java 21 (LTS)
- Maven 3.9+
- Docker & Docker Compose
- PostgreSQL 16+ (optional, use Docker instead)

## Setup Guide

### 1. Clone the Repository

```bash
git clone <repository-url>
cd AutoArchAI
```

### 2. Build the Project

```bash
mvn clean package -DskipTests
```

### 3. Run with Docker (Recommended)

```bash
docker-compose up -d
```

The application will be available at `http://localhost:8080`.

### 4. Run Locally

Start a PostgreSQL instance (via Docker):

```bash
docker run -d \
  --name autoarchai-db \
  -e POSTGRES_DB=autoarchai \
  -e POSTGRES_USER=autoarchai \
  -e POSTGRES_PASSWORD=autoarchai \
  -p 5432:5432 \
  postgres:16-alpine
```

Run the application:

```bash
mvn spring-boot:run
```

## Health Check

```
GET /health
```

Response:
```json
{
  "status": "UP",
  "project": "AutoArchAI",
  "version": "0.0.0"
}
```

## API Documentation (Swagger)

Once the application is running, access Swagger UI at:

```
http://localhost:8080/swagger-ui.html
```

API docs available at:

```
http://localhost:8080/api-docs
```

## Docker Instructions

### Build Docker Image

```bash
docker build -t autoarchai:latest .
```

### Run with Docker Compose

```bash
docker-compose up -d
```

### Stop Services

```bash
docker-compose down
```

### Remove Volumes (Wipes Database)

```bash
docker-compose down -v
```

## Development

### Active Profile

Default profile is `dev`. Switch using:

```bash
export SPRING_PROFILES_ACTIVE=prod
```

### Environment Variables

| Variable             | Default       | Description            |
| -------------------- | ------------- | ---------------------- |
| `SERVER_PORT`        | `8080`        | Application port       |
| `DB_URL`             | `jdbc:postgresql://localhost:5432/autoarchai` | Database URL |
| `DB_USERNAME`        | `autoarchai`  | Database username      |
| `DB_PASSWORD`        | `autoarchai`  | Database password      |
| `SPRING_PROFILES_ACTIVE` | `dev`    | Active Spring profile  |
| `LOG_LEVEL_ROOT`     | `INFO`        | Root log level         |
| `LOG_LEVEL_APP`      | `DEBUG`       | Application log level  |

## License

Apache 2.0
