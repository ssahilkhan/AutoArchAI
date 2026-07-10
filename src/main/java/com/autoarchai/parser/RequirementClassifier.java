package com.autoarchai.parser;

import com.autoarchai.entity.RequirementType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.regex.Pattern;

import static com.autoarchai.entity.RequirementType.*;

@Component
public class RequirementClassifier {

    private static final List<String> ACTION_VERBS = List.of(
            "create", "generate", "provide", "display", "send", "calculate",
            "process", "store", "retrieve", "update", "delete", "register",
            "search", "filter", "sort", "track", "record", "notify",
            "export", "import", "upload", "download", "submit", "select"
    );

    private static final List<String> QUALITY_ATTRIBUTES = List.of(
            "performance", "security", "reliability", "availability", "scalability",
            "maintainability", "usability", "portability", "efficiency", "integrity",
            "confidentiality", "response time", "throughput", "capacity", "latency"
    );

    private static final List<String> BUSINESS_INDICATORS = List.of(
            "if", "then", "when", "condition", "rule", "policy", "business",
            "provided that", "in the event", "unless"
    );

    private static final Pattern IF_THEN_PATTERN = Pattern.compile(
            "\\bif\\b.*\\bthen\\b", Pattern.CASE_INSENSITIVE
    );

    public RequirementType classify(String text, String sectionTitle) {
        String lower = text.toLowerCase();
        String sectionLower = sectionTitle != null ? sectionTitle.toLowerCase() : "";

        if (containsAny(lower, "must not", "shall not", "cannot", "prohibited", "not permitted")) {
            return CONSTRAINT;
        }

        if (IF_THEN_PATTERN.matcher(lower).find()) {
            return BUSINESS_RULE;
        }

        if (containsAny(lower, "external system", "third.arty", "interface with", "integrate with",
                "communicate with", "exchange data with")) {
            return EXTERNAL_SYSTEM;
        }

        if (containsAny(sectionLower, "performance", "security", "reliability", "scalability",
                "maintainability", "usability", "non.functional", "quality attribute")) {
            return NON_FUNCTIONAL;
        }

        if (containsAny(lower, "shall", "will", "the system", "the application", "the software")) {
            if (containsAnyList(lower, ACTION_VERBS)) {
                return FUNCTIONAL;
            }
        }

        if (containsAny(lower, "shall", "will")) {
            return FUNCTIONAL;
        }

        if (containsAny(lower, "display", "view", "preview", "show", "output", "produce",
                "generate", "send", "return", "render", "present")) {
            return OUTPUT;
        }

        if (containsAny(lower, "input", "provide", "enter", "submit", "upload", "import",
                "receive", "capture", "collect")) {
            return INPUT;
        }

        if (containsAny(lower, "should", "it is recommended", "preferably")) {
            return NON_FUNCTIONAL;
        }

        if (containsAny(lower, "must", "required to", "is required", "need to")) {
            return CONSTRAINT;
        }

        if (containsAny(lower, "must", "required")) {
            return CONSTRAINT;
        }

        if (containsAny(lower, "may", "option", "optionally")) {
            return ASSUMPTION;
        }

        if (containsAny(lower, "see section", "as defined in", "refer to", "per section",
                "described in", "specified in")) {
            return REFERENCE;
        }

        if (lower.startsWith("definition:") || lower.startsWith("term:") || lower.contains(" is defined as")) {
            return GLOSSARY;
        }

        if (containsAny(sectionLower, "glossary", "definition", "terms", "acronyms")) {
            return GLOSSARY;
        }

        if (containsAny(sectionLower, "business rule", "business logic", "rules")) {
            return BUSINESS_RULE;
        }

        return UNKNOWN;
    }

    private boolean containsAny(String text, String... words) {
        for (String word : words) {
            if (text.contains(word)) {
                return true;
            }
        }
        return false;
    }

    private boolean containsAnyList(String text, List<String> words) {
        for (String word : words) {
            if (text.contains(word)) {
                return true;
            }
        }
        return false;
    }
}
