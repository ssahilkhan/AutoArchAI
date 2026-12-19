package com.autoarchai.decision.knowledge;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record KnowledgeEntry(
        @Schema(description = "Unique identifier for the knowledge entry")
        String id,
        @Schema(description = "Name of the pattern or concept")
        String name,
        @Schema(description = "Detailed description")
        String description,
        @Schema(description = "Advantages of using this pattern")
        String advantages,
        @Schema(description = "Disadvantages of using this pattern")
        String disadvantages,
        @Schema(description = "When this pattern should be recommended")
        String recommendedUsage,
        @Schema(description = "When this pattern should be avoided")
        String avoidUsage,
        @Schema(description = "Prerequisites for implementing this pattern")
        String prerequisites,
        @Schema(description = "Implementation complexity: LOW, MEDIUM, HIGH")
        Complexity complexity,
        @Schema(description = "Ease of maintenance: LOW, MEDIUM, HIGH")
        Maintainability maintainability,
        @Schema(description = "Horizontal scaling capability: LOW, MEDIUM, HIGH")
        Scalability scalability,
        @Schema(description = "System reliability impact: LOW, MEDIUM, HIGH")
        Reliability reliability,
        @Schema(description = "Security posture: LOW, MEDIUM, HIGH")
        Security security) {

    public enum Complexity { LOW, MEDIUM, HIGH }
    public enum Maintainability { LOW, MEDIUM, HIGH }
    public enum Scalability { LOW, MEDIUM, HIGH }
    public enum Reliability { LOW, MEDIUM, HIGH }
    public enum Security { LOW, MEDIUM, HIGH }
}
