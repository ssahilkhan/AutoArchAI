package com.autoarchai.parser;

import com.autoarchai.entity.RequirementType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

import static com.autoarchai.entity.RequirementType.*;

@Component
public class RequirementKeywordDictionary {

    private final Map<String, List<RequirementType>> indicators;

    public RequirementKeywordDictionary() {
        this.indicators = Map.ofEntries(
                Map.entry("shall", List.of(FUNCTIONAL, NON_FUNCTIONAL)),
                Map.entry("must", List.of(CONSTRAINT, FUNCTIONAL)),
                Map.entry("should", List.of(NON_FUNCTIONAL)),
                Map.entry("may", List.of(ASSUMPTION)),
                Map.entry("will", List.of(FUNCTIONAL)),
                Map.entry("required", List.of(CONSTRAINT, FUNCTIONAL)),
                Map.entry("optional", List.of(ASSUMPTION)),
                Map.entry("support", List.of(FUNCTIONAL)),
                Map.entry("allow", List.of(FUNCTIONAL, NON_FUNCTIONAL)),
                Map.entry("permit", List.of(FUNCTIONAL)),
                Map.entry("identify", List.of(FUNCTIONAL)),
                Map.entry("maintain", List.of(NON_FUNCTIONAL)),
                Map.entry("display", List.of(OUTPUT)),
                Map.entry("generate", List.of(OUTPUT, FUNCTIONAL)),
                Map.entry("calculate", List.of(FUNCTIONAL)),
                Map.entry("notify", List.of(OUTPUT, FUNCTIONAL)),
                Map.entry("authenticate", List.of(FUNCTIONAL, CONSTRAINT)),
                Map.entry("authorize", List.of(FUNCTIONAL, CONSTRAINT)),
                Map.entry("provide", List.of(FUNCTIONAL, INPUT)),
                Map.entry("input", List.of(INPUT)),
                Map.entry("output", List.of(OUTPUT)),
                Map.entry("produce", List.of(OUTPUT)),
                Map.entry("submit", List.of(INPUT)),
                Map.entry("upload", List.of(INPUT)),
                Map.entry("import", List.of(INPUT)),
                Map.entry("export", List.of(OUTPUT)),
                Map.entry("send", List.of(OUTPUT)),
                Map.entry("receive", List.of(INPUT)),
                Map.entry("filter", List.of(FUNCTIONAL)),
                Map.entry("search", List.of(FUNCTIONAL)),
                Map.entry("sort", List.of(FUNCTIONAL)),
                Map.entry("validate", List.of(FUNCTIONAL, CONSTRAINT)),
                Map.entry("verify", List.of(FUNCTIONAL, CONSTRAINT)),
                Map.entry("log", List.of(NON_FUNCTIONAL)),
                Map.entry("audit", List.of(NON_FUNCTIONAL, CONSTRAINT)),
                Map.entry("backup", List.of(NON_FUNCTIONAL)),
                Map.entry("recover", List.of(NON_FUNCTIONAL)),
                Map.entry("encrypt", List.of(CONSTRAINT)),
                Map.entry("decrypt", List.of(FUNCTIONAL)),
                Map.entry("configure", List.of(FUNCTIONAL, NON_FUNCTIONAL)),
                Map.entry("deploy", List.of(NON_FUNCTIONAL)),
                Map.entry("monitor", List.of(NON_FUNCTIONAL)),
                Map.entry("track", List.of(FUNCTIONAL)),
                Map.entry("record", List.of(FUNCTIONAL)),
                Map.entry("store", List.of(FUNCTIONAL)),
                Map.entry("retrieve", List.of(FUNCTIONAL)),
                Map.entry("update", List.of(FUNCTIONAL)),
                Map.entry("delete", List.of(FUNCTIONAL)),
                Map.entry("register", List.of(FUNCTIONAL, INPUT)),
                Map.entry("select", List.of(FUNCTIONAL, INPUT)),
                Map.entry("view", List.of(OUTPUT)),
                Map.entry("preview", List.of(OUTPUT))
        );
    }

    public Map<String, List<RequirementType>> getIndicators() {
        return indicators;
    }

    public List<RequirementType> getTypesForKeyword(String keyword) {
        return indicators.getOrDefault(keyword, List.of());
    }

    public boolean isRequirementIndicator(String word) {
        return indicators.containsKey(word);
    }
}
