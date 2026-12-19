package com.autoarchai.avce.engine;

import com.autoarchai.avce.dto.TechnologyCompatibilityDto;
import com.autoarchai.avce.knowledge.ValidationKnowledgeBase;
import com.autoarchai.itre.entity.TechnologyRecommendation;
import com.autoarchai.itre.entity.enums.TechnologyCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class DefaultTechnologyValidatorTest {

    private ValidationKnowledgeBase knowledgeBase;
    private DefaultTechnologyValidator validator;

    @BeforeEach
    void setUp() {
        knowledgeBase = new ValidationKnowledgeBase();
        knowledgeBase.init();
        validator = new DefaultTechnologyValidator(knowledgeBase);
    }

    @Test
    void shouldReturnEmptyForNoRecommendations() {
        List<TechnologyCompatibilityDto> result = validator.validateTechnologies(List.of());
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldDetectIncompatibleMongoDbAndJpa() {
        TechnologyRecommendation mongoRec = createRecommendation("MongoDB", TechnologyCategory.DATABASE);
        TechnologyRecommendation jpaRec = createRecommendation("JPA/Hibernate", TechnologyCategory.FRAMEWORK);

        List<TechnologyCompatibilityDto> result = validator.validateTechnologies(List.of(mongoRec, jpaRec));

        assertFalse(result.isEmpty());
        boolean hasIncompatible = result.stream()
                .anyMatch(c -> !c.isCompatible());
        assertTrue(hasIncompatible);
    }

    @Test
    void shouldDetectCompatiblePostgresAndJpa() {
        TechnologyRecommendation pgRec = createRecommendation("PostgreSQL", TechnologyCategory.DATABASE);
        TechnologyRecommendation jpaRec = createRecommendation("JPA/Hibernate", TechnologyCategory.FRAMEWORK);

        List<TechnologyCompatibilityDto> result = validator.validateTechnologies(List.of(pgRec, jpaRec));

        assertFalse(result.isEmpty());
        boolean hasCompatible = result.stream()
                .anyMatch(TechnologyCompatibilityDto::isCompatible);
        assertTrue(hasCompatible);
    }

    @Test
    void shouldPerformPairwiseChecks() {
        TechnologyRecommendation rec1 = createRecommendation("PostgreSQL", TechnologyCategory.DATABASE);
        TechnologyRecommendation rec2 = createRecommendation("Redis", TechnologyCategory.CACHING);
        TechnologyRecommendation rec3 = createRecommendation("Kafka", TechnologyCategory.MESSAGING);

        List<TechnologyCompatibilityDto> result = validator.validateTechnologies(List.of(rec1, rec2, rec3));

        assertEquals(3, result.size());
    }

    private TechnologyRecommendation createRecommendation(String name, TechnologyCategory category) {
        return TechnologyRecommendation.builder()
                .id(UUID.randomUUID())
                .projectId(UUID.randomUUID())
                .modelId(UUID.randomUUID())
                .technologyName(name)
                .category(category)
                .reason("Test recommendation")
                .confidence(0.9)
                .build();
    }
}
