import { apiClient } from "./client";
import type { ApiResponse } from "@/types";
import type { ArchitectureGraphDto, GraphNodeDto, GraphEdgeDto } from "@/types/visualization.types";
import type { ArchitectureModelDto } from "@/types/results.types";

export const visualizationApi = {
  getGraph: (modelId: string) =>
    apiClient.get<ApiResponse<ArchitectureGraphDto>>(`/api/architecture/${modelId}/graph`).then((r) => r.data),

  getNodes: (modelId: string) =>
    apiClient.get<ApiResponse<GraphNodeDto[]>>(`/api/architecture/${modelId}/nodes`).then((r) => r.data),

  getEdges: (modelId: string) =>
    apiClient.get<ApiResponse<GraphEdgeDto[]>>(`/api/architecture/${modelId}/edges`).then((r) => r.data),

  getModel: (projectId: string) =>
    apiClient.get<ApiResponse<ArchitectureModelDto>>(`/api/projects/${projectId}/architecture-model`).then((r) => r.data),
};
