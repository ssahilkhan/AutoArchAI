package com.autoarchai.aqie.engine;

import com.autoarchai.aqie.dto.*;
import com.autoarchai.aqie.entity.QualityDimension;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Slf4j
public class DefaultReportGenerator implements ReportGenerator {

    private final ObjectMapper jsonMapper = new ObjectMapper();
    private final ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public String generateJson(QualityEvaluationDto evaluation) {
        try {
            return jsonMapper.writerWithDefaultPrettyPrinter().writeValueAsString(evaluation);
        } catch (Exception e) {
            log.error("Failed to generate JSON report", e);
            return "{\"error\": \"Failed to generate JSON report\"}";
        }
    }

    @Override
    public String generateYaml(QualityEvaluationDto evaluation) {
        try {
            return yamlMapper.writerWithDefaultPrettyPrinter().writeValueAsString(evaluation);
        } catch (Exception e) {
            log.error("Failed to generate YAML report", e);
            return "error: Failed to generate YAML report";
        }
    }

    @Override
    public String generateMarkdown(QualityEvaluationDto evaluation) {
        StringBuilder sb = new StringBuilder();
        sb.append("# Architecture Quality Intelligence Report\n\n");

        sb.append("## Executive Summary\n\n");
        sb.append("| Metric | Value |\n|--------|-------|\n");
        sb.append("| Project ID | ").append(evaluation.projectId()).append(" |\n");
        sb.append("| Evaluation ID | ").append(evaluation.id()).append(" |\n");
        sb.append("| Status | ").append(evaluation.evaluationStatus()).append(" |\n");
        sb.append("| Overall Quality Score | ").append(String.format("%.1f", evaluation.overallQualityScore())).append("/100 |\n");
        sb.append("| Dimensions Evaluated | ").append(evaluation.totalDimensionsEvaluated()).append(" |\n");
        sb.append("| Recommendations | ").append(evaluation.totalRecommendations()).append(" |\n");
        sb.append("| Technical Debt Items | ").append(evaluation.totalDebtItems()).append(" |\n");
        sb.append("| Execution Time | ").append(evaluation.executionTimeMs()).append("ms |\n\n");

        if (evaluation.dimensionScores() != null && !evaluation.dimensionScores().isEmpty()) {
            sb.append("## Quality Scores\n\n");
            sb.append("| Dimension | Raw Score | Weighted Score | Weight | Confidence |\n");
            sb.append("|-----------|-----------|----------------|--------|------------|\n");
            for (QualityDimensionScoreDto ds : evaluation.dimensionScores()) {
                sb.append("| ").append(ds.dimension()).append(" | ");
                sb.append(String.format("%.1f", ds.rawScore())).append(" | ");
                sb.append(String.format("%.1f", ds.weightedScore())).append(" | ");
                sb.append(String.format("%.2f", ds.weight())).append(" | ");
                sb.append(String.format("%.0f%%", ds.confidence() * 100)).append(" |\n");
            }
            sb.append("\n");
        }

        if (evaluation.recommendations() != null && !evaluation.recommendations().isEmpty()) {
            sb.append("## Recommendations\n\n");
            int recNum = 1;
            for (QualityRecommendationDto rec : evaluation.recommendations()) {
                sb.append("### ").append(recNum++).append(". ").append(rec.title()).append("\n\n");
                sb.append("- **Priority**: ").append(rec.priority()).append("\n");
                sb.append("- **Expected Improvement**: ").append(String.format("%.1f%%", rec.expectedImprovement())).append("\n");
                sb.append("- **Description**: ").append(rec.description()).append("\n");
                sb.append("- **Reason**: ").append(rec.reason()).append("\n");
                if (rec.affectedDimensions() != null) {
                    sb.append("- **Affected Dimensions**: ").append(String.join(", ",
                            rec.affectedDimensions().stream().map(QualityDimension::name).collect(Collectors.toList()))).append("\n");
                }
                if (rec.supportingEvidence() != null) {
                    sb.append("- **Evidence**: ").append(rec.supportingEvidence()).append("\n");
                }
                sb.append("\n");
            }
        }

        if (evaluation.debtItems() != null && !evaluation.debtItems().isEmpty()) {
            sb.append("## Technical Debt\n\n");
            sb.append("| Category | Title | Severity | Impact | Effort (hrs) | Priority |\n");
            sb.append("|----------|-------|----------|--------|--------------|----------|\n");
            for (TechnicalDebtItemDto debt : evaluation.debtItems()) {
                sb.append("| ").append(debt.debtCategory()).append(" | ");
                sb.append(debt.title()).append(" | ");
                sb.append(debt.severity()).append(" | ");
                sb.append(String.format("%.1f", debt.impact())).append(" | ");
                sb.append(String.format("%.1f", debt.estimatedEffortHours())).append(" | ");
                sb.append(debt.priority()).append(" |\n");
            }
            sb.append("\n");
        }

        return sb.toString();
    }

