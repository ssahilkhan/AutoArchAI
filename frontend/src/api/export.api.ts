import { apiClient } from "./client";
import type { ApiResponse } from "@/types";
import type { ExportReportType, ExportFormat } from "@/types/export.types";

export interface ExportResult {
  content: string;
  format: ExportFormat;
}

export const exportApi = {
  getArchitectureModelId: (projectId: string) =>
    apiClient
      .get<ApiResponse<{ id: string }>>(`/api/projects/${projectId}/architecture-model`)
      .then((r) => r.data?.data?.id ?? null),

  exportArchitectureModel: (modelId: string, format: ExportFormat) =>
    apiClient
      .get<ApiResponse<string>>(`/api/architecture/${modelId}/export`, {
        params: { format },
      })
      .then((r) => r.data),

  exportValidationReport: (projectId: string, format: ExportFormat) =>
    apiClient
      .get<ApiResponse<string>>(`/api/projects/${projectId}/validation/export`, {
        params: { format },
      })
      .then((r) => r.data),

  exportQualityReport: (projectId: string, format: ExportFormat) =>
    apiClient
      .get<ApiResponse<string>>(`/api/projects/${projectId}/quality/report`, {
        params: { format },
      })
      .then((r) => r.data),

  exportTechnologyRecommendations: (projectId: string, format: ExportFormat) =>
    apiClient
      .get<ApiResponse<string>>(`/api/projects/${projectId}/technology-recommendations/export`, {
        params: { format: format.toLowerCase() },
      })
      .then((r) => r.data),

  fetchExport: async (
    projectId: string,
    type: ExportReportType,
    format: ExportFormat,
  ): Promise<ExportResult> => {
    let response: ApiResponse<string>;

    switch (type) {
      case "architecture-model": {
        const modelId = await exportApi.getArchitectureModelId(projectId);
        if (!modelId) throw new Error("No architecture model found for this project.");
        response = await exportApi.exportArchitectureModel(modelId, format);
        break;
      }
      case "validation-report":
        response = await exportApi.exportValidationReport(projectId, format);
        break;
      case "quality-report":
        response = await exportApi.exportQualityReport(projectId, format);
        break;
      case "technology-recommendations":
        response = await exportApi.exportTechnologyRecommendations(projectId, format);
        break;
      default:
        throw new Error(`Unknown export type: ${type}`);
    }

    if (!response.success || !response.data) {
      throw new Error(response.message || "Export failed");
    }

    return { content: response.data, format };
  },
};
