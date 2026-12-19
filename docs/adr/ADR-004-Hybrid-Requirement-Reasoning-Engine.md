# ADR-004: Hybrid Requirement Reasoning Engine (HRRE)

## Context
Structured requirements from RIM need deeper analysis to identify issues, ambiguities, conflicts, and completeness gaps. AI can provide this analysis but must be controlled and validated.

## Decision
Implement a hybrid approach:
1. AI Provider Abstraction (`AIProvider` interface) supporting mock, OpenAI, Ollama, OpenRouter
2. AI is **optional** — the application works without it
3. Engineering validation **always runs after AI** to validate/correct AI output
4. AI never reads raw documents — only structured RIM output
5. OpenRouter as the primary AI provider (reads API key from environment only)

## Alternatives Considered
1. **AI-only analysis**: Rejected — violates engineering reliability requirements
2. **Rule-only analysis**: Insufficient for detecting semantic issues like ambiguity
3. **Hardcoding API keys**: Rejected — security risk

## Consequences
- AI analysis is explainable (reason, evidence, supporting IDs)
- Engineering validation acts as a safety layer
- API key security enforced via environment variables
- Additional latency from AI calls (mitigated by async design)

## Reason for Selection
The hybrid approach balances AI capability with engineering reliability, aligning with the research goal of comparing "Rule Engine only vs AI only vs Hybrid" outcomes.
