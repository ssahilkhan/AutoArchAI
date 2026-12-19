package com.autoarchai.parser;

import com.autoarchai.dto.RequirementSectionDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

@Component
public class SectionDetectionEngine {

    private static final Pattern NUMBERED_SECTION = Pattern.compile(
            "^(\\d+(?:\\.\\d+)*)\\.?\\s+(.+)$"
    );
    private static final Pattern ROMAN_SECTION = Pattern.compile(
            "^([IVXLCDM]+)\\.?\\s+(.+)$"
    );
    private static final Pattern APPENDIX_PATTERN = Pattern.compile(
            "^Appendix\\s+([A-Z]):?\\s*(.*)$", Pattern.CASE_INSENSITIVE
    );
    private static final int LINES_PER_PAGE = 50;

    public List<RequirementSectionDto> detectSections(String text) {
        List<RequirementSectionDto> sections = new ArrayList<>();
        String[] lines = text.split("\n", -1);
        RequirementSectionDto lastSection = null;

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;

            RequirementSectionDto section = parseSectionLine(line, i, sections, lastSection);
            if (section != null) {
                if (lastSection != null) {
                    int endPage = section.startPage() != null ? section.startPage() - 1 : null;
                    sections.set(sections.size() - 1, new RequirementSectionDto(
                            lastSection.id(), lastSection.documentId(),
                            lastSection.sectionNumber(), lastSection.sectionTitle(),
                            lastSection.sectionLevel(), lastSection.parentSectionId(),
                            lastSection.startPage(), endPage
                    ));
                }
                sections.add(section);
                lastSection = section;
            }
        }

        return sections;
    }

    RequirementSectionDto parseSectionLine(String line, int lineIndex,
                                            List<RequirementSectionDto> existingSections,
                                            RequirementSectionDto previousSection) {
        var matcher = NUMBERED_SECTION.matcher(line);
        if (matcher.matches()) {
            String number = matcher.group(1);
            String title = matcher.group(2).trim();
            int level = countLevels(number);
            UUID parentId = findParentId(existingSections, level);
            int page = lineIndex / LINES_PER_PAGE + 1;
            return new RequirementSectionDto(
                    UUID.nameUUIDFromBytes(("section-" + number + "-" + title).getBytes()),
                    null, number, title, level, parentId, page, null
            );
        }

        var romanMatcher = ROMAN_SECTION.matcher(line);
        if (romanMatcher.matches()) {
            String roman = romanMatcher.group(1);
            String title = romanMatcher.group(2).trim();
            UUID parentId = findParentId(existingSections, 1);
            return new RequirementSectionDto(
                    UUID.nameUUIDFromBytes(("section-roman-" + roman + "-" + title).getBytes()),
                    null, roman, title, 1, parentId,
                    lineIndex / LINES_PER_PAGE + 1, null
            );
        }

        var appendixMatcher = APPENDIX_PATTERN.matcher(line);
        if (appendixMatcher.matches()) {
            String letter = appendixMatcher.group(1);
            String title = appendixMatcher.group(2).isBlank() ? "Appendix " + letter : appendixMatcher.group(2).trim();
            return new RequirementSectionDto(
                    UUID.nameUUIDFromBytes(("section-appendix-" + letter).getBytes()),
                    null, "Appendix-" + letter, title, 1, null,
                    lineIndex / LINES_PER_PAGE + 1, null
            );
        }

        if (isAllCapsHeading(line, previousSection)) {
            return new RequirementSectionDto(
                    UUID.nameUUIDFromBytes(("section-heading-" + line.toLowerCase()).getBytes()),
                    null, String.valueOf(existingSections.size() + 1), line, 1, null,
                    lineIndex / LINES_PER_PAGE + 1, null
            );
        }

        return null;
    }

    private boolean isAllCapsHeading(String line, RequirementSectionDto previousSection) {
        if (line.length() < 3 || line.length() > 100) return false;
        if (!line.equals(line.toUpperCase())) return false;
        if (line.contains(" ") && line.split("\\s+").length > 5) return false;
        return true;
    }

    private int countLevels(String sectionNumber) {
        return sectionNumber.split("\\.").length;
    }

    static UUID findParentId(List<RequirementSectionDto> sections, int level) {
        for (int i = sections.size() - 1; i >= 0; i--) {
            if (sections.get(i).sectionLevel() < level) {
                return sections.get(i).id();
            }
        }
        return null;
    }
}
