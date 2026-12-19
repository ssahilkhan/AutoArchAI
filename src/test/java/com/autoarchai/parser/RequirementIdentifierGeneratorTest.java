package com.autoarchai.parser;

import com.autoarchai.entity.RequirementType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.autoarchai.entity.RequirementType.*;
import static org.assertj.core.api.Assertions.assertThat;

class RequirementIdentifierGeneratorTest {

    private RequirementIdentifierGenerator generator;

    @BeforeEach
    void setUp() {
        generator = new RequirementIdentifierGenerator();
    }

    @Test
    void generatesSequentialFunctionalIds() {
        List<ParserRequirement> reqs = List.of(
                createReq("FR test 1", FUNCTIONAL, 1, 10),
                createReq("FR test 2", FUNCTIONAL, 1, 20)
        );

        generator.generateIdentifiers(reqs);

        assertThat(reqs.get(0).requirementIdentifier()).isEqualTo("FR-001");
        assertThat(reqs.get(1).requirementIdentifier()).isEqualTo("FR-002");
    }

    @Test
    void generatesCorrectPrefixes() {
        assertThat(generator.getPrefix(FUNCTIONAL)).isEqualTo("FR");
        assertThat(generator.getPrefix(NON_FUNCTIONAL)).isEqualTo("NFR");
        assertThat(generator.getPrefix(BUSINESS_RULE)).isEqualTo("BR");
        assertThat(generator.getPrefix(CONSTRAINT)).isEqualTo("CON");
        assertThat(generator.getPrefix(INPUT)).isEqualTo("IN");
        assertThat(generator.getPrefix(OUTPUT)).isEqualTo("OUT");
        assertThat(generator.getPrefix(EXTERNAL_SYSTEM)).isEqualTo("EXT");
        assertThat(generator.getPrefix(GLOSSARY)).isEqualTo("GL");
        assertThat(generator.getPrefix(REFERENCE)).isEqualTo("REF");
        assertThat(generator.getPrefix(ASSUMPTION)).isEqualTo("ASM");
        assertThat(generator.getPrefix(UNKNOWN)).isEqualTo("REQ");
    }

    @Test
    void maintainsSeparateCounters() {
        List<ParserRequirement> reqs = List.of(
                createReq("FR1", FUNCTIONAL, 1, 10),
                createReq("NFR1", NON_FUNCTIONAL, 1, 20),
                createReq("FR2", FUNCTIONAL, 1, 30)
        );

        generator.generateIdentifiers(reqs);

        assertThat(reqs.get(0).requirementIdentifier()).isEqualTo("FR-001");
        assertThat(reqs.get(1).requirementIdentifier()).isEqualTo("NFR-001");
        assertThat(reqs.get(2).requirementIdentifier()).isEqualTo("FR-002");
    }

    @Test
    void sortsByPositionBeforeAssigning() {
        ParserRequirement first = createReq("First", FUNCTIONAL, 1, 10);
        ParserRequirement second = createReq("Second", FUNCTIONAL, 2, 10);
        List<ParserRequirement> reqs = new java.util.ArrayList<>(List.of(second, first));

        generator.generateIdentifiers(reqs);

        assertThat(first.requirementIdentifier()).isEqualTo("FR-001");
        assertThat(second.requirementIdentifier()).isEqualTo("FR-002");
    }

    private ParserRequirement createReq(String title, RequirementType type, int page, int line) {
        return new ParserRequirement(
                UUID.randomUUID(), null, null, title, title,
                page, line, type, 80.0, Map.of()
        );
    }
}
