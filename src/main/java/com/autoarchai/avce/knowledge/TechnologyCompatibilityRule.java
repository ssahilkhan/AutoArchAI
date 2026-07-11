package com.autoarchai.avce.knowledge;

import com.autoarchai.avce.entity.FindingSeverity;
import com.autoarchai.avce.entity.RiskCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TechnologyCompatibilityRule {

    private String ruleId;
    private String technologyA;
    private String technologyB;
    private boolean compatible;
    private FindingSeverity severity;
    private String description;
    private String recommendation;
}
