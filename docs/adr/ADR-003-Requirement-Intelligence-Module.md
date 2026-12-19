# ADR-003: Requirement Intelligence Module (RIM)

## Context
Software requirement documents contain unstructured or semi-structured text that must be converted into structured, classified, and relationships-mapped requirements for downstream analysis.

## Decision
Implement a deterministic extraction pipeline:
1. TextExtractor → SectionDetectionEngine → RequirementDetectionEngine → Classifier → RelationshipBuilder
2. No AI/ML in the extraction phase — all deterministic heuristics
3. Keywords stored as separate entities with weighting
4. Confidence scoring based on structural analysis (section depth, imperative verbs, domain terms)

## Alternatives Considered
1. **ML-based extraction**: Rejected for v3.0 — requires training data and introduces non-deterministic behavior
2. **Regex-only extraction**: Partially used but insufficient for varied document structures
3. **Manual requirement entry**: Rejected — defeats automation goal

## Consequences
- Deterministic extraction ensures reproducibility for research
- No training data required
- Extraction quality depends on document structure quality
- 80%+ accuracy on well-structured documents
- Poor performance on highly unstructured documents

## Reason for Selection
Deterministic extraction aligns with the research goal of producing consistent, reproducible results that can be evaluated against AI-enhanced versions in later modules.