    @Override
    public String generateHtml(QualityEvaluationDto evaluation) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><head><title>AQIE Report</title>");
        sb.append("<style>");
        sb.append("body{font-family:sans-serif;margin:20px;background:#fafafa}");
        sb.append("table{border-collapse:collapse;width:100%;margin:10px 0}");
        sb.append("th,td{border:1px solid #ddd;padding:8px;text-align:left}");
        sb.append("th{background:#f4f4f4}");
        sb.append(".critical{color:#d32f2f;font-weight:bold}");
        sb.append(".high{color:#e64a19}");
        sb.append(".medium{color:#f9a825}");
        sb.append(".low{color:#1976d2}");
        sb.append(".score-good{color:#388e3c;font-weight:bold}");
        sb.append(".score-warn{color:#f9a825;font-weight:bold}");
        sb.append(".score-bad{color:#d32f2f;font-weight:bold}");
        sb.append("h1{color:#333}h2{color:#555}");
        sb.append("</style></head><body>");

        sb.append("<h1>Architecture Quality Intelligence Report</h1>");

        sb.append("<h2>Executive Summary</h2>");
        sb.append("<table><tr><th>Metric</th><th>Value</th></tr>");
        sb.append("<tr><td>Project ID</td><td>").append(evaluation.projectId()).append("</td></tr>");
        sb.append("<tr><td>Evaluation ID</td><td>").append(evaluation.id()).append("</td></tr>");
        sb.append("<tr><td>Status</td><td>").append(evaluation.evaluationStatus()).append("</td></tr>");
        sb.append("<tr><td>Overall Quality Score</td><td class=\"").append(scoreClass(evaluation.overallQualityScore())).append("\">");
        sb.append(String.format("%.1f", evaluation.overallQualityScore())).append("/100</td></tr>");
        sb.append("<tr><td>Dimensions Evaluated</td><td>").append(evaluation.totalDimensionsEvaluated()).append("</td></tr>");
        sb.append("<tr><td>Recommendations</td><td>").append(evaluation.totalRecommendations()).append("</td></tr>");
        sb.append("<tr><td>Technical Debt Items</td><td>").append(evaluation.totalDebtItems()).append("</td></tr>");
        sb.append("<tr><td>Execution Time</td><td>").append(evaluation.executionTimeMs()).append("ms</td></tr>");
        sb.append("</table>");

        if (evaluation.dimensionScores() != null && !evaluation.dimensionScores().isEmpty()) {
            sb.append("<h2>Quality Scores</h2>");
            sb.append("<table><tr><th>Dimension</th><th>Raw Score</th><th>Weighted Score</th><th>Weight</th><th>Confidence</th></tr>");
            for (QualityDimensionScoreDto ds : evaluation.dimensionScores()) {
                sb.append("<tr><td>").append(ds.dimension()).append("</td>");
                sb.append("<td class=\"").append(scoreClass(ds.rawScore())).append("\">").append(String.format("%.1f", ds.rawScore())).append("</td>");
                sb.append("<td>").append(String.format("%.1f", ds.weightedScore())).append("</td>");
                sb.append("<td>").append(String.format("%.2f", ds.weight())).append("</td>");
                sb.append("<td>").append(String.format("%.0f%%", ds.confidence() * 100)).append("</td></tr>");
            }
            sb.append("</table>");
        }

        if (evaluation.recommendations() != null && !evaluation.recommendations().isEmpty()) {
            sb.append("<h2>Recommendations</h2>");
            sb.append("<table><tr><th>#</th><th>Title</th><th>Priority</th><th>Expected Improvement</th><th>Description</th></tr>");
            int recNum = 1;
            for (QualityRecommendationDto rec : evaluation.recommendations()) {
                sb.append("<tr><td>").append(recNum++).append("</td>");
                sb.append("<td>").append(rec.title()).append("</td>");
                sb.append("<td class=\"").append(rec.priority().toString().toLowerCase()).append("\">").append(rec.priority()).append("</td>");
                sb.append("<td>").append(String.format("%.1f%%", rec.expectedImprovement())).append("</td>");
                sb.append("<td>").append(rec.description()).append("</td></tr>");
            }
            sb.append("</table>");
        }

        if (evaluation.debtItems() != null && !evaluation.debtItems().isEmpty()) {
            sb.append("<h2>Technical Debt</h2>");
            sb.append("<table><tr><th>Category</th><th>Title</th><th>Severity</th><th>Impact</th><th>Effort (hrs)</th><th>Priority</th></tr>");
            for (TechnicalDebtItemDto debt : evaluation.debtItems()) {
                sb.append("<tr><td>").append(debt.debtCategory()).append("</td>");
                sb.append("<td>").append(debt.title()).append("</td>");
                sb.append("<td class=\"").append(debt.severity().toString().toLowerCase()).append("\">").append(debt.severity()).append("</td>");
                sb.append("<td>").append(String.format("%.1f", debt.impact())).append("</td>");
                sb.append("<td>").append(String.format("%.1f", debt.estimatedEffortHours())).append("</td>");
                sb.append("<td>").append(debt.priority()).append("</td></tr>");
            }
            sb.append("</table>");
        }

        sb.append("</body></html>");
        return sb.toString();
    }

    private String scoreClass(Double score) {
        if (score == null) return "";
        if (score >= 70) return "score-good";
        if (score >= 40) return "score-warn";
        return "score-bad";
    }
}
