# Production Checklist

Pre-deployment checklist for running AutoArchAI in production.

---

## Table of Contents

1. [Security](#security)
2. [Database](#database)
3. [Monitoring](#monitoring)
4. [Performance](#performance)
5. [Reliability](#reliability)
6. [Observability](#observability)

---

## Security

### JWT Secrets

- [ ] Set a unique `JWT_ACCESS_SECRET` (minimum 32 characters of random data)
- [ ] Set a unique `JWT_REFRESH_SECRET` (minimum 32 characters of random data)
- [ ] Verify secrets are not the same value
- [ ] Verify secrets are not committed to version control
- [ ] Generate secure secrets: `openssl rand -base64 48`

### HTTPS

- [ ] Deploy behind a reverse proxy (Nginx, Traefik, AWS ALB) with TLS termination
- [ ] Obtain and configure a valid TLS certificate (Let's Encrypt, ACM, etc.)
- [ ] Redirect all HTTP traffic to HTTPS
- [ ] Set `Strict-Transport-Security` headers

### CORS

- [ ] Configure allowed origins for your production domain only
- [ ] Do not use wildcard (`*`) origins in production
- [ ] Verify CORS configuration in application properties

### Database Credentials

- [ ] Set production `DB_USERNAME` (not `autoarchai`)
- [ ] Set production `DB_PASSWORD` (strong, unique password)
- [ ] Verify `SPRING_PROFILES_ACTIVE=prod` is set (rejects default credentials)
- [ ] Restrict database network access to the application only

### API Keys

- [ ] Store `OPENAI_API_KEY` securely (environment variable or secret manager)
- [ ] Do not log API keys
- [ ] Rotate keys periodically

### General

- [ ] Review and restrict actuator endpoints (`/actuator/*`)
- [ ] Disable Swagger UI in production (`springdoc.api-docs.enabled=false`)
- [ ] Set secure CORS headers
- [ ] Review file upload size limits
- [ ] Enable rate limiting at the reverse proxy level

---

## Database

### Connection Pooling (HikariCP)

- [ ] Set `DB_POOL_SIZE` appropriately for your workload (default: 10)
- [ ] Set `DB_MIN_IDLE` to maintain warm connections (default: 5)
- [ ] Monitor connection pool usage via Actuator metrics
- [ ] Set connection timeout and max lifetime in application properties

### Backups

- [ ] Configure automated daily backups of the PostgreSQL database
- [ ] Verify backup restoration procedure
- [ ] Test point-in-time recovery if using managed PostgreSQL
- [ ] Store backups in a separate location from the database
- [ ] Set up backup retention policy

### Flyway Migrations

- [ ] All 10 migrations (V1-V10) have been applied successfully
- [ ] `baseline-on-migrate` is enabled
- [ ] `ddl-auto=validate` is set (schema is managed by Flyway, not Hibernate)
- [ ] Review migration logs on startup

### PostgreSQL

- [ ] Use PostgreSQL 16 or later
- [ ] Configure `max_connections` to accommodate `DB_POOL_SIZE` per instance
- [ ] Enable `pg_stat_statements` for query monitoring
- [ ] Configure WAL archiving for point-in-time recovery

---

## Monitoring

### Actuator Endpoints

- [ ] Verify `/actuator/health` returns `UP`
- [ ] Verify `/actuator/info` returns expected application info
- [ ] Verify `/actuator/metrics` is accessible
- [ ] Restrict actuator endpoints to internal network only
- [ ] Configure actuator base path if exposing behind a reverse proxy

### Custom Health

- [ ] Verify `/health` returns version `10.10.0`
- [ ] Configure external monitoring to poll this endpoint
- [ ] Set up alerting for non-UP responses

### Logging

- [ ] Set `LOG_LEVEL_ROOT=INFO` in production
- [ ] Set `LOG_LEVEL_APP=INFO` or `WARN` in production
- [ ] Configure log rotation (size-based and time-based)
- [ ] Verify `LOG_DIR` is writable and has sufficient disk space
- [ ] Ship logs to a centralized logging system (ELK, Datadog, CloudWatch)

---

## Performance

### JVM Tuning

- [ ] Set JVM heap size: `-Xms512m -Xmx1024m` (adjust based on workload)
- [ ] Use container-aware JVM settings: `-XX:MaxRAMPercentage=75.0`
- [ ] Enable GC logging for production analysis
- [ ] Monitor JVM memory usage via Actuator

### HikariCP

- [ ] Tune `DB_POOL_SIZE` based on concurrent request volume
- [ ] Monitor connection wait time and active connections
- [ ] Set `maximumPoolSize` appropriately (default: 10)
- [ ] Configure `connectionTimeout` and `maxLifetime`

### General

- [ ] Run the application with at least 2GB of available memory
- [ ] Use Alpine-based Docker images for minimal footprint
- [ ] Enable Gzip compression at the reverse proxy
- [ ] Configure appropriate `start_period` for health checks during deployment

---

## Reliability

### Restart Policy

- [ ] `restart: unless-stopped` is configured for both services
- [ ] Verify containers restart after host reboot
- [ ] Test manual container restart and verify recovery

### Health Checks

- [ ] PostgreSQL health check is configured (pg_isready, 10s interval, 5s timeout, 5 retries)
- [ ] Application depends on database with `condition: service_healthy`
- [ ] Application health check is configured (if using custom healthcheck in compose)
- [ ] External monitoring polls `/actuator/health` or `/health`

### Data Persistence

- [ ] `postgres-data` named volume is used for database persistence
- [ ] `./logs` bind mount is configured for log persistence
- [ ] Backup volume data regularly
- [ ] Test data persistence across container restarts

### Deployment

- [ ] Use `docker compose up -d` for zero-downtime restarts
- [ ] Test rolling updates if running multiple instances
- [ ] Verify Flyway migrations run correctly on deployment
- [ ] Keep previous image version available for rollback

---

## Observability

### Metrics Collection

- [ ] Export Actuator metrics to a monitoring system (Prometheus, Datadog)
- [ ] Monitor JVM metrics (heap, GC, threads)
- [ ] Monitor HTTP request metrics (response times, error rates)
- [ ] Monitor database connection pool metrics

### Log Aggregation

- [ ] Centralize logs from all containers
- [ ] Set up log-based alerts for ERROR level messages
- [ ] Correlate request IDs across application and database logs
- [ ] Retain logs for at least 30 days

### Alerting

- [ ] Alert on application health check failures
- [ ] Alert on database connection pool exhaustion
- [ ] Alert on high error rates (> 1% of requests)
- [ ] Alert on disk space usage
- [ ] Alert on memory usage exceeding 80%
