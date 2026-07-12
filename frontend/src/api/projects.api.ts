import { apiClient } from "./client";
import type { ApiResponse, ProjectResponse, ProjectRequest } from "@/types";

export const projectsApi = {
  list: () =>
    apiClient.get<ApiResponse<ProjectResponse[]>>("/api/projects").then((r) => r.data),

  get: (id: string) =>
    apiClient.get<ApiResponse<ProjectResponse>>(`/api/projects/${id}`).then((r) => r.data),

  create: (data: ProjectRequest) =>
    apiClient.post<ApiResponse<ProjectResponse>>("/api/projects", data).then((r) => r.data),

  update: (id: string, data: ProjectRequest) =>
    apiClient.put<ApiResponse<ProjectResponse>>(`/api/projects/${id}`, data).then((r) => r.data),

  delete: (id: string) =>
    apiClient.delete<ApiResponse<null>>(`/api/projects/${id}`).then((r) => r.data),
};
