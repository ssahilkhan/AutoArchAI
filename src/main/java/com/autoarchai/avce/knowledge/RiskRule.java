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
public class RiskRule {

    private String ruleId;
    private RiskCategory category;
    private String name;
    private String description;
    private FindingSeverity severity;
    private String mitigation;
}
