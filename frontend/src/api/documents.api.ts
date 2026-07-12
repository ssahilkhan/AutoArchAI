import { apiClient } from "./client";
import type { ApiResponse, DocumentResponse, DocumentUploadResponse } from "@/types";

export const documentsApi = {
  list: (projectId: string) =>
    apiClient.get<ApiResponse<DocumentResponse[]>>(`/api/projects/${projectId}/documents`).then((r) => r.data),

  get: (projectId: string, documentId: string) =>
    apiClient.get<ApiResponse<DocumentResponse>>(`/api/projects/${projectId}/documents/${documentId}`).then((r) => r.data),

  upload: (projectId: string, file: File, onProgress?: (pct: number) => void) => {
    const formData = new FormData();
    formData.append("file", file);
    return apiClient.post<ApiResponse<DocumentUploadResponse>>(
      `/api/projects/${projectId}/documents`,
      formData,
      {
        headers: { "Content-Type": "multipart/form-data" },
        onUploadProgress: (e) => {
          if (e.total && onProgress) {
            onProgress(Math.round((e.loaded * 100) / e.total));
          }
        },
      },
    ).then((r) => r.data);
  },

  download: (projectId: string, documentId: string, filename: string) =>
    apiClient.get(`/api/projects/${projectId}/documents/${documentId}/download`, {
      responseType: "blob",
    }).then((response) => {
      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement("a");
      link.href = url;
      link.setAttribute("download", filename);
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.URL.revokeObjectURL(url);
    }),

  delete: (projectId: string, documentId: string) =>
    apiClient.delete<ApiResponse<null>>(`/api/projects/${projectId}/documents/${documentId}`).then((r) => r.data),
};
