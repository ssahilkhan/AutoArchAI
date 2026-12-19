package com.autoarchai.avce.knowledge;

import com.autoarchai.avce.entity.CompliancePrinciple;
import com.autoarchai.avce.entity.FindingSeverity;
import com.autoarchai.avce.entity.RuleCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceRule {

    private String ruleId;
    private String name;
    private CompliancePrinciple principle;
    private FindingSeverity severity;
    private RuleCategory ruleCategory;
    private String description;
    private String detectionAlgorithm;
    private String recommendedFix;
    private List<String> references;
    private boolean enabled;
}
