package com.autoarchai.avce.knowledge;

import com.autoarchai.avce.entity.CompliancePrinciple;
import com.autoarchai.avce.entity.FindingSeverity;
import com.autoarchai.avce.entity.RiskCategory;
import com.autoarchai.avce.entity.SmellType;
import com.autoarchai.avce.entity.ValidationCategory;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service("avceKnowledgeBase")
@Slf4j
public class ValidationKnowledgeBase {

    private final Map<String, ValidationRule> validationRules = new ConcurrentHashMap<>();
    private final Map<String, SmellRule> smellRules = new ConcurrentHashMap<>();
    private final Map<String, ComplianceRule> complianceRules = new ConcurrentHashMap<>();
    private final Map<String, TechnologyCompatibilityRule> compatibilityRules = new ConcurrentHashMap<>();
    private final Map<String, RiskRule> riskRules = new ConcurrentHashMap<>();

    private final ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());

    @PostConstruct
    public void init() {
        loadValidationRules();
        loadSmellRules();
        loadComplianceRules();
        loadCompatibilityRules();
        loadRiskRules();
        log.info("ValidationKnowledgeBase initialized: {} validation rules, {} smell rules, {} compliance rules, {} compatibility rules, {} risk rules",
                validationRules.size(), smellRules.size(), complianceRules.size(),
                compatibilityRules.size(), riskRules.size());
    }

    private void loadValidationRules() {
        try {
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources("classpath:rules/validation-rules.yml");
            if (resources.length > 0) {
                try (InputStream is = resources[0].getInputStream()) {
                    Map<String, Object> root = yamlMapper.readValue(is, Map.class);
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> rules = (List<Map<String, Object>>) root.get("rules");
                    if (rules != null) {
                        for (Map<String, Object> ruleMap : rules) {
                            ValidationRule rule = mapToValidationRule(ruleMap);
                            validationRules.put(rule.getRuleId(), rule);
                        }
                    }
                }
            }
        } catch (IOException e) {
            log.warn("Could not load validation-rules.yml, loading defaults", e);
        }
        if (validationRules.isEmpty()) {
            loadDefaultValidationRules();
        }
    }

    private void loadSmellRules() {
        loadDefaultSmellRules();
    }

    private void loadComplianceRules() {
        loadDefaultComplianceRules();
    }

    private void loadCompatibilityRules() {
        loadDefaultCompatibilityRules();
    }

    private void loadRiskRules() {
        loadDefaultRiskRules();
    }

    private ValidationRule mapToValidationRule(Map<String, Object> map) {
        return ValidationRule.builder()
                .ruleId((String) map.get("ruleId"))
                .name((String) map.get("name"))
                .category(ValidationCategory.valueOf((String) map.get("category")))
                .description((String) map.get("description"))
                .severity(FindingSeverity.valueOf((String) map.get("severity")))
                .rationale((String) map.get("rationale"))
                .detectionAlgorithm((String) map.get("detectionAlgorithm"))
                .recommendedFix((String) map.get("recommendedFix"))
                .references(map.containsKey("references") ? (List<String>) map.get("references") : List.of())
                .enabled(map.containsKey("enabled") ? (Boolean) map.get("enabled") : true)
                .build();
    }

    public List<ValidationRule> getValidationRules() {
        return Collections.unmodifiableList(new ArrayList<>(validationRules.values()));
    }

    public List<ValidationRule> getValidationRulesByCategory(ValidationCategory category) {
        return validationRules.values().stream()
                .filter(r -> r.getCategory() == category && r.isEnabled())
                .collect(Collectors.toList());
    }

    public List<SmellRule> getSmellRules() {
        return Collections.unmodifiableList(new ArrayList<>(smellRules.values()));
    }

    public List<SmellRule> getSmellRulesByType(SmellType type) {
        return smellRules.values().stream()
                .filter(r -> r.getSmellType() == type && r.isEnabled())
                .collect(Collectors.toList());
    }

    public List<ComplianceRule> getComplianceRules() {
        return Collections.unmodifiableList(new ArrayList<>(complianceRules.values()));
    }

    public List<ComplianceRule> getComplianceRulesByPrinciple(CompliancePrinciple principle) {
        return complianceRules.values().stream()
                .filter(r -> r.getPrinciple() == principle && r.isEnabled())
                .collect(Collectors.toList());
    }

    public List<TechnologyCompatibilityRule> getCompatibilityRules() {
        return Collections.unmodifiableList(new ArrayList<>(compatibilityRules.values()));
    }

    public List<RiskRule> getRiskRules() {
        return Collections.unmodifiableList(new ArrayList<>(riskRules.values()));
    }

    public List<RiskRule> getRiskRulesByCategory(RiskCategory category) {
        return riskRules.values().stream()
                .filter(r -> r.getCategory() == category)
                .collect(Collectors.toList());
    }

    public int getValidationRuleCount() {
        return validationRules.size();
    }

    public int getSmellRuleCount() {
        return smellRules.size();
    }

    public int getComplianceRuleCount() {
        return complianceRules.size();
    }

    public int getCompatibilityRuleCount() {
        return compatibilityRules.size();
    }

    public int getRiskRuleCount() {
        return riskRules.size();
    }

    private void loadDefaultValidationRules() {
        registerValidationRule(ValidationRule.builder()
                .ruleId("VAL-001").name("Layer Dependency Direction")
                .category(ValidationCategory.LAYERED_ARCHITECTURE).severity(FindingSeverity.ERROR)
                .description("Dependencies must flow inward. Outer layers may depend on inner layers, never the reverse.")
                .rationale("Violating dependency direction creates tight coupling and makes testing difficult.")
                .detectionAlgorithm("Check DEPENDS_ON relationships. Higher layers must not be depended upon by lower layers.")
                .recommendedFix("Refactor to use dependency inversion. Introduce interfaces for inner layer contracts.")
                .references(List.of("Robert C. Martin, Clean Architecture")).enabled(true).build());

        registerValidationRule(ValidationRule.builder()
                .ruleId("VAL-002").name("No Circular Dependencies")
                .category(ValidationCategory.CLEAN_ARCHITECTURE).severity(FindingSeverity.CRITICAL)
                .description("Architecture elements must not form circular dependency chains.")
                .rationale("Circular dependencies create compilation order issues, testing difficulties, and indicate confused boundaries.")
                .detectionAlgorithm("DFS cycle detection on dependency graph. Report all cycles found.")
                .recommendedFix("Break the cycle by introducing an interface, merging components, or inverting the dependency.")
                .references(List.of("Robert C. Martin, Clean Architecture", "Martin Fowler, Patterns of Enterprise Application Architecture"))
                .enabled(true).build());

        registerValidationRule(ValidationRule.builder()
                .ruleId("VAL-003").name("Controller Independence")
                .category(ValidationCategory.CLEAN_ARCHITECTURE).severity(FindingSeverity.ERROR)
                .description("Controllers must not directly access repositories or database entities.")
                .rationale("Controllers should delegate to services. Direct repository access violates separation of concerns.")
                .detectionAlgorithm("Check if CONTROLLER elements have DEPENDS_ON or CALLS relationships to REPOSITORY elements.")
                .recommendedFix("Introduce a service layer between controllers and repositories.")
                .references(List.of("Robert C. Martin, Clean Architecture")).enabled(true).build());

        registerValidationRule(ValidationRule.builder()
                .ruleId("VAL-004").name("Entity Independence")
                .category(ValidationCategory.CLEAN_ARCHITECTURE).severity(FindingSeverity.ERROR)
                .description("Domain entities must not depend on infrastructure or framework classes.")
                .rationale("Domain entities should be pure business objects independent of persistence or web concerns.")
                .detectionAlgorithm("Check if ENTITY elements have DEPENDS_ON relationships to EXTERNAL_SYSTEM or DATABASE elements.")
                .recommendedFix("Move infrastructure concerns to adapter classes. Keep entities as pure domain objects.")
                .references(List.of("Robert C. Martin, Clean Architecture")).enabled(true).build());

        registerValidationRule(ValidationRule.builder()
                .ruleId("VAL-005").name("Service Layer Exists")
                .category(ValidationCategory.LAYERED_ARCHITECTURE).severity(FindingSeverity.WARNING)
                .description("Every controller should have at least one corresponding service.")
                .rationale("Controllers without services indicate business logic may be misplaced in the presentation layer.")
                .detectionAlgorithm("For each CONTROLLER, check that at least one SERVICE depends on it or is called by it.")
                .recommendedFix("Extract business logic from controllers into dedicated service classes.")
                .references(List.of("Martin Fowler, Patterns of Enterprise Application Architecture")).enabled(true).build());

        registerValidationRule(ValidationRule.builder()
                .ruleId("VAL-006").name("API Boundary Definition")
                .category(ValidationCategory.HEXAGONAL_ARCHITECTURE).severity(FindingSeverity.WARNING)
                .description("Every bounded context must have clearly defined API boundaries (ports).")
                .rationale("Unclear boundaries lead to coupling between contexts and difficulty in independent deployment.")
                .detectionAlgorithm("Check that BOUNDED_CONTEXT elements have EXPOSES or INTERFACE relationships.")
                .recommendedFix("Define explicit API contracts (interfaces/ports) for each bounded context.")
                .references(List.of("Alistair Cockburn, Hexagonal Architecture")).enabled(true).build());

        registerValidationRule(ValidationRule.builder()
                .ruleId("VAL-007").name("Security Boundary Presence")
                .category(ValidationCategory.SECURITY).severity(FindingSeverity.WARNING)
                .description("System must have at least one security boundary defined.")
                .rationale("Without security boundaries, the attack surface is undefined and security cannot be validated.")
                .detectionAlgorithm("Check that at least one element has SECURITY_BOUNDARY type.")
                .recommendedFix("Add SECURITY_BOUNDARY elements to define authentication and authorization zones.")
                .references(List.of("OWASP Architecture Security Guidelines")).enabled(true).build());

        registerValidationRule(ValidationRule.builder()
                .ruleId("VAL-008").name("Database Access Through Repository")
                .category(ValidationCategory.CLEAN_ARCHITECTURE).severity(FindingSeverity.ERROR)
                .description("Only repository elements should have direct database access.")
                .rationale("Direct database access outside repositories creates scattered persistence logic.")
                .detectionAlgorithm("Check that only REPOSITORY elements have READS_FROM or WRITES_TO relationships to DATABASE.")
                .recommendedFix("Move all database access through repository interfaces.")
                .references(List.of("Eric Evans, Domain-Driven Design")).enabled(true).build());

        registerValidationRule(ValidationRule.builder()
                .ruleId("VAL-009").name("Service Count Adequacy")
                .category(ValidationCategory.MAINTAINABILITY).severity(FindingSeverity.INFO)
                .description("Every major module should have at least one service element.")
                .rationale("Services encapsulate business logic and provide testable units.")
                .detectionAlgorithm("For each MODULE, check that at least one SERVICE element exists within it.")
                .recommendedFix("Extract business logic into service classes for each module.")
                .references(List.of("Robert C. Martin, Clean Architecture")).enabled(true).build());

        registerValidationRule(ValidationRule.builder()
                .ruleId("VAL-010").name("Message Queue Usage for Async")
                .category(ValidationCategory.EVENT_DRIVEN).severity(FindingSeverity.INFO)
                .description("Asynchronous communication should use MESSAGE_QUEUE elements, not direct calls.")
                .rationale("Direct calls for async communication create tight coupling and synchronous bottlenecks.")
                .detectionAlgorithm("Check that PUBLISHES/SUBSCRIBES relationships involve MESSAGE_QUEUE elements.")
                .recommendedFix("Introduce message queue elements for asynchronous communication.")
                .references(List.of("Martin Fowler, Enterprise Integration Patterns")).enabled(true).build());

        registerValidationRule(ValidationRule.builder()
                .ruleId("VAL-011").name("Cache Layer Defined")
                .category(ValidationCategory.SCALABILITY).severity(FindingSeverity.INFO)
                .description("Performance-critical paths should have a defined cache layer.")
                .rationale("Without explicit cache elements, performance optimizations are ad-hoc and inconsistent.")
                .detectionAlgorithm("Check if at least one CACHE element exists in the architecture.")
                .recommendedFix("Add CACHE elements for frequently accessed data paths.")
                .references(List.of("Martin Fowler, Cache Strategies")).enabled(true).build());

        registerValidationRule(ValidationRule.builder()
                .ruleId("VAL-012").name("No God Components")
                .category(ValidationCategory.MAINTAINABILITY).severity(FindingSeverity.ERROR)
                .description("No single element should depend on more than 50% of other elements.")
                .rationale("God components create single points of failure and make changes risky.")
                .detectionAlgorithm("Count dependencies per element. Flag any element with dependencies > 50% of total elements.")
                .recommendedFix("Split the component into smaller, focused components with clear responsibilities.")
                .references(List.of("Robert C. Martin, Clean Architecture")).enabled(true).build());

        registerValidationRule(ValidationRule.builder()
                .ruleId("VAL-013").name("Technology Compatibility")
                .category(ValidationCategory.TECHNOLOGY_COMPATIBILITY).severity(FindingSeverity.ERROR)
                .description("Selected technologies must be compatible with each other and the architecture.")
                .rationale("Incompatible technology choices cause integration failures and technical debt.")
                .detectionAlgorithm("Cross-reference technology recommendations against compatibility matrix.")
                .recommendedFix("Replace incompatible technologies or introduce adapter layers.")
                .references(List.of("Software Architecture in Practice, Bass et al.")).enabled(true).build());

        registerValidationRule(ValidationRule.builder()
                .ruleId("VAL-014").name("Requirement Traceability")
                .category(ValidationCategory.REQUIREMENT_COVERAGE).severity(FindingSeverity.WARNING)
                .description("Every requirement must be traceable to at least one architecture element or decision.")
                .rationale("Uncovered requirements represent gaps in the architecture that may lead to missing functionality.")
                .detectionAlgorithm("Check that each requirement ID appears in sourceRequirementId or supportingRequirements of elements/decisions.")
                .recommendedFix("Add architecture elements or decisions to cover uncovered requirements.")
                .references(List.of("IEEE 29148, Systems and Software Engineering")).enabled(true).build());

        registerValidationRule(ValidationRule.builder()
                .ruleId("VAL-015").name("Event Decoupling")
                .category(ValidationCategory.EVENT_DRIVEN).severity(FindingSeverity.WARNING)
                .description("Event publishers must not directly depend on event consumers.")
                .rationale("Direct dependencies between publishers and consumers create coupling that defeats the purpose of event-driven architecture.")
                .detectionAlgorithm("Check that PUBLISHES relationships go to MESSAGE_QUEUE, not directly to SERVICE or COMPONENT.")
                .recommendedFix("Route events through a message queue or event bus to decouple publishers from consumers.")
                .references(List.of("Martin Fowler, Event-Driven Architecture")).enabled(true).build());

        log.info("Loaded {} default validation rules", validationRules.size());
    }

    private void loadDefaultSmellRules() {
        registerSmellRule(SmellRule.builder()
                .ruleId("SMELL-001").smellType(SmellType.GOD_COMPONENT)
                .name("God Component").severity(FindingSeverity.ERROR)
                .description("A component that knows too much or does too much. It has dependencies on many other components and handles multiple responsibilities.")
                .detectionAlgorithm("Component depends on > 50% of other elements OR has > 10 responsibilities")
                .recommendedFix("Split into smaller components, each with a single responsibility")
                .references(List.of("Refactoring, Martin Fowler")).enabled(true).build());

        registerSmellRule(SmellRule.builder()
                .ruleId("SMELL-002").smellType(SmellType.CIRCULAR_DEPENDENCY)
                .name("Circular Dependency").severity(FindingSeverity.CRITICAL)
                .description("Two or more components depend on each other directly or indirectly, forming a cycle.")
                .detectionAlgorithm("DFS cycle detection on the dependency graph")
                .recommendedFix("Break the cycle using dependency inversion, interface extraction, or component merging")
                .references(List.of("Object-Oriented Software Construction, Bertrand Meyer")).enabled(true).build());

        registerSmellRule(SmellRule.builder()
                .ruleId("SMELL-003").smellType(SmellType.LAYER_VIOLATION)
                .name("Layer Violation").severity(FindingSeverity.ERROR)
                .description("A component depends on a component in a higher (more outer) layer, violating the dependency rule.")
                .detectionAlgorithm("Map elements to layers. Check that dependencies only flow inward.")
                .recommendedFix("Introduce interfaces or move the dependency to the correct layer")
                .references(List.of("Clean Architecture, Robert C. Martin")).enabled(true).build());

        registerSmellRule(SmellRule.builder()
                .ruleId("SMELL-004").smellType(SmellType.ORPHAN_COMPONENT)
                .name("Orphan Component").severity(FindingSeverity.WARNING)
                .description("A component that has no incoming or outgoing relationships. It is isolated from the rest of the architecture.")
                .detectionAlgorithm("Element has zero incoming AND zero outgoing relationships (excluding CONTAINS)")
                .recommendedFix("Connect the component to the architecture or remove it if unused")
                .references(List.of("Software Architecture in Practice, Bass et al.")).enabled(true).build());

        registerSmellRule(SmellRule.builder()
                .ruleId("SMELL-005").smellType(SmellType.DUPLICATE_RESPONSIBILITY)
                .name("Duplicate Responsibility").severity(FindingSeverity.WARNING)
                .description("Multiple components perform the same function, leading to maintenance burden and inconsistency.")
                .detectionAlgorithm("Multiple components with same name pattern or same elementType with overlapping descriptions")
                .recommendedFix("Consolidate into a single component or define clear boundaries for shared responsibilities")
                .references(List.of("Refactoring, Martin Fowler")).enabled(true).build());

        registerSmellRule(SmellRule.builder()
                .ruleId("SMELL-006").smellType(SmellType.HIGH_COUPLING)
                .name("High Coupling").severity(FindingSeverity.WARNING)
                .description("A component has too many dependencies, making it difficult to change independently.")
                .detectionAlgorithm("Component has more than 7 outgoing DEPENDS_ON or CALLS relationships")
                .recommendedFix("Reduce dependencies through abstraction, facade pattern, or event-driven communication")
                .references(List.of("Object-Oriented Software Construction, Bertrand Meyer")).enabled(true).build());

        registerSmellRule(SmellRule.builder()
                .ruleId("SMELL-007").smellType(SmellType.LOW_COHESION)
                .name("Low Cohesion").severity(FindingSeverity.WARNING)
                .description("A component performs unrelated functions, indicating it handles multiple distinct responsibilities.")
                .detectionAlgorithm("Component interacts with elements from more than 3 different packages or modules")
                .recommendedFix("Split the component based on the distinct responsibilities")
                .references(List.of("Clean Architecture, Robert C. Martin")).enabled(true).build());

        registerSmellRule(SmellRule.builder()
                .ruleId("SMELL-008").smellType(SmellType.EXCESSIVE_DEPENDENCIES)
                .name("Excessive Dependencies").severity(FindingSeverity.WARNING)
                .description("A component has an unusually high number of dependencies compared to its peers.")
                .detectionAlgorithm("Component dependencies > 2x the average dependencies of similar components")
                .recommendedFix("Apply dependency injection, use facades, or restructure the component")
                .references(List.of("Patterns of Enterprise Application Architecture, Martin Fowler")).enabled(true).build());

        registerSmellRule(SmellRule.builder()
                .ruleId("SMELL-009").smellType(SmellType.MISSING_INTERFACE)
                .name("Missing Interface").severity(FindingSeverity.INFO)
                .description("A component is used by multiple other components but has no defined interface (port).")
                .detectionAlgorithm("Component has > 3 incoming DEPENDS_ON relationships but no INTERFACE element associated")
                .recommendedFix("Define an interface (port) for the component to formalize its contract")
                .references(List.of("Hexagonal Architecture, Alistair Cockburn")).enabled(true).build());

        registerSmellRule(SmellRule.builder()
                .ruleId("SMELL-010").smellType(SmellType.MISSING_BOUNDARY)
                .name("Missing Boundary").severity(FindingSeverity.INFO)
                .description("A bounded context has no explicitly defined boundary element.")
                .detectionAlgorithm("Module contains elements but has no BOUNDED_CONTEXT or SECURITY_BOUNDARY element")
                .recommendedFix("Add boundary elements to clearly define the context's scope and security perimeter")
                .references(List.of("Domain-Driven Design, Eric Evans")).enabled(true).build());

        registerSmellRule(SmellRule.builder()
                .ruleId("SMELL-011").smellType(SmellType.IMPROPER_DATABASE_ACCESS)
                .name("Improper Database Access").severity(FindingSeverity.ERROR)
                .description("Non-repository components access the database directly.")
                .detectionAlgorithm("ELEMENT or SERVICE types with READS_FROM or WRITES_TO relationships to DATABASE")
                .recommendedFix("Route all database access through repository components")
                .references(List.of("Domain-Driven Design, Eric Evans")).enabled(true).build());

        registerSmellRule(SmellRule.builder()
                .ruleId("SMELL-012").smellType(SmellType.SHARED_MUTABLE_STATE)
                .name("Shared Mutable State").severity(FindingSeverity.WARNING)
                .description("Multiple components directly access and modify the same data store without coordination.")
                .detectionAlgorithm("Multiple non-repository components have WRITES_TO relationships to the same DATABASE")
                .recommendedFix("Introduce a single repository or service to manage access to shared state")
                .references(List.of("Java Concurrency in Practice, Brian Goetz")).enabled(true).build());

        log.info("Loaded {} default smell rules", smellRules.size());
    }

    private void loadDefaultComplianceRules() {
        registerComplianceRule(ComplianceRule.builder()
                .ruleId("COMP-001").name("Single Responsibility Principle")
                .principle(CompliancePrinciple.SINGLE_RESPONSIBILITY)
                .description("Each class/module should have only one reason to change.")
                .detectionAlgorithm("Check that no element has more than 3 distinct responsibilities")
                .recommendedFix("Split multi-responsibility components into focused components")
                .references(List.of("Clean Architecture, Robert C. Martin")).enabled(true).build());

        registerComplianceRule(ComplianceRule.builder()
                .ruleId("COMP-002").name("Open/Closed Principle")
                .principle(CompliancePrinciple.OPEN_CLOSED)
                .description("Software entities should be open for extension but closed for modification.")
                .detectionAlgorithm("Check that new behaviors are added through extension, not modification of existing elements")
                .recommendedFix("Use polymorphism, strategy pattern, or plugin architecture for extensibility")
                .references(List.of("Object-Oriented Software Construction, Bertrand Meyer")).enabled(true).build());

        registerComplianceRule(ComplianceRule.builder()
                .ruleId("COMP-003").name("Dependency Inversion Principle")
                .principle(CompliancePrinciple.DEPENDENCY_INVERSION)
                .description("High-level modules should not depend on low-level modules. Both should depend on abstractions.")
                .detectionAlgorithm("Check that high-level elements (SERVICE, CONTROLLER) do not directly depend on low-level elements (REPOSITORY, DATABASE)")
                .recommendedFix("Introduce interfaces between high-level and low-level modules")
                .references(List.of("Clean Architecture, Robert C. Martin")).enabled(true).build());

        registerComplianceRule(ComplianceRule.builder()
                .ruleId("COMP-004").name("Interface Segregation Principle")
                .principle(CompliancePrinciple.INTERFACE_SEGREGATION)
                .description("Clients should not be forced to depend on interfaces they do not use.")
                .detectionAlgorithm("Check that interfaces are focused and small, not bloated with unused methods")
                .recommendedFix("Split large interfaces into smaller, role-specific interfaces")
                .references(List.of("Clean Architecture, Robert C. Martin")).enabled(true).build());

        registerComplianceRule(ComplianceRule.builder()
                .ruleId("COMP-005").name("Liskov Substitution Principle")
                .principle(CompliancePrinciple.LISKOV_SUBSTITUTION)
                .description("Subtypes must be substitutable for their base types without altering correctness.")
                .detectionAlgorithm("Check that IMPLEMENTS relationships connect compatible types")
                .recommendedFix("Ensure implementations fully honor the contract of their interfaces")
                .references(List.of("Object-Oriented Software Construction, Bertrand Meyer")).enabled(true).build());

        registerComplianceRule(ComplianceRule.builder()
                .ruleId("COMP-006").name("DRY Principle")
                .principle(CompliancePrinciple.DRY)
                .description("Every piece of knowledge must have a single, unambiguous representation.")
                .detectionAlgorithm("Check for duplicate component names, similar descriptions, or overlapping responsibilities")
                .recommendedFix("Extract shared logic into a common component or utility")
                .references(List.of("The Pragmatic Programmer, Hunt & Thomas")).enabled(true).build());

        registerComplianceRule(ComplianceRule.builder()
                .ruleId("COMP-007").name("KISS Principle")
                .principle(CompliancePrinciple.KISS)
                .description("Keep it simple, stupid. Avoid unnecessary complexity.")
                .detectionAlgorithm("Flag components with excessive dependencies or deeply nested relationships")
                .recommendedFix("Simplify component interactions and reduce unnecessary abstractions")
                .references(List.of("KISS Principle, Engineering Best Practices")).enabled(true).build());

        registerComplianceRule(ComplianceRule.builder()
                .ruleId("COMP-008").name("Separation of Concerns")
                .principle(CompliancePrinciple.SEPARATION_OF_CONCERNS)
                .description("Each component should address a separate concern.")
                .detectionAlgorithm("Check that components have focused responsibilities aligned with their type")
                .recommendedFix("Reorganize components so each addresses a single concern")
                .references(List.of("Edsger W. Dijkstra, On the Role of Scientific Thought")).enabled(true).build());

        registerComplianceRule(ComplianceRule.builder()
                .ruleId("COMP-009").name("Clean Architecture Layers")
                .principle(CompliancePrinciple.CLEAN_ARCHITECTURE)
                .description("Architecture must have clear layers: entities, use cases, interface adapters, frameworks.")
                .detectionAlgorithm("Check that the architecture contains elements from all four layers")
                .recommendedFix("Add missing layer elements to complete the clean architecture structure")
                .references(List.of("Clean Architecture, Robert C. Martin")).enabled(true).build());

        registerComplianceRule(ComplianceRule.builder()
                .ruleId("COMP-010").name("SOLID Overall Score")
                .principle(CompliancePrinciple.SOLID)
                .description("Overall compliance with all five SOLID principles.")
                .detectionAlgorithm("Aggregate scores from SRP, OCP, DIP, ISP, LSP compliance checks")
                .recommendedFix("Address individual SOLID violations to improve overall score")
                .references(List.of("Agile Software Development, Principles, Patterns, and Practices, Robert C. Martin"))
                .enabled(true).build());

        log.info("Loaded {} default compliance rules", complianceRules.size());
    }

    private void loadDefaultCompatibilityRules() {
        registerCompatibilityRule(TechnologyCompatibilityRule.builder()
                .ruleId("TCOMP-001").technologyA("PostgreSQL").technologyB("JPA/Hibernate")
                .compatible(true).severity(FindingSeverity.INFO)
                .description("PostgreSQL is fully compatible with JPA/Hibernate and supports all features.")
                .recommendation("Use Hibernate dialect for PostgreSQL for optimal performance.").build());

        registerCompatibilityRule(TechnologyCompatibilityRule.builder()
                .ruleId("TCOMP-002").technologyA("Redis").technologyB("Spring Cache")
                .compatible(true).severity(FindingSeverity.INFO)
                .description("Redis integrates seamlessly with Spring Cache abstraction.")
                .recommendation("Use spring-data-redis for cache implementation.").build());

        registerCompatibilityRule(TechnologyCompatibilityRule.builder()
                .ruleId("TCOMP-003").technologyA("MongoDB").technologyB("JPA/Hibernate")
                .compatible(false).severity(FindingSeverity.ERROR)
                .description("MongoDB is a document store and does not support JPA/Hibernate relational mappings natively.")
                .recommendation("Use Spring Data MongoDB instead of JPA for MongoDB.").build());

        registerCompatibilityRule(TechnologyCompatibilityRule.builder()
                .ruleId("TCOMP-004").technologyA("Kafka").technologyB("RabbitMQ")
                .compatible(false).severity(FindingSeverity.WARNING)
                .description("Using both Kafka and RabbitMQ for the same messaging purpose creates operational complexity.")
                .recommendation("Choose one messaging system based on your use case: Kafka for event streaming, RabbitMQ for task queues.").build());

        registerCompatibilityRule(TechnologyCompatibilityRule.builder()
                .ruleId("TCOMP-005").technologyA("Spring Security").technologyB("OAuth2")
                .compatible(true).severity(FindingSeverity.INFO)
                .description("Spring Security has native support for OAuth2 authorization.")
                .recommendation("Use spring-security-oauth2-client for OAuth2 integration.").build());

        registerCompatibilityRule(TechnologyCompatibilityRule.builder()
                .ruleId("TCOMP-006").technologyA("Docker").technologyB("Kubernetes")
                .compatible(true).severity(FindingSeverity.INFO)
                .description("Docker containers are the standard runtime for Kubernetes.")
                .recommendation("Use multi-stage Docker builds for optimized container images.").build());

        registerCompatibilityRule(TechnologyCompatibilityRule.builder()
                .ruleId("TCOMP-007").technologyA("H2").technologyB("Production")
                .compatible(false).severity(FindingSeverity.ERROR)
                .description("H2 is an in-memory database suitable only for testing, not production.")
                .recommendation("Use PostgreSQL or MySQL for production environments.").build());

        registerCompatibilityRule(TechnologyCompatibilityRule.builder()
                .ruleId("TCOMP-008").technologyA("MySQL").technologyB("JSONB")
                .compatible(false).severity(FindingSeverity.WARNING)
                .description("MySQL has limited JSON support compared to PostgreSQL JSONB. Advanced JSONB operations are not supported.")
                .recommendation("Use PostgreSQL for JSONB-heavy workloads, or use MySQL JSON type for basic operations.").build());

        registerCompatibilityRule(TechnologyCompatibilityRule.builder()
                .ruleId("TCOMP-009").technologyA("gRPC").technologyB("REST")
                .compatible(true).severity(FindingSeverity.INFO)
                .description("gRPC and REST can coexist in the same system for different use cases.")
                .recommendation("Use REST for public APIs and gRPC for internal service-to-service communication.").build());

        registerCompatibilityRule(TechnologyCompatibilityRule.builder()
                .ruleId("TCOMP-010").technologyA("Elasticsearch").technologyB("PostgreSQL")
                .compatible(true).severity(FindingSeverity.INFO)
                .description("Elasticsearch complements PostgreSQL for full-text search and analytics.")
                .recommendation("Use PostgreSQL for transactions and Elasticsearch for search/analytics.").build());

        log.info("Loaded {} default compatibility rules", compatibilityRules.size());
    }

    private void loadDefaultRiskRules() {
        registerRiskRule(RiskRule.builder()
                .ruleId("RISK-001").category(RiskCategory.PERFORMANCE)
                .name("No Caching Layer").severity(FindingSeverity.WARNING)
                .description("No cache element defined. System may face performance issues under high load.")
                .mitigation("Add a caching layer (Redis, Caffeine) for frequently accessed data").build());

        registerRiskRule(RiskRule.builder()
                .ruleId("RISK-002").category(RiskCategory.SCALABILITY)
                .name("Monolithic Architecture").severity(FindingSeverity.WARNING)
                .description("System uses monolithic architecture which may not scale horizontally.")
                .mitigation("Consider extracting high-load modules into independent services").build());

        registerRiskRule(RiskRule.builder()
                .ruleId("RISK-003").category(RiskCategory.SECURITY)
                .name("No Security Boundary").severity(FindingSeverity.ERROR)
                .description("No security boundary defined. Attack surface is undefined.")
                .mitigation("Define security boundaries with authentication and authorization zones").build());

        registerRiskRule(RiskRule.builder()
                .ruleId("RISK-004").category(RiskCategory.AVAILABILITY)
                .name("No Redundancy").severity(FindingSeverity.WARNING)
                .description("No redundancy or failover mechanisms detected.")
                .mitigation("Add redundant instances and health check mechanisms").build());

        registerRiskRule(RiskRule.builder()
                .ruleId("RISK-005").category(RiskCategory.MAINTAINABILITY)
                .name("High Coupling").severity(FindingSeverity.WARNING)
                .description("System components are tightly coupled, making maintenance difficult.")
                .mitigation("Reduce coupling through abstraction layers and dependency inversion").build());

        registerRiskRule(RiskRule.builder()
                .ruleId("RISK-006").category(RiskCategory.TECHNICAL_DEBT)
                .name("Missing Documentation").severity(FindingSeverity.INFO)
                .description("Architecture lacks documentation elements.")
                .mitigation("Add architecture decision records and component documentation").build());

        registerRiskRule(RiskRule.builder()
                .ruleId("RISK-007").category(RiskCategory.RELIABILITY)
                .name("No Circuit Breaker").severity(FindingSeverity.INFO)
                .description("No circuit breaker pattern detected for external system calls.")
                .mitigation("Implement circuit breaker pattern for external dependencies").build());

        registerRiskRule(RiskRule.builder()
                .ruleId("RISK-008").category(RiskCategory.COMPLIANCE)
                .name("No Audit Trail").severity(FindingSeverity.WARNING)
                .description("No event or logging mechanism detected for audit trail.")
                .mitigation("Add event sourcing or audit logging for compliance requirements").build());

        log.info("Loaded {} default risk rules", riskRules.size());
    }

    public void registerValidationRule(ValidationRule rule) {
        validationRules.put(rule.getRuleId(), rule);
    }

    public void registerSmellRule(SmellRule rule) {
        smellRules.put(rule.getRuleId(), rule);
    }

    public void registerComplianceRule(ComplianceRule rule) {
        complianceRules.put(rule.getRuleId(), rule);
    }

    public void registerCompatibilityRule(TechnologyCompatibilityRule rule) {
        compatibilityRules.put(rule.getRuleId(), rule);
    }

    public void registerRiskRule(RiskRule rule) {
        riskRules.put(rule.getRuleId(), rule);
    }
}
