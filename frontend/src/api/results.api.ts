import { apiClient } from "./client";
import type { ApiResponse } from "@/types";
import type {
  RequirementDto,
  ArchitectureDecisionDto,
  ArchitectureModelDto,
  TechnologyRecommendationDto,
  ValidationReportDto,
  QualityEvaluationDto,
  QualityMetricsDto,
} from "@/types/results.types";

export const resultsApi = {
  getRequirements: (projectId: string) =>
    apiClient.get<ApiResponse<RequirementDto[]>>(`/api/projects/${projectId}/requirements`).then((r) => r.data),

  getDecisions: (projectId: string) =>
    apiClient.get<ApiResponse<ArchitectureDecisionDto[]>>(`/api/projects/${projectId}/decisions`).then((r) => r.data),

  getModel: (projectId: string) =>
    apiClient.get<ApiResponse<ArchitectureModelDto>>(`/api/projects/${projectId}/architecture-model`).then((r) => r.data),

  getTechnology: (projectId: string) =>
    apiClient.get<ApiResponse<TechnologyRecommendationDto[]>>(`/api/projects/${projectId}/technology-recommendations`).then((r) => r.data),

  getValidation: (projectId: string) =>
    apiClient.get<ApiResponse<ValidationReportDto>>(`/api/projects/${projectId}/validation`).then((r) => r.data),

  getQuality: (projectId: string) =>
    apiClient.get<ApiResponse<QualityEvaluationDto>>(`/api/projects/${projectId}/quality`).then((r) => r.data),

  getQualityMetrics: (projectId: string) =>
    apiClient.get<ApiResponse<QualityMetricsDto>>(`/api/projects/${projectId}/quality/metrics`).then((r) => r.data),
};
