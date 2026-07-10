package com.autoarchai.parser;

import com.autoarchai.dto.RequirementSectionDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SectionDetectionEngineTest {

    private SectionDetectionEngine engine;

    @BeforeEach
    void setUp() {
        engine = new SectionDetectionEngine();
    }

    @Test
    void detectsNumberedSections() {
        String text = """
                1. Introduction
                This is the introduction section.
                1.1 Purpose
                The purpose of this document.
                1.2 Scope
                The scope of this document.
                2. Architecture
                The architecture section.
                """;

        List<RequirementSectionDto> sections = engine.detectSections(text);

        assertThat(sections).hasSize(4);
        assertThat(sections.get(0).sectionNumber()).isEqualTo("1");
        assertThat(sections.get(0).sectionLevel()).isEqualTo(1);
        assertThat(sections.get(0).sectionTitle()).isEqualTo("Introduction");

        assertThat(sections.get(1).sectionNumber()).isEqualTo("1.1");
        assertThat(sections.get(1).sectionLevel()).isEqualTo(2);
        assertThat(sections.get(1).parentSectionId()).isEqualTo(sections.get(0).id());

        assertThat(sections.get(2).sectionNumber()).isEqualTo("1.2");
        assertThat(sections.get(2).sectionLevel()).isEqualTo(2);
        assertThat(sections.get(2).parentSectionId()).isEqualTo(sections.get(0).id());

        assertThat(sections.get(3).sectionNumber()).isEqualTo("2");
        assertThat(sections.get(3).sectionLevel()).isEqualTo(1);
    }

    @Test
    void detectsDeepNumberedSections() {
        String text = """
                3.4.5 Detailed Specification
                Detailed specification content.
                """;

        List<RequirementSectionDto> sections = engine.detectSections(text);

        assertThat(sections).hasSize(1);
        assertThat(sections.get(0).sectionNumber()).isEqualTo("3.4.5");
        assertThat(sections.get(0).sectionLevel()).isEqualTo(3);
        assertThat(sections.get(0).sectionTitle()).isEqualTo("Detailed Specification");
    }

    @Test
    void detectsRomanNumeralSections() {
        String text = """
                I. Overview
                Overview content.
                II. Background
                Background content.
                """;

        List<RequirementSectionDto> sections = engine.detectSections(text);

        assertThat(sections).hasSize(2);
        assertThat(sections.get(0).sectionNumber()).isEqualTo("I");
        assertThat(sections.get(0).sectionTitle()).isEqualTo("Overview");
        assertThat(sections.get(1).sectionNumber()).isEqualTo("II");
        assertThat(sections.get(1).sectionTitle()).isEqualTo("Background");
    }

    @Test
    void detectsAppendixSections() {
        String text = """
                Appendix A: Configuration
                Configuration details.
                Appendix B Error Codes
                Error code details.
                """;

        List<RequirementSectionDto> sections = engine.detectSections(text);

        assertThat(sections).hasSize(2);
        assertThat(sections.get(0).sectionNumber()).isEqualTo("Appendix-A");
        assertThat(sections.get(0).sectionTitle()).isEqualTo("Configuration");
        assertThat(sections.get(1).sectionNumber()).isEqualTo("Appendix-B");
    }

    @Test
    void handlesEmptyText() {
        List<RequirementSectionDto> sections = engine.detectSections("");
        assertThat(sections).isEmpty();
    }

    @Test
    void estimatesPageNumbers() {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < 60; i++) {
            text.append("Some content line\n");
        }
        text.append("3. New Section\n");

        List<RequirementSectionDto> sections = engine.detectSections(text.toString());

        assertThat(sections.get(0).startPage()).isEqualTo(2);
    }
}
