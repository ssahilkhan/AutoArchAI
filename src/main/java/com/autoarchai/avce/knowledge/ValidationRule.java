package com.autoarchai.avce.knowledge;

import com.autoarchai.avce.entity.FindingSeverity;
import com.autoarchai.avce.entity.ValidationCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationRule {

    private String ruleId;
    private String name;
    private ValidationCategory category;
    private String description;
    private FindingSeverity severity;
    private String rationale;
    private String detectionAlgorithm;
    private String recommendedFix;
    private List<String> references;
    private boolean enabled;

    public boolean appliesTo(String elementType) {
        return true;
    }
}
