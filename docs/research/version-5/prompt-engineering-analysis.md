# Prompt Engineering Analysis

## Overview
The HRRE module uses prompt templates to structure AI requests. Prompts transform structured RIM output into AI-context while maintaining explainability.

## Prompt Templates
1. **Requirement Analysis** — Identify issues, ambiguities, conflicts
2. **Architecture Recommendation** — Suggest architecture patterns
3. **Architecture Decision** — Generate full architecture decisions
4. **Validation Prompt** — Re-validate AI's own output

## Prompt Structure
Each template includes:
- **System Message** — Role definition (architecture expert)
- **Context** — Structured requirements from RIM
- **Output Format** — JSON schema defining expected structure
- **Constraints** — Confidence scoring, evidence requirements

## Auto-Truncation
- Maximum 8000 characters of context
- Maximum 100 requirements per request
- Most relevant requirements prioritized (by requirement type and priority)
- Token estimation: character count / 4

## Findings
- Structured prompts produce more reliable JSON output than open-ended prompts
- Including output format examples improves schema adherence
- Auto-truncation provides graceful degradation for large documents
- Future: Dynamic prompt adjustment based on AI provider capabilities
