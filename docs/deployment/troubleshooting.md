# Troubleshooting

Common issues and solutions for AutoArchAI deployment.

---

## Table of Contents

1. [Database Connection Failures](#database-connection-failures)
2. [Flyway Migration Errors](#flyway-migration-errors)
3. [Port Conflicts](#port-conflicts)
4. [JWT Authentication Issues](#jwt-authentication-issues)
5. [File Upload Limits](#file-upload-limits)
6. [Memory Issues](#memory-issues)
7. [Container Startup Failures](#container-startup-failures)
8. [Swagger UI Not Loading](#swagger-ui-not-loading)

---

## Database Connection Failures

### Symptom

```
Failed to configure a DataSource: 'url' attribute is not specified
```

or

```
Connection to db:5432 refused. Check that the hostname and port are correct
```

### Causes and Solutions

**PostgreSQL is not running:**

```bash
# Check if the database container is running
docker compose ps db

# Start the database
docker compose up -d db

# Check database logs
docker compose logs db
```

**Wrong connection URL:**

When running in Docker Compose, the JDBC URL must use the service name `db` as the hostname:

```
jdbc:postgresql://db:5432/autoarchai
```

When running locally, use `localhost`:

```
jdbc:postgresql://localhost:5432/autoarchai
```

**Database not created yet:**

```bash
docker compose exec db psql -U autoarchai -l
```

If the `autoarchai` database does not exist, the PostgreSQL container may still be initializing. Wait for the health check to pass:

```bash
docker compose ps db
```

**Wrong credentials:**

```bash
# Verify credentials by connecting directly
docker compose exec db psql -U autoarchai autoarchai
```

**Connection pool exhausted:**

Increase `DB_POOL_SIZE` or reduce connection usage:

```bash
export DB_POOL_SIZE=20
```

---

## Flyway Migration Errors

### Symptom

```
FlywayException: Failed to execute migration
```

or

```
org.flywaydb.core.internal.command.baseline.BaselineException: Unable to baseline migration
```

### Causes and Solutions

**Dirty migration state:**

If a previous migration failed partway through, the database may be in a dirty state:

```bash
# Check Flyway schema history
docker compose exec db psql -U autoarchai autoarchai -c "SELECT * FROM flyway_schema_history ORDER BY installed_rank;"
```

Fix the failed migration manually in the database, then mark it as applied:

```bash
# Repair Flyway metadata
docker compose exec db psql -U autoarchai autoarchai -c "UPDATE flyway_schema_history SET success = true WHERE success = false;"
```

**Migration file checksum mismatch:**

If a migration file was modified after it was applied, Flyway will fail. Check which migration has a checksum error in the logs and either:

1. Revert the change to the migration file
2. Create a new migration to make the additional changes

**Baseline-on-migrate issues:**

The application has `baseline-on-migrate` enabled. If you are connecting to an existing database, Flyway will baseline it before applying new migrations. Ensure the existing schema is compatible.

---

## Port Conflicts

### Symptom

```
Error starting userland proxy: listen tcp4 0.0.0.0:5432: bind: address already in use
```

or

```
Web server failed to start. Port 8080 was already in use
```

### Solutions

**Find the process using the port:**

```bash
# Windows
netstat -ano | findstr :5432
netstat -ano | findstr :8080

# Linux/macOS
lsof -i :5432
lsof -i :8080
```

**Kill the conflicting process:**

```bash
# Windows
taskkill /PID <process_id> /F

# Linux/macOS
kill -9 <process_id>
```

**Or change the port mapping in docker-compose.yml:**

```yaml
ports:
  - "5433:5432"  # Map host port 5433 to container port 5432
```

Then update `DB_URL` to use port 5433:

```
jdbc:postgresql://localhost:5433/autoarchai
```

---

## JWT Authentication Issues

### Symptom

```
JWT signature does not match
```

or

```
The token has expired
```

### Causes and Solutions

**Default secrets in production:**

If `JWT_ACCESS_SECRET` or `JWT_REFRESH_SECRET` are not set in production, authentication will not work correctly. Set both:

```bash
export JWT_ACCESS_SECRET=$(openssl rand -base64 48)
export JWT_REFRESH_SECRET=$(openssl rand -base64 48)
```

**Secret mismatch across instances:**

If running multiple instances, all instances must share the same JWT secrets. Use the same environment variable values across all instances.

**Token expiration:**

- Access tokens expire after 15 minutes (`JWT_ACCESS_EXPIRATION=900000`)
- Refresh tokens expire after 7 days (`JWT_REFRESH_EXPIRATION=604800000`)

Use the refresh token endpoint to obtain new access tokens before expiration.

**Clock skew:**

Ensure the system clock on the application server is accurate. Significant clock skew can cause tokens to be rejected as expired or not yet valid.

---

## File Upload Limits

### Symptom

```
Maximum upload size exceeded
```

### Solution

Configure the maximum file size in application properties:

```yaml
spring:
  servlet:
    multipart:
      max-file-size: 50MB
      max-request-size: 50MB
```

Or set environment variables:

```bash
export SPRING_SERVLET_MULTIPART_MAX_FILE_SIZE=50MB
export SPRING_SERVLET_MULTIPART_MAX_REQUEST_SIZE=50MB
```

---

## Memory Issues

### Symptom

```
java.lang.OutOfMemoryError: Java heap space
```

or containers being killed by the OOM killer.

### Solutions

**Increase JVM heap size:**

```bash
java -Xms512m -Xmx2g -jar app.jar
```

**Use container-aware memory settings:**

```bash
java -XX:MaxRAMPercentage=75.0 -jar app.jar
```

**Set memory limits in docker-compose.yml:**

```yaml
app:
  deploy:
    resources:
      limits:
        memory: 2G
```

**Monitor memory usage:**

```bash
# Check container memory usage
docker stats

# Check JVM memory via Actuator
curl http://localhost:8080/actuator/metrics/jvm.memory.used
```

**Common causes:**

- Large file uploads without size limits
- Connection pool too large
- Excessive logging in DEBUG mode
- Memory leaks in long-running instances (restart periodically)

---

## Container Startup Failures

### Symptom

```
Container autoarchai-app-1 exited with code 1
```

or

```
Application failed to start
```

### Diagnose

```bash
# Check container logs
docker compose logs app

# Check if the container is running
docker compose ps

# Inspect the container
docker inspect autoarchai-app-1
```

### Common Causes

**Application JAR not found:**

Ensure the build completed successfully:

```bash
docker compose build app
```

**Database not ready:**

The `depends_on` with `condition: service_healthy` should prevent this. If the database takes too long to start, increase health check retries:

```yaml
db:
  healthcheck:
    retries: 10
```

**Environment variable issues:**

Verify all required variables are set:

```bash
docker compose exec app env | grep -E "(DB_|JWT_|SERVER_)"
```

**Profile misconfiguration:**

If `SPRING_PROFILES_ACTIVE=prod` is set, default database credentials will be rejected. Either:

1. Set proper credentials, or
2. Use `SPRING_PROFILES_ACTIVE=dev` for development

**Rebuild from scratch:**

```bash
docker compose down -v
docker compose build --no-cache app
docker compose up -d
```

---

## Swagger UI Not Loading

### Symptom

`http://localhost:8080/swagger-ui.html` returns 404 or blank page.

### Causes and Solutions

**SpringDoc not configured:**

Verify SpringDoc dependencies are in `pom.xml` and the following properties are set:

```yaml
springdoc:
  api-docs:
    enabled: true
  swagger-ui:
    enabled: true
```

**Production profile disables Swagger:**

In production, Swagger UI may be disabled. Check your profile-specific configuration:

```yaml
# application-prod.yml
springdoc:
  api-docs:
    enabled: false
  swagger-ui:
    enabled: false
```

**CORS issues:**

If accessing Swagger UI from a different origin, CORS restrictions may prevent loading. Access it from the same origin as the API.

**Alternative paths:**

Try these alternative Swagger UI paths:

```
http://localhost:8080/swagger-ui/index.html
http://localhost:8080/swagger-ui.html
http://localhost:8080/api-docs
```

**Application not fully started:**

Wait for the application to finish starting before accessing Swagger UI:

```bash
curl -s http://localhost:8080/actuator/health | grep UP
```
