# ADR-006: Rule Engine

## Context
Architecture decisions must be driven by configurable, deterministic engineering rules. Rules must support editing without code changes and must not be hardcoded in services.

## Decision
Implement a configurable Rule Engine:
1. YAML-based rule files (`src/main/resources/rules/engineering-rules.yml`)
2. 16 initial rules covering scalability, architecture, high-availability, database, performance, security, deployment, and messaging
3. Text-based condition parsing supporting `>`, `<`, `>=`, `<=`, `==`, `!=`, `&&`, `||`
4. Rule priorities for ordering and importance
5. Rule groups for categorization
6. Caching via `@Cacheable` for repeated evaluations
7. Database-backed rules for runtime editing (future use)

## Alternatives Considered
1. **Drools/BRMS**: Rejected — heavy dependency, overengineered for 16 rules
2. **Hardcoded if-else in services**: Rejected — violates configurability requirement
3. **JSON rules**: YAML chosen for better readability
4. **DSL-based parser**: Deferred — text-based parsing sufficient for current rule complexity

## Consequences
- Rules can be edited without recompilation
- Caching improves repeated evaluation performance
- Text-based condition parsing limits expressiveness
- Rule file must follow exact structure (YAML deserialization)
- Not suitable for complex rule chains or backward chaining

## Reason for Selection
The YAML-based rule engine provides the right balance of configurability and simplicity for the research phase, with a clear upgrade path to a DSL-based engine.
