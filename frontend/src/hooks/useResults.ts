import { useQuery } from "@tanstack/react-query";
import { resultsApi } from "@/api/results.api";

export function useRequirements(projectId: string | undefined) {
  return useQuery({
    queryKey: ["results", "requirements", projectId],
    queryFn: () => resultsApi.getRequirements(projectId!),
    select: (r) => r.data,
    enabled: !!projectId,
  });
}

export function useDecisions(projectId: string | undefined) {
  return useQuery({
    queryKey: ["results", "decisions", projectId],
    queryFn: () => resultsApi.getDecisions(projectId!),
    select: (r) => r.data,
    enabled: !!projectId,
  });
}

export function useArchitectureModel(projectId: string | undefined) {
  return useQuery({
    queryKey: ["results", "model", projectId],
    queryFn: () => resultsApi.getModel(projectId!),
    select: (r) => r.data,
    enabled: !!projectId,
  });
}

export function useTechnology(projectId: string | undefined) {
  return useQuery({
    queryKey: ["results", "technology", projectId],
    queryFn: () => resultsApi.getTechnology(projectId!),
    select: (r) => r.data,
    enabled: !!projectId,
  });
}

export function useValidation(projectId: string | undefined) {
  return useQuery({
    queryKey: ["results", "validation", projectId],
    queryFn: () => resultsApi.getValidation(projectId!),
    select: (r) => r.data,
    enabled: !!projectId,
  });
}

export function useQuality(projectId: string | undefined) {
  return useQuery({
    queryKey: ["results", "quality", projectId],
    queryFn: () => resultsApi.getQuality(projectId!),
    select: (r) => r.data,
    enabled: !!projectId,
  });
}
