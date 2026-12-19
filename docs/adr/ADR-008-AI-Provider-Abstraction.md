# ADR-008: AI Provider Abstraction

## Context
The system must support multiple AI providers (mock, OpenAI, Ollama, OpenRouter) with a unified interface. AI must be optional and must never fail the application when unavailable.

## Decision
Implement the Provider Pattern:
1. `AIProvider` interface with `analyze()`, `isAvailable()`, `getProviderName()`, `estimateTokenCount()`
2. `AIProviderFactory` with provider registry (Map<String, AIProvider>)
3. Mock AIProvider always available (returns deterministic JSON)
4. OpenAI/Ollama/OpenRouter providers conditionally loaded via `@ConditionalOnProperty`
5. API keys read from environment variables only (never from config or code)
6. Graceful degradation: if provider unavailable, return fallback `{"observations":[]}`

## Alternatives Considered
1. **Single provider with configuration**: Rejected — violates open-closed principle
2. **Hardcoded provider selection**: Rejected — not extensible
3. **Spring Cloud Circuit Breaker**: Overengineered for initial implementation

## Consequences
- New providers can be added by implementing the interface
- Application never fails when AI is unavailable
- API keys never appear in code, logs, or config files
- Provider factory uses SPI-like pattern (List injection)

## Reason for Selection
The provider pattern enables the research goal of comparing multiple AI providers while maintaining system resilience and security. The factory pattern provides clean dependency injection.
