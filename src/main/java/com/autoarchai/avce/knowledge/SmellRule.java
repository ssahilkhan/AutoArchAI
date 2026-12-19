package com.autoarchai.avce.knowledge;

import com.autoarchai.avce.entity.FindingSeverity;
import com.autoarchai.avce.entity.SmellType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SmellRule {

    private String ruleId;
    private SmellType smellType;
    private String name;
    private String description;
    private FindingSeverity severity;
    private String detectionAlgorithm;
    private String recommendedFix;
    private List<String> references;
    private boolean enabled;
}
