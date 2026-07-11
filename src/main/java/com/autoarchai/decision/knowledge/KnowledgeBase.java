package com.autoarchai.decision.knowledge;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service("esadeKnowledgeBase")
@Slf4j
public class KnowledgeBase {

    private final Map<String, KnowledgeEntry> entries = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        register(getLayeredArchitecture());
        register(getMicroservicesArchitecture());
        register(getEventDrivenArchitecture());
        register(getHexagonalArchitecture());
        register(getCqrsPattern());
        register(getDomainDrivenDesign());
        register(getSingletonPattern());
        register(getFactoryPattern());
        register(getRelationalDatabase());
        register(getDocumentStore());
        register(getKeyValueStore());
        register(getGraphDatabase());
        register(getInMemoryDatabase());
        register(getPointToPointMessaging());
        register(getPublishSubscribeMessaging());
        register(getJwtAuthentication());
        register(getOauth2Pattern());
        register(getRbacPattern());
        register(getLocalCache());
        register(getDistributedCache());
        register(getMonolithDeployment());
        register(getMicroservicesDeployment());
        register(getContainerOrchestration());
        register(getServerlessPattern());
        register(getBlueGreenDeployment());

        log.info("KnowledgeBase initialized with {} entries", entries.size());
    }

    public void register(KnowledgeEntry entry) {
        entries.put(entry.id(), entry);
    }

    public KnowledgeEntry getEntry(String id) {
        return entries.get(id);
    }

    public List<KnowledgeEntry> getAllEntries() {
        return Collections.unmodifiableList(new ArrayList<>(entries.values()));
    }

    public List<KnowledgeEntry> searchByName(String query) {
        String lower = query.toLowerCase();
        return entries.values().stream()
                .filter(e -> e.name().toLowerCase().contains(lower)
                        || e.description().toLowerCase().contains(lower))
                .toList();
    }

    public int getEntryCount() {
        return entries.size();
    }

    private KnowledgeEntry getLayeredArchitecture() {
        return KnowledgeEntry.builder()
                .id("ARCH-LAYERED")
                .name("Layered Architecture")
                .description("Organizes system into horizontal layers where each layer has a specific responsibility. "
                        + "Common layers include presentation, business logic, persistence, and infrastructure.")
                .advantages("Simple to understand; well-defined separation of concerns; layer isolation; "
                        + "easy to test individual layers; familiar to most developers")
                .disadvantages("May lead to monolithic deployments; layer bypass temptation; "
                        + "performance overhead from multiple layers; can become rigid over time")
                .recommendedUsage("Enterprise applications with well-defined boundaries; teams familiar with traditional architecture; "
                        + "applications with moderate complexity")
                .avoidUsage("Highly scalable systems requiring fine-grained scaling; microservices-ready applications; "
                        + "systems requiring extreme performance")
                .prerequisites("Understanding of separation of concerns; clear layer boundaries defined upfront")
                .complexity(KnowledgeEntry.Complexity.LOW)
                .maintainability(KnowledgeEntry.Maintainability.HIGH)
                .scalability(KnowledgeEntry.Scalability.LOW)
                .reliability(KnowledgeEntry.Reliability.MEDIUM)
                .security(KnowledgeEntry.Security.MEDIUM)
                .build();
    }

    private KnowledgeEntry getMicroservicesArchitecture() {
        return KnowledgeEntry.builder()
                .id("ARCH-MICROSERVICES")
                .name("Microservices Architecture")
                .description("Decomposes application into small, independent services that communicate over the network. "
                        + "Each service is responsible for a specific business capability and can be deployed independently.")
                .advantages("Independent scaling; independent deployment; technology diversity; "
                        + "fault isolation; team autonomy; faster development cycles")
                .disadvantages("Distributed system complexity; network overhead; data consistency challenges; "
                        + "operational complexity; debugging difficulty; inter-service communication costs")
                .recommendedUsage("Large teams; complex domains; systems requiring independent scaling; "
                        + "organizations practicing DevOps; high-availability systems")
                .avoidUsage("Small teams; simple applications; prototyping; systems where network latency is critical; "
                        + "teams without DevOps experience")
                .prerequisites("Containerization; orchestration platform (Kubernetes); CI/CD pipeline; "
                        + "monitoring infrastructure; DevOps culture")
                .complexity(KnowledgeEntry.Complexity.HIGH)
                .maintainability(KnowledgeEntry.Maintainability.MEDIUM)
                .scalability(KnowledgeEntry.Scalability.HIGH)
                .reliability(KnowledgeEntry.Reliability.HIGH)
                .security(KnowledgeEntry.Security.HIGH)
                .build();
    }

    private KnowledgeEntry getEventDrivenArchitecture() {
        return KnowledgeEntry.builder()
                .id("ARCH-EVENT-DRIVEN")
                .name("Event-Driven Architecture")
                .description("Components communicate through events. Producers emit events without knowing consumers. "
                        + "Consumers react to events asynchronously, enabling loose coupling and scalability.")
                .advantages("Loose coupling; excellent scalability; real-time processing; "
                        + "event sourcing enables audit trails; asynchronous processing")
                .disadvantages("Eventual consistency; debugging complexity; event schema management; "
                        + "exactly-once delivery challenges; testing difficulty")
                .recommendedUsage("Real-time systems; IoT applications; microservices communication; "
                        + "systems requiring audit trails; workflow automation")
                .avoidUsage("Simple CRUD applications; systems requiring strong consistency; "
                        + "applications with simple request-response needs")
                .prerequisites("Message broker (Kafka, RabbitMQ); event schema registry; "
                        + "event sourcing knowledge; eventual consistency tolerance")
                .complexity(KnowledgeEntry.Complexity.HIGH)
                .maintainability(KnowledgeEntry.Maintainability.MEDIUM)
                .scalability(KnowledgeEntry.Scalability.HIGH)
                .reliability(KnowledgeEntry.Reliability.MEDIUM)
                .security(KnowledgeEntry.Security.MEDIUM)
                .build();
    }

    private KnowledgeEntry getHexagonalArchitecture() {
        return KnowledgeEntry.builder()
                .id("ARCH-HEXAGONAL")
                .name("Hexagonal Architecture (Ports and Adapters)")
                .description("Core business logic is isolated from external concerns through ports (interfaces) "
                        + "and adapters (implementations). External systems connect through adapters.")
                .advantages("Business logic independence; testability; framework independence; "
                        + "easy to swap external dependencies; clear boundaries")
                .disadvantages("Increased abstraction layers; more interfaces; can be over-engineered for simple applications; "
                        + "learning curve for team")
                .recommendedUsage("Complex business domains; long-lived applications; "
                        + "systems requiring multiple integrations; DDD projects")
                .avoidUsage("Simple CRUD applications; prototypes; short-lived projects; small teams")
                .prerequisites("Strong understanding of dependency inversion; interface-driven design; "
                        + "clean architecture principles")
                .complexity(KnowledgeEntry.Complexity.MEDIUM)
                .maintainability(KnowledgeEntry.Maintainability.HIGH)
                .scalability(KnowledgeEntry.Scalability.MEDIUM)
                .reliability(KnowledgeEntry.Reliability.HIGH)
                .security(KnowledgeEntry.Security.MEDIUM)
                .build();
    }

    private KnowledgeEntry getCqrsPattern() {
        return KnowledgeEntry.builder()
                .id("ARCH-CQRS")
                .name("Command Query Responsibility Segregation")
                .description("Separates read and write operations into different models. Commands handle writes, "
                        + "queries handle reads. Each model can be optimized independently.")
                .advantages("Read/write optimization independence; improved performance; "
                        + "scalability through separate read replicas; team specialization")
                .disadvantages("Increased complexity; eventual consistency between models; "
                        + "duplicated data; more infrastructure needed")
                .recommendedUsage("High-read-load systems; write-heavy applications; "
                        + "systems where read/write patterns differ significantly")
                .avoidUsage("Simple CRUD applications; systems requiring strong consistency; "
                        + "small teams; simple domains")
                .prerequisites("Event sourcing knowledge; message broker; separate data stores; "
                        + "eventual consistency tolerance")
                .complexity(KnowledgeEntry.Complexity.HIGH)
                .maintainability(KnowledgeEntry.Maintainability.MEDIUM)
                .scalability(KnowledgeEntry.Scalability.HIGH)
                .reliability(KnowledgeEntry.Reliability.MEDIUM)
                .security(KnowledgeEntry.Security.MEDIUM)
                .build();
    }

    private KnowledgeEntry getDomainDrivenDesign() {
        return KnowledgeEntry.builder()
                .id("ARCH-DDD")
                .name("Domain-Driven Design")
                .description("Focuses on modeling the domain with a rich domain model, ubiquitous language, "
                        + "and bounded contexts. Emphasizes collaboration between technical and domain experts.")
                .advantages("Domain alignment; shared language; strategic design; maintainable complex domains; "
                        + "clear boundaries through bounded contexts")
                .disadvantages("Steep learning curve; requires domain experts; can be over-engineered; "
                        + "significant upfront modeling effort")
                .recommendedUsage("Complex business domains; long-lived enterprise applications; "
                        + "systems where domain complexity exceeds technical complexity")
                .avoidUsage("Simple CRUD applications; prototypes; domains without significant complexity; "
                        + "teams without domain expert access")
                .prerequisites("Domain expert availability; understanding of strategic and tactical patterns; "
                        + "aggregates, value objects, domain events, repositories")
                .complexity(KnowledgeEntry.Complexity.HIGH)
                .maintainability(KnowledgeEntry.Maintainability.HIGH)
                .scalability(KnowledgeEntry.Scalability.MEDIUM)
                .reliability(KnowledgeEntry.Reliability.HIGH)
                .security(KnowledgeEntry.Security.MEDIUM)
                .build();
    }

    private KnowledgeEntry getSingletonPattern() {
        return KnowledgeEntry.builder()
                .id("DESIGN-SINGLETON")
                .name("Singleton Pattern")
                .description("Ensures a class has only one instance and provides a global access point to it. "
                        + "Useful for shared resources like configuration, logging, or connection pools.")
                .advantages("Controlled access to single instance; reduced memory footprint; "
                        + "global access point; lazy initialization possible")
                .disadvantages("Global state; testing difficulty; hidden dependencies; "
                        + "concurrency issues; violated single responsibility principle")
                .recommendedUsage("Logging services; configuration managers; connection pools; "
                        + "thread pools; cache managers")
                .avoidUsage("Stateful services; when testability is critical; "
                        + "when multiple instances may be needed later")
                .prerequisites("Thread-safety knowledge for concurrent environments")
                .complexity(KnowledgeEntry.Complexity.LOW)
                .maintainability(KnowledgeEntry.Maintainability.LOW)
                .scalability(KnowledgeEntry.Scalability.LOW)
                .reliability(KnowledgeEntry.Reliability.LOW)
                .security(KnowledgeEntry.Security.LOW)
                .build();
    }

    private KnowledgeEntry getFactoryPattern() {
        return KnowledgeEntry.builder()
                .id("DESIGN-FACTORY")
                .name("Factory Pattern")
                .description("Provides an interface for creating objects without specifying their concrete classes. "
                        + "The factory method lets subclasses decide which class to instantiate.")
                .advantages("Loose coupling; centralized creation logic; "
                        + "easy to add new product types; promotes interface-based design")
                .disadvantages("More classes; increased complexity; may hide dependencies")
                .recommendedUsage("When a class cannot anticipate the objects it must create; "
                        + "when subclasses need to specify created objects; when creation logic is complex")
                .avoidUsage("Simple object creation; when constructor is sufficient; "
                        + "when only one product type exists")
                .prerequisites("Understanding of inheritance and polymorphism")
                .complexity(KnowledgeEntry.Complexity.LOW)
                .maintainability(KnowledgeEntry.Maintainability.HIGH)
                .scalability(KnowledgeEntry.Scalability.LOW)
                .reliability(KnowledgeEntry.Reliability.MEDIUM)
                .security(KnowledgeEntry.Security.LOW)
                .build();
    }

    private KnowledgeEntry getRelationalDatabase() {
        return KnowledgeEntry.builder()
                .id("DB-RELATIONAL")
                .name("Relational Database (SQL)")
                .description("Stores data in tables with predefined schemas, supporting ACID transactions, "
                        + "joins, and complex queries. Examples: PostgreSQL, MySQL, Oracle.")
                .advantages("ACID compliance; strong consistency; complex queries; "
                        + "mature ecosystem; referential integrity; standard query language")
                .disadvantages("Schema rigidity; scaling challenges; impedance mismatch; "
                        + "expensive joins at scale; fixed schema migrations")
                .recommendedUsage("Financial systems; transactional systems; applications requiring complex joins; "
                        + "systems needing strong consistency; reporting applications")
                .avoidUsage("Massive-scale unstructured data; real-time analytics at petabyte scale; "
                        + "extremely high write throughput scenarios")
                .prerequisites("Database design normalization; indexing strategy; migration management")
                .complexity(KnowledgeEntry.Complexity.MEDIUM)
                .maintainability(KnowledgeEntry.Maintainability.HIGH)
                .scalability(KnowledgeEntry.Scalability.LOW)
                .reliability(KnowledgeEntry.Reliability.HIGH)
                .security(KnowledgeEntry.Security.HIGH)
                .build();
    }

    private KnowledgeEntry getDocumentStore() {
        return KnowledgeEntry.builder()
                .id("DB-DOCUMENT")
                .name("Document Store (NoSQL)")
                .description("Stores data as documents (JSON, BSON) with flexible schemas. "
                        + "Each document can have different fields. Examples: MongoDB, Couchbase.")
                .advantages("Schema flexibility; horizontal scaling; fast development; "
                        + "natural JSON mapping; easy replication")
                .disadvantages("Limited joins; eventual consistency in some configurations; "
                        + "no ACID guarantees; complex transactions; less mature tooling")
                .recommendedUsage("Content management systems; catalogs; user profiles; "
                        + "applications with varying data shapes; rapid prototyping")
                .avoidUsage("Financial transactions; systems requiring complex joins; "
                        + "applications needing strong consistency across documents")
                .prerequisites("Understanding of denormalization; indexing in document stores; "
                        + "data modeling for NoSQL")
                .complexity(KnowledgeEntry.Complexity.MEDIUM)
                .maintainability(KnowledgeEntry.Maintainability.MEDIUM)
                .scalability(KnowledgeEntry.Scalability.HIGH)
                .reliability(KnowledgeEntry.Reliability.MEDIUM)
                .security(KnowledgeEntry.Security.MEDIUM)
                .build();
    }

    private KnowledgeEntry getKeyValueStore() {
        return KnowledgeEntry.builder()
                .id("DB-KEYVALUE")
                .name("Key-Value Store")
                .description("Simplest NoSQL data model storing key-value pairs. Extremely fast lookups "
                        + "by key. Examples: Redis, DynamoDB, Riak.")
                .advantages("Extreme performance; simple data model; easy horizontal scaling; "
                        + "low latency; suitable for caching")
                .disadvantages("Limited query capability; no complex relationships; "
                        + "value structure not enforced; no joins")
                .recommendedUsage("Caching; session storage; user preferences; "
                        + "real-time leaderboards; configuration storage")
                .avoidUsage("Complex query requirements; relational data; financial transactions; "
                        + "applications needing data relationships")
                .prerequisites("Understanding of cache invalidation; data expiration strategies")
                .complexity(KnowledgeEntry.Complexity.LOW)
                .maintainability(KnowledgeEntry.Maintainability.HIGH)
                .scalability(KnowledgeEntry.Scalability.HIGH)
                .reliability(KnowledgeEntry.Reliability.MEDIUM)
                .security(KnowledgeEntry.Security.LOW)
                .build();
    }

    private KnowledgeEntry getGraphDatabase() {
        return KnowledgeEntry.builder()
                .id("DB-GRAPH")
                .name("Graph Database")
                .description("Stores data as nodes and edges, optimized for relationship-heavy queries. "
                        + "Each node represents an entity, each edge represents a relationship. Examples: Neo4j, Amazon Neptune.")
                .advantages("Excellent relationship queries; intuitive data modeling for connected data; "
                        + "real-time traversals; flexible schema")
                .disadvantages("Complex scaling; specialized query language (Cypher); "
                        + "less mature ecosystem; not suitable for all workloads")
                .recommendedUsage("Social networks; recommendation engines; fraud detection; "
                        + "knowledge graphs; network analysis")
                .avoidUsage("Simple CRUD; document storage; high-volume transactional data; "
                        + "tabular reporting")
                .prerequisites("Understanding of graph theory; Cypher query language; "
                        + "data modeling for graphs")
                .complexity(KnowledgeEntry.Complexity.MEDIUM)
                .maintainability(KnowledgeEntry.Maintainability.MEDIUM)
                .scalability(KnowledgeEntry.Scalability.MEDIUM)
                .reliability(KnowledgeEntry.Reliability.MEDIUM)
                .security(KnowledgeEntry.Security.MEDIUM)
                .build();
    }

    private KnowledgeEntry getInMemoryDatabase() {
        return KnowledgeEntry.builder()
                .id("DB-INMEMORY")
                .name("In-Memory Database")
                .description("Stores data primarily in RAM for extremely fast access. "
                        + "Often used for caching, real-time analytics, and session management. Examples: Redis, Hazelcast.")
                .advantages("Microsecond latency; high throughput; real-time processing; "
                        + "automatic data structure optimization")
                .disadvantages("Volatile data (unless persisted); memory cost; "
                        + "limited capacity by RAM; backup complexity")
                .recommendedUsage("Real-time analytics; caching layer; session stores; "
                        + "rate limiting; real-time leaderboards")
                .avoidUsage("Persistent storage requirements; data exceeding memory capacity; "
                        + "primary database for critical data")
                .prerequisites("Memory sizing; persistence strategy; high-availability configuration")
                .complexity(KnowledgeEntry.Complexity.LOW)
                .maintainability(KnowledgeEntry.Maintainability.HIGH)
                .scalability(KnowledgeEntry.Scalability.HIGH)
                .reliability(KnowledgeEntry.Reliability.LOW)
                .security(KnowledgeEntry.Security.LOW)
                .build();
    }

    private KnowledgeEntry getPointToPointMessaging() {
        return KnowledgeEntry.builder()
                .id("MSG-P2P")
                .name("Point-to-Point Messaging")
                .description("Messages are sent to a queue where exactly one consumer processes each message. "
                        + "Ensures each message is processed exactly once by a single consumer.")
                .advantages("Guaranteed delivery; load balancing across consumers; "
                        + "message ordering; simple semantics")
                .disadvantages("No broadcast capability; consumer must be available; "
                        + "queue management overhead")
                .recommendedUsage("Task distribution; workload balancing; "
                        + "guaranteed message processing; command execution")
                .avoidUsage("Broadcast scenarios; event notification to multiple consumers; "
                        + "pub-sub requirements")
                .prerequisites("Message broker (RabbitMQ, ActiveMQ, SQS)")
                .complexity(KnowledgeEntry.Complexity.LOW)
                .maintainability(KnowledgeEntry.Maintainability.HIGH)
                .scalability(KnowledgeEntry.Scalability.HIGH)
                .reliability(KnowledgeEntry.Reliability.HIGH)
                .security(KnowledgeEntry.Security.MEDIUM)
                .build();
    }

    private KnowledgeEntry getPublishSubscribeMessaging() {
        return KnowledgeEntry.builder()
                .id("MSG-PUBSUB")
                .name("Publish-Subscribe Messaging")
                .description("Messages are published to topics and delivered to all subscribers. "
                        + "Enables broadcast communication with decoupled publishers and subscribers.")
                .advantages("Broadcast to multiple consumers; loose coupling; "
                        + "dynamic subscriber addition; real-time distribution")
                .disadvantages("No delivery guarantee per consumer; message duplication; "
                        + "subscriber management complexity; ordering challenges")
                .recommendedUsage("Event distribution; notifications; data replication; "
                        + "system integration; real-time updates")
                .avoidUsage("Command execution; workload distribution; "
                        + "guaranteed single-consumer processing")
                .prerequisites("Message broker with pub-sub support (Kafka, RabbitMQ, Redis Pub/Sub)")
                .complexity(KnowledgeEntry.Complexity.LOW)
                .maintainability(KnowledgeEntry.Maintainability.HIGH)
                .scalability(KnowledgeEntry.Scalability.HIGH)
                .reliability(KnowledgeEntry.Reliability.MEDIUM)
                .security(KnowledgeEntry.Security.MEDIUM)
                .build();
    }

    private KnowledgeEntry getJwtAuthentication() {
        return KnowledgeEntry.builder()
                .id("SEC-JWT")
                .name("JWT Authentication")
                .description("Stateless authentication using JSON Web Tokens. Tokens contain claims about the user "
                        + "and are digitally signed. No server-side session storage required.")
                .advantages("Stateless; scalable; cross-domain; self-contained; "
                        + "works with mobile and web clients")
                .disadvantages("Token revocation complexity; token size; "
                        + "secret key management; no built-in encryption")
                .recommendedUsage("REST API authentication; microservices security; "
                        + "single sign-on; mobile app authentication")
                .avoidUsage("High-security applications needing immediate revocation; "
                        + "systems without HTTPS; short-lived sessions")
                .prerequisites("JWT library; secure key storage; HTTPS enforcement; "
                        + "understanding of token expiration and refresh")
                .complexity(KnowledgeEntry.Complexity.LOW)
                .maintainability(KnowledgeEntry.Maintainability.HIGH)
                .scalability(KnowledgeEntry.Scalability.HIGH)
                .reliability(KnowledgeEntry.Reliability.MEDIUM)
                .security(KnowledgeEntry.Security.MEDIUM)
                .build();
    }

    private KnowledgeEntry getOauth2Pattern() {
        return KnowledgeEntry.builder()
                .id("SEC-OAUTH2")
                .name("OAuth 2.0 Authorization Framework")
                .description("Industry-standard protocol for authorization. Enables third-party applications "
                        + "to obtain limited access to user accounts on an HTTP service.")
                .advantages("Industry standard; granular access control; "
                        + "supports multiple grant types; third-party access management")
                .disadvantages("Complex protocol; multiple flow types; "
                        + "token management overhead; requires authorization server")
                .recommendedUsage("Third-party API access; delegated authorization; "
                        + "social login; mobile application authentication")
                .avoidUsage("Simple first-party applications; "
                        + "internal-only systems without third-party access needs")
                .prerequisites("Authorization server (Keycloak, Auth0, Okta); "
                        + "understanding of grant types; redirect URI management")
                .complexity(KnowledgeEntry.Complexity.MEDIUM)
                .maintainability(KnowledgeEntry.Maintainability.MEDIUM)
                .scalability(KnowledgeEntry.Scalability.HIGH)
                .reliability(KnowledgeEntry.Reliability.HIGH)
                .security(KnowledgeEntry.Security.HIGH)
                .build();
    }

    private KnowledgeEntry getRbacPattern() {
        return KnowledgeEntry.builder()
                .id("SEC-RBAC")
                .name("Role-Based Access Control")
                .description("Access decisions based on user roles. Permissions are assigned to roles, "
                        + "and users are assigned to roles. Simplifies access management for large systems.")
                .advantages("Simplified permission management; audit-friendly; "
                        + "role hierarchy support; separation of duties")
                .disadvantages("Role explosion at scale; not fine-grained; "
                        + "no attribute-based conditions; static permission model")
                .recommendedUsage("Enterprise applications; systems with well-defined user categories; "
                        + "administrative interfaces; content management systems")
                .avoidUsage("Highly dynamic permissions; fine-grained access control; "
                        + "context-aware authorization; multi-dimensional access requirements")
                .prerequisites("User management system; role hierarchy design; "
                        + "permission assignment strategy")
                .complexity(KnowledgeEntry.Complexity.LOW)
                .maintainability(KnowledgeEntry.Maintainability.HIGH)
                .scalability(KnowledgeEntry.Scalability.HIGH)
                .reliability(KnowledgeEntry.Reliability.MEDIUM)
                .security(KnowledgeEntry.Security.HIGH)
                .build();
    }

    private KnowledgeEntry getLocalCache() {
        return KnowledgeEntry.builder()
                .id("CACHE-LOCAL")
                .name("Local Cache")
                .description("Caches data in the application's local memory. Fastest cache option "
                        + "as no network calls are involved. Examples: Caffeine, Guava Cache, Ehcache.")
                .advantages("Fastest access (microseconds); no network overhead; "
                        + "simple implementation; low operational overhead")
                .disadvantages("Limited by heap memory; cache duplication across instances; "
                        + "cache invalidation complexity in distributed systems; memory pressure")
                .recommendedUsage("Single-instance applications; read-heavy data; "
                        + "static reference data; computation result caching")
                .avoidUsage("Distributed systems requiring cache consistency; large datasets; "
                        + "multi-instance deployments")
                .prerequisites("Understanding of heap memory management; cache eviction policies; "
                        + "data freshness requirements")
                .complexity(KnowledgeEntry.Complexity.LOW)
                .maintainability(KnowledgeEntry.Maintainability.HIGH)
                .scalability(KnowledgeEntry.Scalability.LOW)
                .reliability(KnowledgeEntry.Reliability.LOW)
                .security(KnowledgeEntry.Security.LOW)
                .build();
    }

    private KnowledgeEntry getDistributedCache() {
        return KnowledgeEntry.builder()
                .id("CACHE-DISTRIBUTED")
                .name("Distributed Cache")
                .description("Shared cache across multiple application instances. All instances "
                        + "access the same cache store. Examples: Redis Cluster, Hazelcast, Memcached.")
                .advantages("Shared state across instances; consistency; "
                        + "scalable storage; dedicated infrastructure")
                .disadvantages("Network latency; operational complexity; "
                        + "cache stampede risk; serialization overhead")
                .recommendedUsage("Multi-instance applications; shared session storage; "
                        + "distributed computation results; API response caching")
                .avoidUsage("Single-instance applications; latency-critical paths; "
                        + "small datasets fitting in local memory")
                .prerequisites("Cache cluster management; network configuration; "
                        + "serialization strategy; cache invalidation design")
                .complexity(KnowledgeEntry.Complexity.MEDIUM)
                .maintainability(KnowledgeEntry.Maintainability.MEDIUM)
                .scalability(KnowledgeEntry.Scalability.HIGH)
                .reliability(KnowledgeEntry.Reliability.HIGH)
                .security(KnowledgeEntry.Security.MEDIUM)
                .build();
    }

    private KnowledgeEntry getMonolithDeployment() {
        return KnowledgeEntry.builder()
                .id("DEPLOY-MONOLITH")
                .name("Monolithic Deployment")
                .description("Single deployable unit containing all application components. "
                        + "The entire application is built, tested, and deployed together.")
                .advantages("Simple deployment; easy debugging; straightforward testing; "
                        + "no network overhead; simple monitoring")
                .disadvantages("Scaling entire application; long build times; "
                        + "technology lock-in; deployment coupling")
                .recommendedUsage("Small teams; simple applications; prototypes; "
                        + "early-stage startups; applications with predictable load")
                .avoidUsage("Large teams; complex domains; high-scale systems; "
                        + "independent deployment requirements")
                .prerequisites("Build pipeline; deployment automation; basic monitoring")
                .complexity(KnowledgeEntry.Complexity.LOW)
                .maintainability(KnowledgeEntry.Maintainability.HIGH)
                .scalability(KnowledgeEntry.Scalability.LOW)
                .reliability(KnowledgeEntry.Reliability.MEDIUM)
                .security(KnowledgeEntry.Security.MEDIUM)
                .build();
    }

    private KnowledgeEntry getMicroservicesDeployment() {
        return KnowledgeEntry.builder()
                .id("DEPLOY-MICROSERVICES")
                .name("Microservices Deployment")
                .description("Each service is deployed independently. Services can be scaled, updated, "
                        + "and deployed without affecting other services.")
                .advantages("Independent deployment; independent scaling; fault isolation; "
                        + "technology diversity; team autonomy")
                .disadvantages("Operational overhead; complex networking; "
                        + "distributed monitoring; deployment coordination; versioning complexity")
                .recommendedUsage("Large teams; independent scaling requirements; "
                        + "frequent deployments; polyglot environments")
                .avoidUsage("Small teams; simple applications; lack of DevOps maturity")
                .prerequisites("Containerization; orchestration; CI/CD; monitoring; "
                        + "service mesh; DevOps culture")
                .complexity(KnowledgeEntry.Complexity.HIGH)
                .maintainability(KnowledgeEntry.Maintainability.MEDIUM)
                .scalability(KnowledgeEntry.Scalability.HIGH)
                .reliability(KnowledgeEntry.Reliability.HIGH)
                .security(KnowledgeEntry.Security.HIGH)
                .build();
    }

    private KnowledgeEntry getContainerOrchestration() {
        return KnowledgeEntry.builder()
                .id("DEPLOY-CONTAINER-ORCH")
                .name("Container Orchestration")
                .description("Automated deployment, scaling, and management of containerized applications. "
                        + "Handles load balancing, service discovery, and self-healing. Example: Kubernetes.")
                .advantages("Automated scaling; self-healing; service discovery; "
                        + "rolling updates; resource optimization; portability")
                .disadvantages("Steep learning curve; operational complexity; "
                        + "infrastructure cost; debugging difficulty; overkill for small applications")
                .recommendedUsage("Microservices deployment; auto-scaling applications; "
                        + "multi-service environments; cloud-native applications")
                .avoidUsage("Single-service applications; small teams without DevOps; "
                        + "simple batch processing; prototyping")
                .prerequisites("Containerization (Docker); cluster management; "
                        + "networking concepts; persistent storage management")
                .complexity(KnowledgeEntry.Complexity.HIGH)
                .maintainability(KnowledgeEntry.Maintainability.MEDIUM)
                .scalability(KnowledgeEntry.Scalability.HIGH)
                .reliability(KnowledgeEntry.Reliability.HIGH)
                .security(KnowledgeEntry.Security.HIGH)
                .build();
    }

    private KnowledgeEntry getServerlessPattern() {
        return KnowledgeEntry.builder()
                .id("DEPLOY-SERVERLESS")
                .name("Serverless Computing")
                .description("Cloud computing model where the cloud provider manages infrastructure. "
                        + "Code runs in stateless containers triggered by events. Pay-per-execution pricing.")
                .advantages("No infrastructure management; automatic scaling; "
                        + "pay-per-use; rapid deployment; reduced operational costs")
                .disadvantages("Cold start latency; execution time limits; "
                        + "vendor lock-in; stateless constraints; debugging difficulty")
                .recommendedUsage("Event-driven workloads; intermittent workloads; "
                        + "microservices with variable load; scheduled tasks; APIs")
                .avoidUsage("Long-running processes; latency-sensitive applications; "
                        + "stateful applications; high-performance computing")
                .prerequisites("Cloud provider account (AWS Lambda, Azure Functions, GCP Cloud Functions); "
                        + "understanding of stateless design; event-driven patterns")
                .complexity(KnowledgeEntry.Complexity.MEDIUM)
                .maintainability(KnowledgeEntry.Maintainability.HIGH)
                .scalability(KnowledgeEntry.Scalability.HIGH)
                .reliability(KnowledgeEntry.Reliability.MEDIUM)
                .security(KnowledgeEntry.Security.HIGH)
                .build();
    }

    private KnowledgeEntry getBlueGreenDeployment() {
        return KnowledgeEntry.builder()
                .id("DEPLOY-BLUE-GREEN")
                .name("Blue-Green Deployment")
                .description("Maintains two identical production environments (blue and green). "
                        + "One serves live traffic while the other is updated, then traffic is switched.")
                .advantages("Zero-downtime deployments; instant rollback; "
                        + "reduced deployment risk; easy testing in production-like environment")
                .disadvantages("Double infrastructure cost; database compatibility; "
                        + "environment synchronization; stateful service challenges")
                .recommendedUsage("Mission-critical applications; high-availability systems; "
                        + "frequent deployment cycles; zero-downtime requirements")
                .avoidUsage("Cost-constrained projects; stateful applications without stateless design; "
                        + "simple applications where downtime is acceptable")
                .prerequisites("Load balancer; database migration strategy; "
                        + "environment automation; health check endpoints")
                .complexity(KnowledgeEntry.Complexity.MEDIUM)
                .maintainability(KnowledgeEntry.Maintainability.MEDIUM)
                .scalability(KnowledgeEntry.Scalability.MEDIUM)
                .reliability(KnowledgeEntry.Reliability.HIGH)
                .security(KnowledgeEntry.Security.MEDIUM)
                .build();
    }
}
