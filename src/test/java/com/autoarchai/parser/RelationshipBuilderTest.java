package com.autoarchai.parser;

import com.autoarchai.entity.RequirementType;
import com.autoarchai.parser.RelationshipBuilder.RawRelationship;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RelationshipBuilderTest {

    private RelationshipBuilder builder;

    @BeforeEach
    void setUp() {
        builder = new RelationshipBuilder();
    }

    @Test
    void detectsUsesRelationship() {
        var dataReq = createReq("The system shall store transaction data.");
        var reportReq = createReq("The system shall generate reports using transaction data.");

        List<RawRelationship> relationships = builder.buildRelationships(List.of(dataReq, reportReq));

        assertThat(relationships).isNotEmpty();
    }

    @Test
    void detectsRelatedToFromSharedKeywords() {
        var authReq = createReq("The system shall authenticate users using JWT tokens.");
        var loginReq = createReq("The login page shall accept user credentials and generate JWT tokens.");

        List<RawRelationship> relationships = builder.buildRelationships(List.of(authReq, loginReq));

        assertThat(relationships).isNotEmpty();
    }

    @Test
    void noSelfRelationships() {
        var req = createReq("The system shall authenticate using JWT tokens.");

        List<RawRelationship> relationships = builder.buildRelationships(List.of(req));

        long selfRelationships = relationships.stream()
                .filter(r -> r.sourceId().equals(r.targetId()))
                .count();
        assertThat(selfRelationships).isZero();
    }

    private ParserRequirement createReq(String text) {
        return new ParserRequirement(
                UUID.randomUUID(), null, null, text, text,
                1, 10, RequirementType.FUNCTIONAL, 80.0, Map.of()
        );
    }
}
