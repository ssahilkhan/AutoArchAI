export interface RequirementDto {
  id: string;
  documentId: string;
  sectionId: string | null;
  requirementType: string;
  requirementIdentifier: string;
  title: string;
  description: string;
  priority: string;
  confidenceScore: number;
  pageNumber: number | null;
  lineNumber: number | null;
  parentRequirementId: string | null;
  status: string;
  keywords: RequirementKeywordDto[];
  createdAt: string;
  updatedAt: string;
}

export interface RequirementKeywordDto {
  id: string;
  requirementId: string;
  keyword: string;
  weight: number;
}

export interface ArchitectureDecisionDto {
  id: string;
  decisionId: string;
  decisionName: string;
  reason: string;
  supportingRequirements: string;
  supportingRules: string;
  supportingAiObservation: string;
  confidence: number;
  priority: string;
  status: string;
  conflictResolutionNote: string | null;
  version: number;
  createdAt: string;
  updatedAt: string;
}

export interface ArchitectureModelDto {
  id: string;
  projectId: string;
  modelName: string;
  description: string;
  version: number;
  decisionVersion: number;
  generationReason: string;
  elementCount: number;
  relationshipCount: number;
  isValid: boolean;
  validationErrorCount: number;
  elements: ArchitectureElementDto[];
  relationships: ArchitectureRelationshipDto[];
  createdAt: string;
  updatedAt: string;
}

export interface ArchitectureElementDto {
  id: string;
  elementType: string;
  name: string;
  description: string;
  sourceDecisionId: string | null;
  sourceRequirementId: string | null;
  attributes: Record<string, string> | null;
  metadata: Record<string, string> | null;
  createdAt: string;
}

export interface ArchitectureRelationshipDto {
  id: string;
  sourceElementId: string;
  targetElementId: string;
  relationshipType: string;
  description: string;
  isBidirectional: boolean;
  metadata: Record<string, string> | null;
  createdAt: string;
}

export interface TechnologyRecommendationDto {
  id: string;
  technologyName: string;
  category: string;
  reason: string;
  confidence: number;
  priority: string;
  status: string;
  version: number;
  ruleMatchScore: number | null;
  architectureConsistencyScore: number | null;
  requirementConfidenceScore: number | null;
  decisionConfidenceScore: number | null;
  aiAgreementScore: number | null;
  supportingRequirementIds: string | null;
  supportingDecisionIds: string | null;
  supportingElementIds: string | null;
  supportingRuleIds: string | null;
  supportingAiObservation: string | null;
  alternatives: TechnologyAlternativeDto[] | null;
  explanation: RecommendationExplanationDto | null;
  createdAt: string;
  updatedAt: string;
}

export interface TechnologyAlternativeDto {
  id: string;
  technologyName: string;
  category: string;
  rank: number;
  pros: string;
  cons: string;
  tradeOffs: string;
  whenToChoose: string;
  confidence: number;
}

export interface RecommendationExplanationDto {
  id: string;
  why: string;
  whyNot: string;
  evidence: string;
  tradeOffs: string;
  architectureReferences: string;
  engineeringRules: string;
  aiConsulted: boolean;
  aiRecommendation: string | null;
  ruleAiAgreement: boolean;
}

export interface ValidationReportDto {
  id: string;
  validationRunId: string;
  projectId: string;
  modelId: string;
  validationEngineVersion: string;
  architectureVersion: string;
  recommendationVersion: string;
  createdAt: string;
  totalFindings: number;
  criticalCount: number;
  highCount: number;
  mediumCount: number;
  lowCount: number;
  infoCount: number;
  overallComplianceScore: number;
  riskScore: number;
  coverageScore: number;
  isValid: boolean;
  executionTimeMs: number;
  totalRulesEvaluated: number;
  totalRulesPassed: number;
  totalRulesFailed: number;
  smellCount: number;
  technologyCheckCount: number;
  findings: ValidationFindingDto[] | null;
  complianceScores: ComplianceScoreDto[] | null;
  smells: ArchitectureSmellDto[] | null;
  risks: RiskAssessmentDto[] | null;
  coverage: RequirementCoverageDto[] | null;
  technologyChecks: TechnologyCompatibilityDto[] | null;
}

export interface ValidationFindingDto {
  id: string;
  ruleId: string;
  ruleName: string;
  category: string;
  severity: string;
  title: string;
  description: string;
  elementId: string | null;
  elementName: string | null;
  recommendation: string;
}

export interface ComplianceScoreDto {
  id: string;
  category: string;
  score: number;
  totalRules: number;
  passedRules: number;
  failedRules: number;
}

export interface ArchitectureSmellDto {
  smellType: string;
  componentName: string;
  description: string;
  severity: string;
  evidence: string;
  recommendedFix: string;
  elementId: string | null;
}

export interface RiskAssessmentDto {
  riskCategory: string;
  riskScore: number;
  impact: number;
  likelihood: number;
  description: string;
  mitigation: string;
  affectedComponents: string;
}

export interface RequirementCoverageDto {
  requirementId: string;
  requirementTitle: string;
  isCovered: boolean;
  coveredByDecisions: string[];
  coveredByElements: string[];
  coveredByTechnologies: string[];
  coverageGaps: string[];
}

export interface TechnologyCompatibilityDto {
  technologyName: string;
  category: string;
  isCompatible: boolean;
  issues: string[];
  recommendations: string[];
}

export interface QualityEvaluationDto {
  id: string;
  projectId: string;
  validationReportId: string;
  architectureModelId: string;
  evaluationStatus: string;
  overallQualityScore: number;
  totalDimensionsEvaluated: number;
  totalRecommendations: number;
  totalDebtItems: number;
  executionTimeMs: number;
  dimensionScores: QualityDimensionScoreDto[];
  debtItems: TechnicalDebtItemDto[];
  recommendations: QualityRecommendationDto[];
  scoresByDimension: Record<string, number> | null;
  createdAt: string;
}

export interface QualityDimensionScoreDto {
  dimension: string;
  rawScore: number;
  weightedScore: number;
  weight: number;
  evidence: string;
  ruleReferences: string;
  validationReferences: string;
  technologyReferences: string;
  architectureReferences: string;
  confidence: number;
}

export interface TechnicalDebtItemDto {
  debtCategory: string;
  title: string;
  description: string;
  severity: string;
  impact: number;
  estimatedEffortHours: number;
  priority: string;
  affectedComponents: string[];
  evidence: string;
  recommendation: string;
}

export interface QualityRecommendationDto {
  title: string;
  description: string;
  reason: string;
  expectedImprovement: number;
  affectedDimensions: string[];
  priority: string;
  supportingEvidence: string;
  affectedComponents: string[];
}

export interface QualityMetricsDto {
  totalEvaluations: number;
  totalExecutionTimeMs: number;
  averageExecutionTimeMs: number;
  totalDimensionsEvaluated: number;
  totalRecommendationsGenerated: number;
  totalDebtItemsFound: number;
  averageQualityScore: number;
  evaluationsByStatus: Record<string, number> | null;
}
