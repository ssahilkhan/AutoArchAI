# ADR-007: Decision Engine and Conflict Resolution

## Context
Architecture decisions must be generated from requirements, business rules, AI observations, and engineering rules. When the AI and rule engine disagree, the system must resolve conflicts deterministically.

## Decision
Implement a tiered Decision Engine with Conflict Resolution:
1. Decision Engine evaluates: Requirements → Rule Engine → AI Observations → Conflict Resolver → Decision
2. Conflict Resolver assigns weights: Engineering rules (70%), AI (30%)
3. Engineering rules are always authoritative
4. Each decision includes: decision ID, name, reason, supporting requirements, supporting rules, AI observation, confidence, priority, status
5. Conflict resolution reason is recorded in every decision

## Alternatives Considered
1. **AI-only decisions**: Rejected — violates engineering reliability
2. **Voting-based (50/50)**: Rejected — undermines engineering authority
3. **Manual resolution**: Rejected — not scalable
4. **Weighted average with thresholds**: Current approach

## Consequences
- Decisions are always explainable (conflict resolution notes)
- Engineering rules always win (deterministic and verified)
- AI recommendations are preserved as references
- Confidence scoring reflects conflict state (0.85 multiplier if conflict)

## Reason for Selection
This approach ensures engineering reliability while preserving AI input for research comparison. The conflict resolution records enable analysis of when and why AI disagrees with rules.
