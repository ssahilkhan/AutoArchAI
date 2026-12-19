import { useQuery } from "@tanstack/react-query";
import { visualizationApi } from "@/api/visualization.api";

export function useVisualization(projectId: string | undefined) {
  return useQuery({
    queryKey: ["visualization", projectId],
    queryFn: async () => {
      const modelRes = await visualizationApi.getModel(projectId!);
      const model = modelRes.data;
      if (!model) return null;
      const graphRes = await visualizationApi.getGraph(model.id);
      return { model, graph: graphRes.data };
    },
    enabled: !!projectId,
  });
}
