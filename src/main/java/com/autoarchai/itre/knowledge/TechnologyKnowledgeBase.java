package com.autoarchai.itre.knowledge;

import com.autoarchai.itre.entity.enums.TechnologyCategory;
import com.autoarchai.itre.knowledge.enums.*;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service("itreKnowledgeBase")
@Slf4j
public class TechnologyKnowledgeBase {

    private final Map<String, TechnologyEntry> entries = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        registerLanguages();
        registerFrameworks();
        registerDatabases();
        registerOrms();
        registerMessaging();
        registerCaching();
        registerApiGateways();
        registerAuthentication();
        registerCloudProviders();
        registerContainerPlatforms();
        registerMonitoring();
        registerLogging();
        registerSearchEngines();
        registerBuildTools();
        registerTestingFrameworks();
        registerFrontend();
        registerCICD();
        log.info("TechnologyKnowledgeBase initialized with {} entries", entries.size());
    }

    public void register(TechnologyEntry entry) { entries.put(entry.id(), entry); }
    public TechnologyEntry getEntry(String id) { return entries.get(id); }
    public List<TechnologyEntry> getAllEntries() { return List.copyOf(entries.values()); }
    public int getEntryCount() { return entries.size(); }

    public List<TechnologyEntry> getByCategory(TechnologyCategory category) {
        return entries.values().stream()
                .filter(e -> e.category() == category)
                .toList();
    }

    public List<TechnologyEntry> searchByName(String query) {
        String lower = query.toLowerCase();
        return entries.values().stream()
                .filter(e -> e.name().toLowerCase().contains(lower))
                .toList();
    }

    private void register(TechnologyEntry entry, TechnologyCategory category) {
        entries.put(entry.id(), entry);
    }

    private void registerLanguages() {
        register(TechnologyEntry.builder().id("TECH-JAVA").name("Java").category(TechnologyCategory.PROGRAMMING_LANGUAGE)
                .description("Statically-typed, object-oriented language with strong enterprise ecosystem")
                .strengths(List.of("Mature ecosystem", "Strong typing", "Excellent tooling", "JVM performance"))
                .weaknesses(List.of("Verbosity", "Memory consumption", "Slower startup"))
                .typicalUseCases(List.of("Enterprise applications", "Microservices", "Android development"))
                .prerequisites(List.of("JDK 21+", "Maven/Gradle"))
                .performanceCharacteristics("High throughput, good GC tuning options")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.HIGH)
                .licensing("GPL v2 (OpenJDK)").learningCurve(LearningCurve.MODERATE).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Windows", "Linux", "macOS"))
                .documentationUrl("https://docs.oracle.com/en/java/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.PROGRAMMING_LANGUAGE);

        register(TechnologyEntry.builder().id("TECH-KOTLIN").name("Kotlin").category(TechnologyCategory.PROGRAMMING_LANGUAGE)
                .description("Modern JVM language with concise syntax and null safety")
                .strengths(List.of("Null safety", "Concise syntax", "Coroutines", "100% Java interop"))
                .weaknesses(List.of("Smaller ecosystem than Java", "Compilation speed"))
                .typicalUseCases(List.of("Android development", "Server-side", "Multiplatform"))
                .prerequisites(List.of("JDK 17+", "Gradle/Maven"))
                .performanceCharacteristics("Comparable to Java on JVM")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.HIGH)
                .licensing("Apache 2.0").learningCurve(LearningCurve.EASY).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Windows", "Linux", "macOS", "Android"))
                .documentationUrl("https://kotlinlang.org/docs/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.PROGRAMMING_LANGUAGE);
    }

    private void registerFrameworks() {
        register(TechnologyEntry.builder().id("TECH-SPRING-BOOT").name("Spring Boot").category(TechnologyCategory.FRAMEWORK)
                .description("Production-ready Spring-based application framework with auto-configuration")
                .strengths(List.of("Auto-configuration", "Actuator", "Embedded servers", "Massive ecosystem"))
                .weaknesses(List.of("Startup time", "Memory footprint", "Complexity of Spring ecosystem"))
                .typicalUseCases(List.of("Microservices", "REST APIs", "Enterprise applications"))
                .prerequisites(List.of("Java 17+", "Maven/Gradle"))
                .performanceCharacteristics("Good throughput with proper tuning, GraalVM native support")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.HIGH)
                .licensing("Apache 2.0").learningCurve(LearningCurve.MODERATE).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Windows", "Linux", "macOS"))
                .documentationUrl("https://spring.io/projects/spring-boot").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.FRAMEWORK);

        register(TechnologyEntry.builder().id("TECH-QUARKUS").name("Quarkus").category(TechnologyCategory.FRAMEWORK)
                .description("Cloud-native Java framework optimized for GraalVM and Kubernetes")
                .strengths(List.of("Fast startup", "Low memory", "GraalVM native", "Kubernetes-first"))
                .weaknesses(List.of("Smaller community", "Fewer extensions"))
                .typicalUseCases(List.of("Serverless", "Containers", "Microservices"))
                .prerequisites(List.of("Java 17+", "Maven/Gradle"))
                .performanceCharacteristics("Excellent startup time, very low memory usage")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.HIGH)
                .licensing("Apache 2.0").learningCurve(LearningCurve.MODERATE).maturity(MaturityLevel.GROWING)
                .supportedPlatforms(List.of("Windows", "Linux", "macOS"))
                .documentationUrl("https://quarkus.io/guides/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.FRAMEWORK);
    }

    private void registerDatabases() {
        register(TechnologyEntry.builder().id("TECH-POSTGRESQL").name("PostgreSQL").category(TechnologyCategory.DATABASE)
                .description("Advanced open-source relational database with extensibility")
                .strengths(List.of("ACID compliance", "JSONB support", "Extensibility", "Standards compliance"))
                .weaknesses(List.of("Configuration complexity", "Replication setup"))
                .typicalUseCases(List.of("OLTP", "Geospatial data", "JSON document storage"))
                .prerequisites(List.of("Server infrastructure", "DBA knowledge"))
                .performanceCharacteristics("Excellent for complex queries, good write performance")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.HIGH)
                .licensing("PostgreSQL License").learningCurve(LearningCurve.MODERATE).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Windows", "Linux", "macOS"))
                .documentationUrl("https://www.postgresql.org/docs/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.DATABASE);

        register(TechnologyEntry.builder().id("TECH-MYSQL").name("MySQL").category(TechnologyCategory.DATABASE)
                .description("World's most popular open-source relational database")
                .strengths(List.of("Ease of use", "Performance", "Large community", "Replication"))
                .weaknesses(List.of("Limited JSON support", "Less feature-rich than PostgreSQL"))
                .typicalUseCases(List.of("Web applications", "CMS", "E-commerce"))
                .prerequisites(List.of("Server infrastructure"))
                .performanceCharacteristics("Fast reads, good replication performance")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.MEDIUM)
                .licensing("GPL v2").learningCurve(LearningCurve.EASY).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Windows", "Linux", "macOS"))
                .documentationUrl("https://dev.mysql.com/doc/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.DATABASE);

        register(TechnologyEntry.builder().id("TECH-MONGODB").name("MongoDB").category(TechnologyCategory.DATABASE)
                .description("Document-oriented NoSQL database for flexible data models")
                .strengths(List.of("Flexible schema", "Horizontal scaling", "Rich query language", "JSON native"))
                .weaknesses(List.of("No ACID across documents", "Memory usage", "Consistency trade-offs"))
                .typicalUseCases(List.of("Content management", "IoT", "Real-time analytics"))
                .prerequisites(List.of("Document modeling knowledge"))
                .performanceCharacteristics("Excellent for document reads, good horizontal scaling")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.MEDIUM).security(SecurityRating.MEDIUM)
                .licensing("SSPL").learningCurve(LearningCurve.MODERATE).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Windows", "Linux", "macOS"))
                .documentationUrl("https://www.mongodb.com/docs/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.DATABASE);

        register(TechnologyEntry.builder().id("TECH-REDIS").name("Redis").category(TechnologyCategory.DATABASE)
                .description("In-memory data structure store used as database, cache, and message broker")
                .strengths(List.of("Ultra-fast", "Data structures", "Pub/Sub", "Lua scripting"))
                .weaknesses(List.of("Memory limitations", "Persistence complexity"))
                .typicalUseCases(List.of("Caching", "Session storage", "Real-time analytics", "Queues"))
                .prerequisites(List.of("Memory planning"))
                .performanceCharacteristics("Sub-millisecond latency, high throughput")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.MEDIUM).security(SecurityRating.MEDIUM)
                .licensing("BSD 3-Clause").learningCurve(LearningCurve.EASY).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Windows", "Linux", "macOS"))
                .documentationUrl("https://redis.io/docs/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.DATABASE);
    }

    private void registerOrms() {
        register(TechnologyEntry.builder().id("TECH-HIBERNATE").name("Hibernate").category(TechnologyCategory.ORM)
                .description("Object-relational mapping framework for Java")
                .strengths(List.of("Mature", "JPA compliant", "Query optimization", "Caching"))
                .weaknesses(List.of("N+1 query problem", "Complexity", "Learning curve"))
                .typicalUseCases(List.of("Enterprise applications", "Complex domain models"))
                .prerequisites(List.of("JPA knowledge", "Database"))
                .performanceCharacteristics("Good with proper tuning, lazy loading optimization")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.HIGH)
                .licensing("LGPL v2.1").learningCurve(LearningCurve.STEEP).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Windows", "Linux", "macOS"))
                .documentationUrl("https://hibernate.org/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.ORM);

        register(TechnologyEntry.builder().id("TECH-FLYWAY").name("Flyway").category(TechnologyCategory.ORM)
                .description("Database migration tool supporting versioned and repeatable migrations")
                .strengths(List.of("Simple", "Version-controlled", "Multiple databases", "CI/CD friendly"))
                .weaknesses(List.of("Limited rollback", "No reverse engineering"))
                .typicalUseCases(List.of("Schema versioning", "Database CI/CD"))
                .prerequisites(List.of("SQL knowledge"))
                .performanceCharacteristics("Minimal overhead, runs once per migration")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.HIGH)
                .licensing("Apache 2.0").learningCurve(LearningCurve.EASY).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Windows", "Linux", "macOS"))
                .documentationUrl("https://flywaydb.org/documentation/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.ORM);
    }

    private void registerMessaging() {
        register(TechnologyEntry.builder().id("TECH-KAFKA").name("Apache Kafka").category(TechnologyCategory.MESSAGING)
                .description("Distributed event streaming platform for high-throughput data pipelines")
                .strengths(List.of("High throughput", "Durability", "Scalability", "Exactly-once semantics"))
                .weaknesses(List.of("Operational complexity", "Resource consumption"))
                .typicalUseCases(List.of("Event sourcing", "Log aggregation", "Stream processing"))
                .prerequisites(List.of("Cluster infrastructure", "ZooKeeper or KRaft"))
                .performanceCharacteristics("Millions of messages per second, persistent storage")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.MEDIUM).security(SecurityRating.HIGH)
                .licensing("Apache 2.0").learningCurve(LearningCurve.STEEP).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Linux", "macOS", "Docker"))
                .documentationUrl("https://kafka.apache.org/documentation/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.MESSAGING);

        register(TechnologyEntry.builder().id("TECH-RABBITMQ").name("RabbitMQ").category(TechnologyCategory.MESSAGING)
                .description("Open-source message broker implementing AMQP protocol")
                .strengths(List.of("Flexible routing", "Multiple protocols", "Management UI", "Clustering"))
                .weaknesses(List.of("Performance at scale", "Erlang dependency"))
                .typicalUseCases(List.of("Task queues", "RPC", "Decoupled services"))
                .prerequisites(List.of("Erlang/OTP"))
                .performanceCharacteristics("Tens of thousands messages per second")
                .scalability(ScalabilityRating.MEDIUM).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.HIGH)
                .licensing("MPL 2.0").learningCurve(LearningCurve.MODERATE).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Windows", "Linux", "macOS", "Docker"))
                .documentationUrl("https://www.rabbitmq.com/docs").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.MESSAGING);
    }

    private void registerCaching() {
        register(TechnologyEntry.builder().id("TECH-CAFFEINE").name("Caffeine").category(TechnologyCategory.CACHING)
                .description("High-performance Java caching library")
                .strengths(List.of("Near-optimal hit rate", "Async loading", "JCache support", "Statistics"))
                .weaknesses(List.of("In-memory only", "No distributed support"))
                .typicalUseCases(List.of("Application-level caching", "Local cache"))
                .prerequisites(List.of("Java 11+"))
                .performanceCharacteristics("Nanosecond-level operations")
                .scalability(ScalabilityRating.MEDIUM).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.HIGH)
                .licensing("Apache 2.0").learningCurve(LearningCurve.EASY).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Windows", "Linux", "macOS"))
                .documentationUrl("https://github.com/ben-manes/caffeine").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.CACHING);

        register(TechnologyEntry.builder().id("TECH-EHCACHE").name("Ehcache").category(TechnologyCategory.CACHING)
                .description("Robust, open-source Java cache with JCache (JSR-107) support")
                .strengths(List.of("JCache standard", "Tiered storage", "Distributed caching"))
                .weaknesses(List.of("Configuration complexity"))
                .typicalUseCases(List.of("Enterprise caching", "Distributed caching"))
                .prerequisites(List.of("Java 11+"))
                .performanceCharacteristics("Good performance with tiered storage")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.MEDIUM).security(SecurityRating.HIGH)
                .licensing("Apache 2.0").learningCurve(LearningCurve.MODERATE).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Windows", "Linux", "macOS"))
                .documentationUrl("https://www.ehcache.org/documentation/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.CACHING);
    }

    private void registerApiGateways() {
        register(TechnologyEntry.builder().id("TECH-SPRING-CLOUD-GATEWAY").name("Spring Cloud Gateway").category(TechnologyCategory.API_GATEWAY)
                .description("API Gateway built on Spring Boot and Project Reactor")
                .strengths(List.of("Reactive", "Spring ecosystem", "Rate limiting", "Load balancing"))
                .weaknesses(List.of("Spring dependency"))
                .typicalUseCases(List.of("Microservices gateway", "API routing"))
                .prerequisites(List.of("Spring Boot", "Reactor"))
                .performanceCharacteristics("High throughput with reactive model")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.HIGH)
                .licensing("Apache 2.0").learningCurve(LearningCurve.MODERATE).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Windows", "Linux", "macOS", "Docker"))
                .documentationUrl("https://spring.io/projects/spring-cloud-gateway").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.API_GATEWAY);

        register(TechnologyEntry.builder().id("TECH-NGINX").name("NGINX").category(TechnologyCategory.API_GATEWAY)
                .description("High-performance reverse proxy and load balancer")
                .strengths(List.of("Performance", "Load balancing", "SSL termination", "Caching"))
                .weaknesses(List.of("Configuration syntax", "Limited dynamic routing"))
                .typicalUseCases(List.of("Reverse proxy", "Load balancer", "Static content"))
                .prerequisites(List.of("Linux administration"))
                .performanceCharacteristics("Event-driven, handles millions of connections")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.MEDIUM).security(SecurityRating.HIGH)
                .licensing("BSD 2-Clause").learningCurve(LearningCurve.MODERATE).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Linux", "macOS", "Docker"))
                .documentationUrl("https://nginx.org/en/docs/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.API_GATEWAY);
    }

    private void registerAuthentication() {
        register(TechnologyEntry.builder().id("TECH-KEYCLOAK").name("Keycloak").category(TechnologyCategory.AUTHENTICATION)
                .description("Open-source identity and access management solution")
                .strengths(List.of("SSO", "OAuth2/OIDC", "User federation", "Admin console"))
                .weaknesses(List.of("Resource consumption", "Complexity"))
                .typicalUseCases(List.of("SSO", "Identity management", "API security"))
                .prerequisites(List.of("Java 11+ or Docker"))
                .performanceCharacteristics("Good performance, clustering support")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.HIGH)
                .licensing("Apache 2.0").learningCurve(LearningCurve.MODERATE).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Windows", "Linux", "macOS", "Docker"))
                .documentationUrl("https://www.keycloak.org/documentation").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.AUTHENTICATION);

        register(TechnologyEntry.builder().id("TECH-SPRING-SECURITY").name("Spring Security").category(TechnologyCategory.AUTHENTICATION)
                .description("Highly customizable authentication and access-control framework for Spring")
                .strengths(List.of("Customizable", "Comprehensive", "Well-documented", "Spring integration"))
                .weaknesses(List.of("Steep learning curve", "Configuration complexity"))
                .typicalUseCases(List.of("Web security", "OAuth2", "Method security"))
                .prerequisites(List.of("Spring Boot"))
                .performanceCharacteristics("Minimal overhead when properly configured")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.HIGH)
                .licensing("Apache 2.0").learningCurve(LearningCurve.STEEP).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Windows", "Linux", "macOS"))
                .documentationUrl("https://spring.io/projects/spring-security").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.AUTHENTICATION);
    }

    private void registerCloudProviders() {
        register(TechnologyEntry.builder().id("TECH-AWS").name("Amazon Web Services").category(TechnologyCategory.CLOUD_PROVIDER)
                .description("Comprehensive cloud computing platform with 200+ services")
                .strengths(List.of("Service breadth", "Global reach", "Enterprise support", "Marketplace"))
                .weaknesses(List.of("Cost complexity", "Vendor lock-in", "Learning curve"))
                .typicalUseCases(List.of("Any cloud workload", "Enterprise", "Startups"))
                .prerequisites(List.of("AWS account", "Cloud architecture knowledge"))
                .performanceCharacteristics("Highly scalable, globally distributed")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.MEDIUM).security(SecurityRating.HIGH)
                .licensing("Proprietary (pay-as-you-go)").learningCurve(LearningCurve.STEEP).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("All platforms via SDK"))
                .documentationUrl("https://docs.aws.amazon.com/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.CLOUD_PROVIDER);

        register(TechnologyEntry.builder().id("TECH-GCP").name("Google Cloud Platform").category(TechnologyCategory.CLOUD_PROVIDER)
                .description("Google's cloud computing services with strong data and AI focus")
                .strengths(List.of("Data analytics", "AI/ML", "Kubernetes native", "Networking"))
                .weaknesses(List.of("Fewer services than AWS", "Enterprise support"))
                .typicalUseCases(List.of("Data pipelines", "ML workloads", "Kubernetes"))
                .prerequisites(List.of("GCP account"))
                .performanceCharacteristics("Excellent global network, strong data services")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.MEDIUM).security(SecurityRating.HIGH)
                .licensing("Proprietary (pay-as-you-go)").learningCurve(LearningCurve.MODERATE).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("All platforms via SDK"))
                .documentationUrl("https://cloud.google.com/docs").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.CLOUD_PROVIDER);
    }

    private void registerContainerPlatforms() {
        register(TechnologyEntry.builder().id("TECH-DOCKER").name("Docker").category(TechnologyCategory.CONTAINER_PLATFORM)
                .description("Platform for developing, shipping, and running applications in containers")
                .strengths(List.of("Isolation", "Portability", "Reproducibility", "Ecosystem"))
                .weaknesses(List.of("Security concerns", "Resource overhead"))
                .typicalUseCases(List.of("Development environments", "Microservices", "CI/CD"))
                .prerequisites(List.of("Linux kernel or Docker Desktop"))
                .performanceCharacteristics("Near-native performance with proper configuration")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.MEDIUM)
                .licensing("Apache 2.0").learningCurve(LearningCurve.EASY).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Windows", "Linux", "macOS"))
                .documentationUrl("https://docs.docker.com/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.CONTAINER_PLATFORM);

        register(TechnologyEntry.builder().id("TECH-KUBERNETES").name("Kubernetes").category(TechnologyCategory.CONTAINER_PLATFORM)
                .description("Production-grade container orchestration platform")
                .strengths(List.of("Orchestration", "Auto-scaling", "Self-healing", "Service mesh"))
                .weaknesses(List.of("Complexity", "Resource overhead", "Learning curve"))
                .typicalUseCases(List.of("Production deployments", "Microservices", "Hybrid cloud"))
                .prerequisites(List.of("Docker", "Cluster infrastructure"))
                .performanceCharacteristics("Handles thousands of containers")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.MEDIUM).security(SecurityRating.HIGH)
                .licensing("Apache 2.0").learningCurve(LearningCurve.STEEP).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Linux", "Windows (nodes)"))
                .documentationUrl("https://kubernetes.io/docs/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.CONTAINER_PLATFORM);
    }

    private void registerMonitoring() {
        register(TechnologyEntry.builder().id("TECH-PROMETHEUS").name("Prometheus").category(TechnologyCategory.MONITORING)
                .description("Open-source monitoring and alerting toolkit with time-series database")
                .strengths(List.of("PromQL", "Pull model", "Service discovery", "Alertmanager"))
                .weaknesses(List.of("Long-term storage", "Single-node limitations"))
                .typicalUseCases(List.of("Infrastructure monitoring", "Application metrics"))
                .prerequisites(List.of("Prometheus server"))
                .performanceCharacteristics("Handles millions of time series")
                .scalability(ScalabilityRating.MEDIUM).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.MEDIUM)
                .licensing("Apache 2.0").learningCurve(LearningCurve.MODERATE).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Linux", "macOS", "Docker"))
                .documentationUrl("https://prometheus.io/docs/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.MONITORING);

        register(TechnologyEntry.builder().id("TECH-GRAFANA").name("Grafana").category(TechnologyCategory.MONITORING)
                .description("Open-source analytics and interactive visualization platform")
                .strengths(List.of("Dashboards", "Multiple data sources", "Alerting", "Plugins"))
                .weaknesses(List.of("Complex setup for HA"))
                .typicalUseCases(List.of("Dashboarding", "Observability", "Analytics"))
                .prerequisites(List.of("Data source (Prometheus, etc.)"))
                .performanceCharacteristics("Real-time visualization")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.HIGH)
                .licensing("AGPL v3").learningCurve(LearningCurve.EASY).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Windows", "Linux", "macOS", "Docker"))
                .documentationUrl("https://grafana.com/docs/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.MONITORING);
    }

    private void registerLogging() {
        register(TechnologyEntry.builder().id("TECH-ELK").name("Elastic Stack (ELK)").category(TechnologyCategory.LOGGING)
                .description("Elasticsearch, Logstash, Kibana stack for log management and analytics")
                .strengths(List.of("Full-text search", "Analytics", "Visualization", "Scalability"))
                .weaknesses(List.of("Resource intensive", "Complexity", "Licensing changes"))
                .typicalUseCases(List.of("Log management", "Security analytics", "APM"))
                .prerequisites(List.of("Elasticsearch cluster"))
                .performanceCharacteristics("Handles petabytes of data")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.MEDIUM).security(SecurityRating.HIGH)
                .licensing("Elastic License 2.0").learningCurve(LearningCurve.MODERATE).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Linux", "macOS", "Docker"))
                .documentationUrl("https://www.elastic.co/guide/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.LOGGING);

        register(TechnologyEntry.builder().id("TECH-LOKI").name("Grafana Loki").category(TechnologyCategory.LOGGING)
                .description("Horizontally scalable, multi-tenant log aggregation system")
                .strengths(List.of("Cost-effective", "Grafana integration", "Label-based indexing"))
                .weaknesses(List.of("No full-text indexing", "Limited query language"))
                .typicalUseCases(List.of("Log aggregation", "Kubernetes logging"))
                .prerequisites(List.of("Object storage"))
                .performanceCharacteristics("High throughput, low storage cost")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.MEDIUM)
                .licensing("AGPL v3").learningCurve(LearningCurve.EASY).maturity(MaturityLevel.GROWING)
                .supportedPlatforms(List.of("Linux", "macOS", "Docker"))
                .documentationUrl("https://grafana.com/docs/loki/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.LOGGING);
    }

    private void registerSearchEngines() {
        register(TechnologyEntry.builder().id("TECH-ELASTICSEARCH").name("Elasticsearch").category(TechnologyCategory.SEARCH_ENGINE)
                .description("Distributed search and analytics engine")
                .strengths(List.of("Full-text search", "Analytics", "REST API", "Scalability"))
                .weaknesses(List.of("Resource intensive", "Complexity"))
                .typicalUseCases(List.of("Search", "Analytics", "Logging"))
                .prerequisites(List.of("Java 17+"))
                .performanceCharacteristics("Sub-second search on billions of documents")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.MEDIUM).security(SecurityRating.HIGH)
                .licensing("Elastic License 2.0").learningCurve(LearningCurve.MODERATE).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Linux", "macOS", "Windows", "Docker"))
                .documentationUrl("https://www.elastic.co/guide/en/elasticsearch/reference/current/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.SEARCH_ENGINE);
    }

    private void registerBuildTools() {
        register(TechnologyEntry.builder().id("TECH-MAVEN").name("Apache Maven").category(TechnologyCategory.BUILD_TOOL)
                .description("Build automation and project management tool")
                .strengths(List.of("Convention over configuration", "Dependency management", "Plugin ecosystem"))
                .weaknesses(List.of("Verbose XML", "Slow builds", "Rigid lifecycle"))
                .typicalUseCases(List.of("Java project builds", "Dependency management"))
                .prerequisites(List.of("JDK"))
                .performanceCharacteristics("Incremental builds with plugins")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.HIGH)
                .licensing("Apache 2.0").learningCurve(LearningCurve.MODERATE).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Windows", "Linux", "macOS"))
                .documentationUrl("https://maven.apache.org/guides/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.BUILD_TOOL);

        register(TechnologyEntry.builder().id("TECH-GRADLE").name("Gradle").category(TechnologyCategory.BUILD_TOOL)
                .description("Flexible build automation tool with Groovy/Kotlin DSL")
                .strengths(List.of("Performance", "Flexibility", "Kotlin DSL", "Build caching"))
                .weaknesses(List.of("Complexity", "Groovy learning curve"))
                .typicalUseCases(List.of("Multi-module projects", "Android builds"))
                .prerequisites(List.of("JDK"))
                .performanceCharacteristics("Incremental, parallel, and cached builds")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.HIGH)
                .licensing("Apache 2.0").learningCurve(LearningCurve.MODERATE).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Windows", "Linux", "macOS"))
                .documentationUrl("https://docs.gradle.org/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.BUILD_TOOL);
    }

    private void registerTestingFrameworks() {
        register(TechnologyEntry.builder().id("TECH-JUNIT5").name("JUnit 5").category(TechnologyCategory.TESTING_FRAMEWORK)
                .description("De-facto standard testing framework for Java")
                .strengths(List.of("Annotations", "Parameterized tests", "Extensions", "Assertions"))
                .weaknesses(List.of("No built-in mocking"))
                .typicalUseCases(List.of("Unit testing", "Integration testing"))
                .prerequisites(List.of("Java 8+"))
                .performanceCharacteristics("Fast test execution")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.HIGH)
                .licensing("EPL 2.0").learningCurve(LearningCurve.EASY).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Windows", "Linux", "macOS"))
                .documentationUrl("https://junit.org/junit5/docs/current/user-guide/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.TESTING_FRAMEWORK);

        register(TechnologyEntry.builder().id("TECH-MOCKITO").name("Mockito").category(TechnologyCategory.TESTING_FRAMEWORK)
                .description("Mocking framework for unit tests")
                .strengths(List.of("Clean API", "BDD support", "Argument matchers", "Verification"))
                .weaknesses(List.of("Can encourage bad test design"))
                .typicalUseCases(List.of("Unit testing with mocks"))
                .prerequisites(List.of("Java 8+"))
                .performanceCharacteristics("Minimal overhead")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.HIGH)
                .licensing("MIT").learningCurve(LearningCurve.EASY).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Windows", "Linux", "macOS"))
                .documentationUrl("https://site.mockito.org/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.TESTING_FRAMEWORK);
    }

    private void registerFrontend() {
        register(TechnologyEntry.builder().id("TECH-REACT").name("React").category(TechnologyCategory.FRONTEND)
                .description("JavaScript library for building user interfaces")
                .strengths(List.of("Component model", "Virtual DOM", "Ecosystem", "Meta backing"))
                .weaknesses(List.of("Learning curve", "Boilerplate", "Rapid changes"))
                .typicalUseCases(List.of("Single-page applications", "Mobile apps"))
                .prerequisites(List.of("JavaScript/TypeScript", "Node.js"))
                .performanceCharacteristics("Efficient updates via virtual DOM")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.MEDIUM)
                .licensing("MIT").learningCurve(LearningCurve.MODERATE).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("All browsers", "React Native"))
                .documentationUrl("https://react.dev/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.FRONTEND);

        register(TechnologyEntry.builder().id("TECH-ANGULAR").name("Angular").category(TechnologyCategory.FRONTEND)
                .description("Platform for building mobile and desktop web applications")
                .strengths(List.of("TypeScript", "Dependency injection", "CLI", "Enterprise features"))
                .weaknesses(List.of("Verbosity", "Learning curve", "Bundle size"))
                .typicalUseCases(List.of("Enterprise applications", "Complex SPAs"))
                .prerequisites(List.of("TypeScript", "Node.js"))
                .performanceCharacteristics("Good performance with change detection")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.HIGH)
                .licensing("MIT").learningCurve(LearningCurve.STEEP).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("All browsers", "Mobile via Ionic"))
                .documentationUrl("https://angular.dev/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.FRONTEND);
    }

    private void registerCICD() {
        register(TechnologyEntry.builder().id("TECH-GITHUB-ACTIONS").name("GitHub Actions").category(TechnologyCategory.CI_CD)
                .description("CI/CD platform integrated with GitHub repositories")
                .strengths(List.of("GitHub integration", "Marketplace", "Matrix builds", "Free minutes"))
                .weaknesses(List.of("GitHub lock-in", "Debugging difficulty"))
                .typicalUseCases(List.of("CI/CD pipelines", "Automation"))
                .prerequisites(List.of("GitHub account"))
                .performanceCharacteristics("Fast startup, parallel jobs")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.HIGH).security(SecurityRating.HIGH)
                .licensing("Free for public repos").learningCurve(LearningCurve.EASY).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Linux", "macOS", "Windows"))
                .documentationUrl("https://docs.github.com/en/actions").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.CI_CD);

        register(TechnologyEntry.builder().id("TECH-JENKINS").name("Jenkins").category(TechnologyCategory.CI_CD)
                .description("Open-source automation server for building, testing, and deploying")
                .strengths(List.of("Extensible", "Plugin ecosystem", "Pipeline as code", "Self-hosted"))
                .weaknesses(List.of("UI aging", "Maintenance overhead", "Security"))
                .typicalUseCases(List.of("CI/CD pipelines", "Build automation"))
                .prerequisites(List.of("Java 17+", "Server"))
                .performanceCharacteristics("Scalable with agents")
                .scalability(ScalabilityRating.HIGH).maintainability(MaintainabilityRating.MEDIUM).security(SecurityRating.MEDIUM)
                .licensing("MIT").learningCurve(LearningCurve.MODERATE).maturity(MaturityLevel.MATURE)
                .supportedPlatforms(List.of("Windows", "Linux", "macOS", "Docker"))
                .documentationUrl("https://www.jenkins.io/doc/").knownIncompatibilities(List.of())
                .build(), TechnologyCategory.CI_CD);
    }
}
