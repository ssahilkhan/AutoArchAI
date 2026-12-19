package com.autoarchai.decision.knowledge;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class KnowledgeBaseTest {

    private KnowledgeBase knowledgeBase;

    @BeforeEach
    void setUp() {
        knowledgeBase = new KnowledgeBase();
        knowledgeBase.init();
    }

    @Test
    void shouldInitializeWithEntries() {
        assertTrue(knowledgeBase.getEntryCount() > 0);
    }

    @Test
    void shouldContainArchitecturePatterns() {
        assertNotNull(knowledgeBase.getEntry("ARCH-LAYERED"));
        assertNotNull(knowledgeBase.getEntry("ARCH-MICROSERVICES"));
        assertNotNull(knowledgeBase.getEntry("ARCH-EVENT-DRIVEN"));
        assertNotNull(knowledgeBase.getEntry("ARCH-HEXAGONAL"));
        assertNotNull(knowledgeBase.getEntry("ARCH-CQRS"));
        assertNotNull(knowledgeBase.getEntry("ARCH-DDD"));
    }

    @Test
    void shouldContainDesignPatterns() {
        assertNotNull(knowledgeBase.getEntry("DESIGN-SINGLETON"));
        assertNotNull(knowledgeBase.getEntry("DESIGN-FACTORY"));
    }

    @Test
    void shouldContainDatabasePatterns() {
        assertNotNull(knowledgeBase.getEntry("DB-RELATIONAL"));
        assertNotNull(knowledgeBase.getEntry("DB-DOCUMENT"));
        assertNotNull(knowledgeBase.getEntry("DB-KEYVALUE"));
        assertNotNull(knowledgeBase.getEntry("DB-GRAPH"));
        assertNotNull(knowledgeBase.getEntry("DB-INMEMORY"));
    }

    @Test
    void shouldContainMessagingPatterns() {
        assertNotNull(knowledgeBase.getEntry("MSG-P2P"));
        assertNotNull(knowledgeBase.getEntry("MSG-PUBSUB"));
    }

    @Test
    void shouldContainSecurityPatterns() {
        assertNotNull(knowledgeBase.getEntry("SEC-JWT"));
        assertNotNull(knowledgeBase.getEntry("SEC-OAUTH2"));
        assertNotNull(knowledgeBase.getEntry("SEC-RBAC"));
    }

    @Test
    void shouldContainCachingPatterns() {
        assertNotNull(knowledgeBase.getEntry("CACHE-LOCAL"));
        assertNotNull(knowledgeBase.getEntry("CACHE-DISTRIBUTED"));
    }

    @Test
    void shouldContainDeploymentPatterns() {
        assertNotNull(knowledgeBase.getEntry("DEPLOY-MONOLITH"));
        assertNotNull(knowledgeBase.getEntry("DEPLOY-MICROSERVICES"));
        assertNotNull(knowledgeBase.getEntry("DEPLOY-CONTAINER-ORCH"));
        assertNotNull(knowledgeBase.getEntry("DEPLOY-SERVERLESS"));
        assertNotNull(knowledgeBase.getEntry("DEPLOY-BLUE-GREEN"));
    }

    @Test
    void shouldReturnAllEntries() {
        var all = knowledgeBase.getAllEntries();
        assertFalse(all.isEmpty());
        assertEquals(knowledgeBase.getEntryCount(), all.size());
    }

    @Test
    void shouldSearchByName() {
        var results = knowledgeBase.searchByName("layered");
        assertFalse(results.isEmpty());
        assertTrue(results.stream().anyMatch(e -> e.id().equals("ARCH-LAYERED")));
    }

    @Test
    void shouldSearchByDescription() {
        var results = knowledgeBase.searchByName("microservices");
        assertFalse(results.isEmpty());
    }

    @Test
    void shouldReturnEmptyForUnknownEntry() {
        assertNull(knowledgeBase.getEntry("UNKNOWN-ID"));
    }

    @Test
    void shouldHaveAllRequiredFields() {
        KnowledgeEntry entry = knowledgeBase.getEntry("ARCH-LAYERED");
        assertNotNull(entry.id());
        assertNotNull(entry.name());
        assertNotNull(entry.description());
        assertNotNull(entry.advantages());
        assertNotNull(entry.disadvantages());
        assertNotNull(entry.recommendedUsage());
        assertNotNull(entry.avoidUsage());
        assertNotNull(entry.prerequisites());
        assertNotNull(entry.complexity());
        assertNotNull(entry.maintainability());
        assertNotNull(entry.scalability());
        assertNotNull(entry.reliability());
        assertNotNull(entry.security());
    }

    @Test
    void shouldAllowCustomRegistration() {
        KnowledgeEntry custom = KnowledgeEntry.builder()
                .id("CUSTOM-TEST")
                .name("Test Pattern")
                .description("A test pattern")
                .advantages("Test")
                .disadvantages("Test")
                .recommendedUsage("Test")
                .avoidUsage("Test")
                .prerequisites("Test")
                .complexity(KnowledgeEntry.Complexity.LOW)
                .maintainability(KnowledgeEntry.Maintainability.HIGH)
                .scalability(KnowledgeEntry.Scalability.MEDIUM)
                .reliability(KnowledgeEntry.Reliability.HIGH)
                .security(KnowledgeEntry.Security.MEDIUM)
                .build();
        knowledgeBase.register(custom);
        assertNotNull(knowledgeBase.getEntry("CUSTOM-TEST"));
    }
}
