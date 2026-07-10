package com.autoarchai.parser;

import com.autoarchai.entity.RequirementType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.autoarchai.entity.RequirementType.*;
import static org.assertj.core.api.Assertions.assertThat;

class RequirementClassifierTest {

    private RequirementClassifier classifier;

    @BeforeEach
    void setUp() {
        classifier = new RequirementClassifier();
    }

    @Test
    void classifiesFunctionalWithShall() {
        RequirementType type = classifier.classify(
                "The system shall generate monthly reports.", null);
        assertThat(type).isEqualTo(FUNCTIONAL);
    }

    @Test
    void classifiesNonFunctionalWithShould() {
        RequirementType type = classifier.classify(
                "The system should respond within 2 seconds.", null);
        assertThat(type).isEqualTo(NON_FUNCTIONAL);
    }

    @Test
    void classifiesNonFunctionalWithQualityAttributeSection() {
        RequirementType type = classifier.classify(
                "The system shall handle 1000 concurrent users.",
                "Performance Requirements");
        assertThat(type).isEqualTo(NON_FUNCTIONAL);
    }

    @Test
    void classifiesConstraintWithMustNot() {
        RequirementType type = classifier.classify(
                "The system must not store plain text passwords.", null);
        assertThat(type).isEqualTo(CONSTRAINT);
    }

    @Test
    void classifiesBusinessRuleWithIfThen() {
        RequirementType type = classifier.classify(
                "If the payment fails, then the order must be cancelled.", null);
        assertThat(type).isEqualTo(BUSINESS_RULE);
    }

    @Test
    void classifiesOutputWithDisplay() {
        RequirementType type = classifier.classify(
                "The system shall display the transaction history.", null);
        assertThat(type).isEqualTo(FUNCTIONAL);
    }

    @Test
    void classifiesInputWithUserInput() {
        RequirementType type = classifier.classify(
                "The system shall allow users to input their credentials.", null);
        assertThat(type).isEqualTo(FUNCTIONAL);
    }

    @Test
    void classifiesExternalSystem() {
        RequirementType type = classifier.classify(
                "The system shall integrate with the external payment gateway.", null);
        assertThat(type).isEqualTo(EXTERNAL_SYSTEM);
    }

    @Test
    void classifiesGlossaryFromSectionTitle() {
        RequirementType type = classifier.classify(
                "API: Application Programming Interface", "Glossary");
        assertThat(type).isEqualTo(GLOSSARY);
    }

    @Test
    void classifiesReference() {
        RequirementType type = classifier.classify(
                "Performance requirements as defined in Section 3.2.", null);
        assertThat(type).isEqualTo(REFERENCE);
    }

    @Test
    void classifiesUnknownForPlainText() {
        RequirementType type = classifier.classify(
                "This document describes the system architecture.", null);
        assertThat(type).isEqualTo(UNKNOWN);
    }
}
