import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { documentsApi } from "@/api";

export function useDocuments(projectId: string | undefined) {
  return useQuery({
    queryKey: ["documents", projectId],
    queryFn: () => documentsApi.list(projectId!),
    select: (response) => response.data,
    enabled: !!projectId,
  });
}

export function useDocument(projectId: string | undefined, documentId: string | undefined) {
  return useQuery({
    queryKey: ["documents", projectId, documentId],
    queryFn: () => documentsApi.get(projectId!, documentId!),
    select: (response) => response.data,
    enabled: !!projectId && !!documentId,
  });
}

export function useUploadDocument(projectId: string) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ file, onProgress }: { file: File; onProgress?: (pct: number) => void }) =>
      documentsApi.upload(projectId, file, onProgress),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["documents", projectId] });
    },
  });
}

export function useDeleteDocument(projectId: string) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (documentId: string) => documentsApi.delete(projectId, documentId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["documents", projectId] });
    },
  });
}

export function useDownloadDocument() {
  return useMutation({
    mutationFn: ({ projectId, documentId, filename }: { projectId: string; documentId: string; filename: string }) =>
      documentsApi.download(projectId, documentId, filename),
  });
}
