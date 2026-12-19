# ADR-002: Document Pipeline Architecture

## Context
AutoArchAI must accept software requirement documents in multiple formats (PDF, DOCX, TXT), validate them, extract metadata, and store versioned copies for downstream processing.

## Decision
Implement a pipeline architecture with status tracking:
1. Upload → Store raw file → Validate → Extract metadata → Mark complete
2. Separate entities for document, version, and metadata
3. Storage abstraction via `StorageService` interface (local filesystem initially)
4. Sha-256 checksums for duplicate detection

## Alternatives Considered
1. **Single document entity with embedded metadata**: Rejected — violates normalization principles
2. **Cloud-only storage**: Rejected — adds cloud dependency for local development
3. **Direct file parsing without validation**: Rejected — could process corrupt documents

## Consequences
- Document pipeline provides clear status tracking (UPLOADED → STORED → VALIDATING → COMPLETED/FAILED)
- Version history enables document evolution tracking
- Storage abstraction allows future cloud migration
- Pipeline complexity adds processing latency

## Reason for Selection
The pipeline architecture provides reliability, auditability, and extensibility while keeping each step independently testable.
