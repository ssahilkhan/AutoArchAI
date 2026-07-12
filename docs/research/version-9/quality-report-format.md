# AQIE Quality Report Format

## Overview

The `DefaultReportGenerator` implements the `ReportGenerator` interface and serializes `QualityEvaluationDto` into four output formats: JSON, YAML, Markdown, and HTML. Each format provides the same data with format-appropriate presentation.

## Supported Formats

| Format | Enum Value | Serialization Method | Primary Use Case |
|--------|-----------|---------------------|------------------|
| JSON | `ReportFormat.JSON` | Jackson `ObjectMapper` | API consumption, programmatic integration |
| YAML | `ReportFormat.YAML` | Jackson `ObjectMapper` (YAMLFactory) | Configuration files, diff-friendly storage |
| Markdown | `ReportFormat.MARKDOWN` | Hand-crafted `StringBuilder` | Documentation, README embedding |
| HTML | `ReportFormat.HTML` | Hand-crafted `StringBuilder` with CSS | Stakeholder presentations, dashboards |

## Report Structure

All formats include the same sections in the same order:

```
1. Executive Summary
   - Project ID
   - Evaluation ID
   - Status
   - Overall Quality Score
   - Dimensions Evaluated
   - Recommendations count
   - Technical Debt Items count
   - Execution Time

2. Quality Scores (if available)
   - Dimension | Raw Score | Weighted Score | Weight | Confidence

3. Recommendations (if available)
   - Title | Priority | Expected Improvement | Description | Reason | Affected Dimensions | Evidence

4. Technical Debt (if available)
   - Category | Title | Severity | Impact | Effort (hrs) | Priority
```

## Format Details

### JSON Report

Serialized using Jackson's default pretty printer:

```java
jsonMapper.writerWithDefaultPrettyPrinter().writeValueAsString(evaluation);
```

Produces a complete JSON representation of `QualityEvaluationDto` with all nested objects.

**Example structure:**
```json
{
  "id": "uuid",
  "projectId": "uuid",
  "evaluationStatus": "COMPLETED",
  "overallQualityScore": 72.5,
  "totalDimensionsEvaluated": 14,
  "dimensionScores": [...],
  "debtItems": [...],
  "recommendations": [...]
}
```

### YAML Report

Serialized using Jackson's YAML factory:

```java
yamlMapper.writerWithDefaultPrettyPrinter().writeValueAsString(evaluation);
```

Same structure as JSON but in YAML format, suitable for version control diffs and configuration files.

### Markdown Report

Hand-crafted markdown with tables:

```markdown
# Architecture Quality Intelligence Report

## Executive Summary

| Metric | Value |
|--------|-------|
| Project ID | {uuid} |
| Overall Quality Score | 72.5/100 |
...

## Quality Scores

| Dimension | Raw Score | Weighted Score | Weight | Confidence |
|-----------|-----------|----------------|--------|------------|
| MAINTAINABILITY | 75.0 | 75.00 | 1.00 | 100% |
...

## Recommendations

### 1. Improve Security

- **Priority**: CRITICAL
- **Expected Improvement**: 25.0%
- **Description**: ...

## Technical Debt

| Category | Title | Severity | Impact | Effort (hrs) | Priority |
|----------|-------|----------|--------|--------------|----------|
| SECURITY | ... | HIGH | 7.0 | 20.0 | HIGH |
```

### HTML Report

Full styled HTML document with CSS color-coding:

```html
<!DOCTYPE html>
<html>
<head>
  <title>AQIE Report</title>
  <style>
    .score-good { color: #388e3c; font-weight: bold }  /* >= 70 */
    .score-warn { color: #f9a825; font-weight: bold }  /* 40-69 */
    .score-bad  { color: #d32f2f; font-weight: bold }  /* < 40  */
    .critical   { color: #d32f2f; font-weight: bold }
    .high       { color: #e64a19 }
    .medium     { color: #f9a825 }
    .low        { color: #1976d2 }
  </style>
</head>
<body>
  <h1>Architecture Quality Intelligence Report</h1>
  <!-- Executive Summary table -->
  <!-- Quality Scores table with color-coded scores -->
  <!-- Recommendations table -->
  <!-- Technical Debt table -->
</body>
</html>
```

## Score Color-Coding

The HTML report applies CSS classes based on score thresholds:

| Score Range | CSS Class | Color | Meaning |
|-------------|-----------|-------|---------|
| 70-100 | `score-good` | Green | Good quality |
| 40-69 | `score-warn` | Yellow | Warning - needs improvement |
| 0-39 | `score-bad` | Red | Critical - major quality issues |

Implementation:

```java
private String scoreClass(Double score) {
    if (score == null) return "";
    if (score >= 70) return "score-good";
    if (score >= 40) return "score-warn";
    return "score-bad";
}
```

## Severity Color-Coding (HTML)

Debt items and recommendations use severity-based CSS classes:

| Severity | CSS Class |
|----------|-----------|
| CRITICAL | `critical` |
| HIGH | `high` |
| MEDIUM | `medium` |
| LOW | `low` |

## Report Persistence

Generated reports can be persisted to the database via the `QualityReport` entity:

| Field | Type | Description |
|-------|------|-------------|
| `id` | UUID | Unique report identifier |
| `evaluationId` | UUID | Reference to the evaluation |
| `projectId` | UUID | Reference to the project |
| `reportFormat` | ReportFormat | JSON, YAML, MARKDOWN, or HTML |
| `reportContent` | TEXT | The serialized report content |
| `createdAt` | Timestamp | When the report was generated |

## REST API

Reports are generated on-demand via:

```
GET /api/projects/{projectId}/quality/report?format={JSON|YAML|MARKDOWN|HTML}
```

The format parameter is optional and defaults to `JSON`.

## Error Handling

If report generation fails (e.g., serialization error), the generator returns a format-appropriate error:

- JSON: `{"error": "Failed to generate JSON report"}`
- YAML: `error: Failed to generate YAML report`
- Markdown: Empty string (graceful degradation)
- HTML: Incomplete HTML document

## Deterministic Guarantee

Report generation is **deterministic**. Given the same `QualityEvaluationDto` input, the output is guaranteed to be identical across runs. No external services, AI, or random values are involved in report generation.
