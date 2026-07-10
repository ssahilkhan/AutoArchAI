package com.autoarchai.parser;

import com.autoarchai.entity.RequirementType;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class RequirementIdentifierGenerator {

    private static final Map<RequirementType, String> TYPE_PREFIXES = new HashMap<>();

    static {
        TYPE_PREFIXES.put(RequirementType.FUNCTIONAL, "FR");
        TYPE_PREFIXES.put(RequirementType.NON_FUNCTIONAL, "NFR");
        TYPE_PREFIXES.put(RequirementType.BUSINESS_RULE, "BR");
        TYPE_PREFIXES.put(RequirementType.CONSTRAINT, "CON");
        TYPE_PREFIXES.put(RequirementType.ASSUMPTION, "ASM");
        TYPE_PREFIXES.put(RequirementType.INPUT, "IN");
        TYPE_PREFIXES.put(RequirementType.OUTPUT, "OUT");
        TYPE_PREFIXES.put(RequirementType.EXTERNAL_SYSTEM, "EXT");
        TYPE_PREFIXES.put(RequirementType.GLOSSARY, "GL");
        TYPE_PREFIXES.put(RequirementType.REFERENCE, "REF");
        TYPE_PREFIXES.put(RequirementType.UNKNOWN, "REQ");
    }

    public Map<RequirementType, Integer> generateIdentifiers(
            List<ParserRequirement> requirements) {
        Map<RequirementType, Integer> counters = new HashMap<>();
        Map<RequirementType, Map<Integer, ParserRequirement>> typeOrdered = new HashMap<>();

        for (ParserRequirement req : requirements) {
            typeOrdered.computeIfAbsent(req.requirementType(), k -> new HashMap<>());
        }

        List<ParserRequirement> sorted = requirements.stream()
                .sorted((a, b) -> {
                    int cmp = Integer.compare(a.pageNumber(), b.pageNumber());
                    if (cmp == 0) return Integer.compare(a.lineNumber(), b.lineNumber());
                    return cmp;
                })
                .toList();

        for (ParserRequirement req : sorted) {
            int count = counters.getOrDefault(req.requirementType(), 0) + 1;
            counters.put(req.requirementType(), count);
            String prefix = TYPE_PREFIXES.getOrDefault(req.requirementType(), "REQ");
            String identifier = String.format("%s-%03d", prefix, count);
            req.setRequirementIdentifier(identifier);
        }

        return counters;
    }

    public String getPrefix(RequirementType type) {
        return TYPE_PREFIXES.getOrDefault(type, "REQ");
    }
}
