# Validation Algorithm

## Overview

This document describes the step-by-step validation algorithm executed by `DefaultValidationEngine.validate()` when triggered via the REST API.

## Step-by-Step Flow

### Step 1: Load Architecture Model

```
1. Receive projectId and modelId
2. Load ArchitectureModel from modelRepository.findById(modelId)
3. Load all ArchitectureElements from elementRepository.findByModelId(modelId)
4. Load all ArchitectureRelationships from relationshipRepository.findByModelId(modelId)
5. If elements list is empty, log warning (validation continues)
6. If model not found, throw ValidationEngineException
```

### Step 2: Detect Structural Findings

Two categories of findings are generated:

#### 2a. Smell-Based Findings (High Coupling)

```
For each element:
    Count outgoing DEPENDS_ON and CALLS relationships
    If outgoingDeps > 7:
        Create ValidationFindingDto:
            severity: WARNING
            category: ARCHITECTURE_SMELL
            ruleId: VAL-012
            description: "High coupling detected in component: {name}"
            evidence: "{count} outgoing dependencies (threshold: 7)"
            recommendedFix: "Reduce dependencies through abstraction or facade pattern"
            confidence: 0.9
```

#### 2b. Rule-Based Findings

**Controller-Repository Direct Access**:
```
For each CONTROLLER element:
    Check if any outgoing relationship targets a REPOSITORY element
    If direct access found:
        Create ValidationFindingDto:
            severity: ERROR
            category: CLEAN_ARCHITECTURE
            ruleId: VAL-003
            description: "Controller directly accesses repository: {name}"
            recommendedFix: "Introduce a service layer between controller and repository"
            confidence: 1.0
```

**Circular Dependency Detection**:
```
1. Build adjacency list from DEPENDS_ON and CALLS relationships
2. For each unvisited element, run DFS:
    a. Mark current node as visited and add to recursion stack
    b. For each neighbor:
        - If not visited: recurse
        - If in recursion stack: CYCLE FOUND
            Create ValidationFindingDto:
                severity: CRITICAL
                category: CLEAN_ARCHITECTURE
                ruleId: VAL-002
                description: "Circular dependency detected involving: {nodeName}"
                recommendedFix: "Break the cycle using dependency inversion or interface extraction"
                confidence: 1.0
    c. Remove current node from recursion stack
```

### Step 3: Run Compliance Engine

```
complianceScores = complianceEngine.evaluateCompliance(elements, relationships)

For each CompliancePrinciple (10 principles):
    Run built-in detection algorithm
    Load YAML rules from ValidationKnowledgeBase
    Count passed/total rules
    Compute score = (passedRules / totalRules) * 100
    Create ComplianceScoreDto with principle, score, counts, details
```

### Step 4: Run Smell Detector

```
smells = smellDetector.detectSmells(elements, relationships)

Run 12 detection algorithms:
    1. detectGodComponents()       → outgoingDeps > totalElements/2
    2. detectCircularDependencies() → DFS cycle detection
    3. detectLayerViolations()      → type-pair layer rules
    4. detectOrphanComponents()     → zero relationships
    5. detectDuplicateResponsibilities() → Levenshtein distance < 3
    6. detectHighCoupling()         → outgoingDeps > 7
    7. detectLowCohesion()          → connectedTypes > 3
    8. detectExcessiveDependencies() → deps > 2x average
    9. detectMissingInterface()     → incoming > 3, no interface
    10. detectMissingBoundary()     → module without boundary
    11. detectImproperDatabaseAccess() → non-repository → database
    12. detectSharedMutableState()  → multiple writers to same DB

Each produces ArchitectureSmellDto with smellType, componentName,
description, severity, evidence, recommendedFix, elementId.
```

### Step 5: Run Risk Assessor

```
risks = riskAssessor.assessRisks(elements, relationships)

Evaluate 8 risk conditions:
    1. No CACHE element            → PERFORMANCE risk
    2. serviceCount <= 1           → SCALABILITY risk
    3. No SECURITY_BOUNDARY        → SECURITY risk
    4. No redundancy               → AVAILABILITY risk
    5. avgDependencies > 5         → MAINTAINABILITY risk
    6. No INTERFACE elements       → TECHNICAL_DEBT risk
    7. No EVENT/MESSAGE_QUEUE      → RELIABILITY risk
    8. No BOUNDED_CONTEXT          → COMPLIANCE risk

Also evaluate knowledge-base RiskRule conditions.
Each produces RiskAssessmentDto with riskCategory, riskScore
(= impact * likelihood), impact, likelihood, description,
mitigation, affectedComponents.
```

### Step 6: Run Technology Validator

```
Load TechnologyRecommendations from recommendationRepository
techChecks = technologyValidator.validateTechnologies(recommendations)

For each pair (i, j) of recommendations:
    Check TechnologyCompatibilityRules in knowledge base
    If matching rule found:
        Use rule's compatibility status and recommendation
    If no rule found:
        Default to COMPATIBLE with "No action required"
    Create TechnologyCompatibilityDto
```

### Step 7: Run Coverage Analyzer

```
Load ArchitectureDecisions from decisionRepository
requirementIds = extractRequirementIds(elements, decisions)
coverage = coverageAnalyzer.analyzeCoverage(
    elements, relationships, decisions, recommendations, requirementIds)

For each requirement ID:
    Find covering elements (sourceRequirementId contains ID)
    Find covering decisions (supportingRequirements contains ID)
    Find covering technologies (supportingRequirementIds contains ID)
    isCovered = any source is non-empty
    Identify coverage gaps for empty sources
    Create RequirementCoverageDto
```

### Step 8: Aggregate Results

```
criticalCount = count of findings with severity CRITICAL
errorCount    = count of findings with severity ERROR
warningCount  = count of findings with severity WARNING
infoCount     = count of findings with severity INFO

overallComplianceScore = average of all complianceScores.score
riskScore              = average of all risks.riskScore
coverageScore          = (coveredCount / totalCoverage) * 100

isValid = (criticalCount == 0) AND (errorCount == 0)
```

### Step 9: Persist Report

```
1. Create ValidationReport entity and save to validation_reports table
2. For each finding: create ValidationFinding entity → validation_findings table
3. For each compliance score: create ComplianceScore entity → validation_compliance_scores table
4. For each smell: create ArchitectureSmell entity → architecture_smells table
5. For each risk: create RiskAssessment entity → risk_assessments table
6. For each coverage entry: create RequirementCoverage entity → requirement_coverage table
7. For each technology check: create TechnologyCompatibility entity → technology_compatibility table
8. Log persisted report ID and finding count
```

### Step 10: Return DTO

```
Build ValidationReportDto with all aggregated fields and nested lists
Return to ValidationService → ValidationController → REST API response
```

## Validation Trigger

```
POST /api/projects/{projectId}/validate?modelId={modelId}
```

## Timing

The entire validation flow is timed:
- `startTime` captured at entry
- `elapsed` computed after all engines run
- Stored in `ValidationReportDto.executionTimeMs`
- Recorded in `AvceMetrics` for monitoring
