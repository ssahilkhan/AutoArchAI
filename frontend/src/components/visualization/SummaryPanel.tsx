import type { ArchitectureGraphDto } from "@/types/visualization.types";
import type { ArchitectureModelDto } from "@/types/results.types";

const typeColor: Record<string, string> = {
  COMPONENT: "bg-blue-400",
  SERVICE: "bg-purple-400",
  DATABASE: "bg-amber-400",
  API: "bg-teal-400",
  LAYER: "bg-emerald-400",
  MODULE: "bg-cyan-400",
  INTERFACE: "bg-pink-400",
  QUEUE: "bg-orange-400",
  CACHE: "bg-red-400",
};

export function SummaryPanel({
  model,
  graph,
}: {
  model: ArchitectureModelDto;
  graph: ArchitectureGraphDto;
}) {
  return (
    <div className="space-y-4 p-4">
      {/* Model info */}
      <div>
        <h4 className="text-xs font-medium text-gray-500 uppercase tracking-wider">Model</h4>
        <p className="mt-1 text-sm text-gray-200">{model.modelName}</p>
        <p className="text-[11px] text-gray-500">v{model.version}</p>
      </div>

      {/* Counts */}
      <div className="grid grid-cols-2 gap-2">
        <div className="rounded-lg border border-gray-800 bg-gray-900/50 p-2 text-center">
          <p className="text-lg font-bold text-gray-200">{graph.nodeCount}</p>
          <p className="text-[10px] text-gray-500">Elements</p>
        </div>
        <div className="rounded-lg border border-gray-800 bg-gray-900/50 p-2 text-center">
          <p className="text-lg font-bold text-gray-200">{graph.edgeCount}</p>
          <p className="text-[10px] text-gray-500">Relationships</p>
        </div>
      </div>

      {/* Element types */}
      <div>
        <h4 className="text-xs font-medium text-gray-500 uppercase tracking-wider">Element Types</h4>
        <div className="mt-2 space-y-1.5">
          {Object.entries(graph.nodesByType)
            .sort(([, a], [, b]) => b - a)
            .map(([type, count]) => (
              <div key={type} className="flex items-center gap-2">
                <span className={`h-2 w-2 rounded-full ${typeColor[type] || "bg-gray-500"}`} />
                <span className="flex-1 text-xs text-gray-400">{type}</span>
                <span className="text-xs font-medium text-gray-300">{count}</span>
              </div>
            ))}
        </div>
      </div>

      {/* Relationship types */}
      <div>
        <h4 className="text-xs font-medium text-gray-500 uppercase tracking-wider">Relationship Types</h4>
        <div className="mt-2 space-y-1.5">
          {Object.entries(graph.edgesByType)
            .sort(([, a], [, b]) => b - a)
            .map(([type, count]) => (
              <div key={type} className="flex items-center gap-2">
                <span className="h-2 w-2 rounded-full bg-gray-500" />
                <span className="flex-1 text-xs text-gray-400">{type.replace("_", " ")}</span>
                <span className="text-xs font-medium text-gray-300">{count}</span>
              </div>
            ))}
        </div>
      </div>
    </div>
  );
}
