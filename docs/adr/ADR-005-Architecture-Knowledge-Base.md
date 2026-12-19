# ADR-005: Architecture Knowledge Base

## Context
The decision engine requires a structured repository of architectural patterns, design patterns, database patterns, and deployment patterns with attributes like complexity, scalability, and security ratings.

## Decision
Implement an in-memory Knowledge Base with `ConcurrentHashMap`:
1. `KnowledgeEntry` records with 13 fields (name, description, advantages, disadvantages, etc.)
2. Initial 25 entries covering 7 pattern categories
3. Searchable by name/description
4. Registered via `@PostConstruct` initialization
5. Pattern enums for type safety

## Alternatives Considered
1. **Database-backed knowledge base**: Deferred — adds operational complexity for initial research
2. **External knowledge graph (Neo4j)**: Deferred — overengineered for initial 25 entries
3. **JSON/YAML file-based**: Not thread-safe for concurrent access
4. **Microservice knowledge service**: Overengineered for monolith phase

## Consequences
- O(1) lookup performance
- Simple to extend (add entries to KnowledgeBase)
- Entries lost on restart (not persistent)
- Not suitable for production-scale knowledge bases

## Reason for Selection
An in-memory knowledge base provides the fastest path to research while keeping the design extensible for database-backed persistence in a future version.
