package com.autoarchai.reasoning.repository;

import com.autoarchai.reasoning.entity.ObservationType;
import com.autoarchai.reasoning.entity.ReasoningObservation;
import com.autoarchai.reasoning.entity.ReasoningSession;
import com.autoarchai.reasoning.entity.ValidationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class ReasoningRepositoryTest {

    @Autowired
    private ReasoningSessionRepository sessionRepository;

    @Autowired
    private ReasoningObservationRepository observationRepository;

    private UUID documentId;
    private UUID projectId;

    @BeforeEach
    void setUp() {
        documentId = UUID.randomUUID();
        projectId = UUID.randomUUID();
    }

    @Test
    void shouldSaveAndFindSession() {
        ReasoningSession session = ReasoningSession.builder()
                .documentId(documentId)
                .projectId(projectId)
                .promptVersion("2.0.0")
                .aiProvider("mock")
                .processingTimeMs(100)
                .requirementsInputCount(5)
                .validationStatus(ValidationStatus.PASSED)
                .createdAt(LocalDateTime.now())
                .build();

        ReasoningSession saved = sessionRepository.save(session);
        assertNotNull(saved.getId());

        List<ReasoningSession> found = sessionRepository
                .findByDocumentIdAndProjectIdOrderByCreatedAtDesc(documentId, projectId);
        assertFalse(found.isEmpty());
        assertEquals(1, found.size());
    }

    @Test
    void shouldSaveAndFindObservations() {
        ReasoningSession session = ReasoningSession.builder()
                .documentId(documentId)
                .projectId(projectId)
                .promptVersion("2.0.0")
                .aiProvider("mock")
                .processingTimeMs(100)
                .requirementsInputCount(5)
                .validationStatus(ValidationStatus.PASSED)
                .createdAt(LocalDateTime.now())
                .build();
        session = sessionRepository.save(session);

        ReasoningObservation obs = ReasoningObservation.builder()
                .sessionId(session.getId())
                .observationType(ObservationType.AMBIGUOUS_REQUIREMENT)
                .title("Test observation")
                .description("Description")
                .reason("Reason")
                .evidence("Evidence")
                .supportingRequirementIds(new UUID[0])
                .confidence(0.85)
                .createdAt(LocalDateTime.now())
                .build();
        observationRepository.save(obs);

        List<ReasoningObservation> found = observationRepository
                .findBySessionIdOrderByCreatedAtAsc(session.getId());
        assertFalse(found.isEmpty());
        assertEquals(1, found.size());
        assertEquals("Test observation", found.getFirst().getTitle());
    }

    @Test
    void shouldCountObservations() {
        ReasoningSession session = ReasoningSession.builder()
                .documentId(documentId)
                .projectId(projectId)
                .promptVersion("2.0.0")
                .aiProvider("mock")
                .processingTimeMs(100)
                .requirementsInputCount(5)
                .validationStatus(ValidationStatus.PASSED)
                .createdAt(LocalDateTime.now())
                .build();
        session = sessionRepository.save(session);

        ReasoningObservation obs1 = ReasoningObservation.builder()
                .sessionId(session.getId())
                .observationType(ObservationType.AMBIGUOUS_REQUIREMENT)
                .title("Ambiguous 1").description("Desc").reason("Reason").evidence("Evidence")
                .supportingRequirementIds(new UUID[0]).confidence(0.8)
                .createdAt(LocalDateTime.now())
                .build();
        ReasoningObservation obs2 = ReasoningObservation.builder()
                .sessionId(session.getId())
                .observationType(ObservationType.MISSING_REQUIREMENT)
                .title("Missing 1").description("Desc").reason("Reason").evidence("Evidence")
                .supportingRequirementIds(new UUID[0]).confidence(0.9)
                .createdAt(LocalDateTime.now())
                .build();
        observationRepository.save(obs1);
        observationRepository.save(obs2);

        long count = observationRepository.countBySessionId(session.getId());
        assertEquals(2, count);
    }

    @Test
    void shouldFindObservationsByType() {
        ReasoningSession session = ReasoningSession.builder()
                .documentId(documentId)
                .projectId(projectId)
                .promptVersion("2.0.0")
                .aiProvider("mock")
                .processingTimeMs(100)
                .requirementsInputCount(5)
                .validationStatus(ValidationStatus.PASSED)
                .createdAt(LocalDateTime.now())
                .build();
        session = sessionRepository.save(session);

        ReasoningObservation obs = ReasoningObservation.builder()
                .sessionId(session.getId())
                .observationType(ObservationType.DUPLICATE_REQUIREMENT)
                .title("Duplicate").description("Desc").reason("Reason").evidence("Evidence")
                .supportingRequirementIds(new UUID[0]).confidence(0.9)
                .createdAt(LocalDateTime.now())
                .build();
        observationRepository.save(obs);

        List<ReasoningObservation> found = observationRepository
                .findBySessionIdAndObservationTypeOrderByCreatedAtAsc(
                        session.getId(), ObservationType.DUPLICATE_REQUIREMENT);
        assertFalse(found.isEmpty());
        assertEquals(1, found.size());
    }

}
