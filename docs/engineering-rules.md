# Engineering Rules

**Permanent rules governing all AutoArchAI development.**

These rules apply to every version from v5.0.0 onward. They are not suggestions — they are enforceable constraints.

---

## 1. Coding Standards

- Java 21 (LTS) only — no preview features without explicit approval
- Spring Boot 3.x conventions (constructor injection, profile-based config)
- Lombok for boilerplate reduction (getters, setters, builders, constructors)
- MapStruct for entity-DTO mapping (never manual mapping in services)
- No `@SuppressWarnings` without documented justification
- All public methods require Javadoc
- Package structure: `com.autoarchai.<module>.<layer>`

## 2. Architecture Rules

- Never expose JPA entities outside service boundaries — always use DTOs
- Controller → Service → Repository layering is mandatory
- Cross-cutting concerns via AOP or interceptors (not duplicated in every layer)
- Configuration via `application.yml` profiles (dev, test, prod)
- Flyway for all database migrations — never modify existing migrations
- New modules follow the established package structure under `com.autoarchai`

## 3. Testing Rules

- Every new class must have corresponding test class
- Unit tests for services and engines (Mockito)
- Integration tests for controllers (Spring MockMvc)
- Repository tests for data access (H2 or Testcontainers)
- No `@Disabled` tests without linked issue/ticket
- Test class naming: `<ClassName>Test.java`
- Minimum 80% code coverage for new modules
- All 250+ tests must pass before any commit

## 4. Documentation Rules

- Every major algorithm requires documentation in `docs/research/`
- Every architectural decision requires an ADR in `docs/adr/`
- Every version requires release notes in `docs/releases/`
- CHANGELOG.md updated for every version bump
- README.md updated when new modules, endpoints, or setup steps are added
- No orphaned documentation — every doc must be referenced

## 5. Git Rules

- Commit messages follow conventional commits: `<type>(<scope>): <description>`
- Types: `feat`, `fix`, `chore`, `docs`, `refactor`, `test`, `ci`
- One logical change per commit
- No secrets, API keys, or credentials in commits
- Tags created for every version: `v<MAJOR>.<MINOR>.<PATCH>`
- Branch naming: `feature/<name>`, `fix/<name>`, `chore/<name>`
- Working tree must be clean before tagging

## 6. Research Rules

- Every new module must include research documentation
- Each research document must contain:
  - Problem Statement
  - Research Motivation
  - Algorithm description
  - Pseudocode
  - Time/Space complexity analysis
  - Advantages and Limitations
  - Evaluation Strategy
- Research must be reproducible — no nondeterministic outputs without seeding
- AI-generated content must be clearly marked as such

## 7. AI Rules

- Never bypass the AI Provider interface — all AI calls go through `AIProvider`
- Never bypass the Rule Engine — engineering rules are always authoritative
- Never allow AI to directly modify engineering decisions
- AI is an assistant — it informs, it does not decide
- Every AI recommendation must be explainable (reason, evidence, trade-offs)
- API keys are read from environment variables only — never hardcoded
- AI layer is optional — the application works fully without AI
- All AI outputs pass through `EngineeringValidator` before persistence

## 8. Docker Rules

- Multi-stage Dockerfile for production builds
- Docker Compose for local development only
- No secrets in Dockerfiles or docker-compose.yml
- Health checks configured for all services
- Volume mounts for database persistence in development
- `.dockerignore` excludes target/, .git/, docs/

## 9. Security Rules

- JWT-based authentication (HMAC-SHA256)
- BCrypt password hashing (strength 12)
- CORS configured per environment
- No default credentials in production profiles
- API rate limiting on authentication endpoints
- Input validation via Bean Validation on all DTOs
- SQL injection prevented by JPA parameterized queries

## 10. Verification Strategy

Before any version release:

1. `mvn clean test` — all tests pass
2. `mvn clean package` — builds successfully
3. `git status` — working tree clean
4. `git log --oneline -10` — commit history reviewed
5. Documentation cross-reference check
6. CHANGELOG updated
7. Tag created on correct commit
8. Release notes generated

---

*These rules are permanent and apply to all future development.*
*Last updated: v5.0.0 — 2026-07-11*
