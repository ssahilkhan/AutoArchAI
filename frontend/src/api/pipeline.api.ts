import { apiClient } from "./client";
import type { ApiResponse } from "@/types";

interface RequirementInput {
  id: string;
  title: string;
  description: string;
  priority: string;
  type: string;
  confidence: number;
}

interface ParseResult {
  sectionCount: number;
  requirementCount: number;
  relationshipCount: number;
  keywordCount: number;
  processingTimeMs: number;
  requirements: RequirementInput[];
}

interface ReasoningResult {
  sessionId: string;
  processingTimeMs: number;
}

interface DecisionResult {
  id: string;
  decisionId: string;
  decisionName: string;
  version: number;
  confidence: number;
  priority: string;
  status: string;
}

interface ArchitectureModelResult {
  id: string;
  nodeCount: number;
  edgeCount: number;
  processingTimeMs: number;
}

interface TechnologyResult {
  id: string;
  recommendationCount: number;
  processingTimeMs: number;
}

interface ValidationResult {
  id: string;
  overallScore: number;
  riskCount: number;
  processingTimeMs: number;
}

interface QualityResult {
  id: string;
  overallScore: number;
  dimensionCount: number;
  processingTimeMs: number;
}

export const pipelineApi = {
  parse: (documentId: string) =>
    apiClient
      .post<ApiResponse<ParseResult>>(`/api/documents/${documentId}/parse`)
      .then((r) => r.data),

  reason: (projectId: string, documentId: string) =>
    apiClient
      .post<ApiResponse<ReasoningResult>>(
        `/api/projects/${projectId}/documents/${documentId}/reason`,
        { provider: "mock" },
      )
      .then((r) => r.data),

  createDecisions: (projectId: string, requirements?: RequirementInput[], businessRules?: string[], context?: Record<string, string>) =>
    apiClient
      .post<ApiResponse<DecisionResult>>(
        `/api/projects/${projectId}/decisions`,
        { decisionName: "pipeline-analysis", requirements, businessRules, context },
      )
      .then((r) => r.data),

  buildModel: (projectId: string) =>
    apiClient
      .post<ApiResponse<ArchitectureModelResult>>(
        `/api/projects/${projectId}/architecture-model`,
      )
      .then((r) => r.data),

  recommendTechnology: (projectId: string) =>
    apiClient
      .post<ApiResponse<TechnologyResult>>(
        `/api/projects/${projectId}/technology-recommendations`,
        { recommendationName: "pipeline-analysis" },
      )
      .then((r) => r.data),

  validate: (projectId: string, modelId: string) =>
    apiClient
      .post<ApiResponse<ValidationResult>>(
        `/api/projects/${projectId}/validate`,
        null,
        { params: { modelId } },
      )
      .then((r) => r.data),

  assessQuality: (projectId: string, validationReportId?: string) =>
    apiClient
      .post<ApiResponse<QualityResult>>(
        `/api/projects/${projectId}/quality`,
        null,
        { params: validationReportId ? { validationReportId } : {} },
      )
      .then((r) => r.data),
};
