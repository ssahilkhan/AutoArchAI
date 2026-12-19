import type { GraphNodeDto, GraphEdgeDto } from "@/types/visualization.types";
import { XMarkIcon } from "@heroicons/react/24/outline";

const typeColor: Record<string, string> = {
  COMPONENT: "text-blue-400 bg-blue-500/10 border-blue-500/20",
  SERVICE: "text-purple-400 bg-purple-500/10 border-purple-500/20",
  DATABASE: "text-amber-400 bg-amber-500/10 border-amber-500/20",
  API: "text-teal-400 bg-teal-500/10 border-teal-500/20",
  LAYER: "text-emerald-400 bg-emerald-500/10 border-emerald-500/20",
  MODULE: "text-cyan-400 bg-cyan-500/10 border-cyan-500/20",
  INTERFACE: "text-pink-400 bg-pink-500/10 border-pink-500/20",
  QUEUE: "text-orange-400 bg-orange-500/10 border-orange-500/20",
  CACHE: "text-red-400 bg-red-500/10 border-red-500/20",
};

interface ElementDetailsPanelProps {
  node: GraphNodeDto;
  edges: GraphEdgeDto[];
  nodeMap: Map<string, GraphNodeDto>;
  onClose: () => void;
}

export function ElementDetailsPanel({ node, edges, nodeMap, onClose }: ElementDetailsPanelProps) {
  const incoming = edges.filter((e) => e.targetId === node.id);
  const outgoing = edges.filter((e) => e.sourceId === node.id);

  return (
    <div className="flex flex-col h-full">
      {/* Header */}
      <div className="flex items-center justify-between border-b border-gray-800 p-4">
        <div className="min-w-0 flex-1">
          <h3 className="text-sm font-semibold text-gray-100 truncate">{node.name}</h3>
          <span className={`mt-1 inline-flex items-center rounded-full border px-2 py-0.5 text-[10px] font-medium ${typeColor[node.type] || "text-gray-400 bg-gray-500/10 border-gray-500/20"}`}>
            {node.type}
          </span>
        </div>
        <button onClick={onClose} className="ml-2 rounded p-1 text-gray-500 hover:bg-gray-800 hover:text-gray-300">
          <XMarkIcon className="h-4 w-4" />
        </button>
      </div>

      {/* Content */}
      <div className="flex-1 overflow-y-auto p-4 space-y-4">
        {/* Description */}
        <div>
          <p className="text-[11px] font-medium text-gray-500 uppercase tracking-wider">Description</p>
          <p className="mt-1 text-sm text-gray-300">{node.description || "No description"}</p>
        </div>

        {/* Stats */}
        <div className="grid grid-cols-2 gap-2">
          <div className="rounded-lg border border-gray-800 bg-gray-900/50 p-2">
            <p className="text-[10px] text-gray-600">In Degree</p>
            <p className="text-sm font-semibold text-gray-200">{node.inDegree}</p>
          </div>
          <div className="rounded-lg border border-gray-800 bg-gray-900/50 p-2">
            <p className="text-[10px] text-gray-600">Out Degree</p>
            <p className="text-sm font-semibold text-gray-200">{node.outDegree}</p>
          </div>
        </div>

        {/* Attributes */}
        {node.attributes && Object.keys(node.attributes).length > 0 && (
          <div>
            <p className="text-[11px] font-medium text-gray-500 uppercase tracking-wider">Attributes</p>
            <div className="mt-1 space-y-1">
              {Object.entries(node.attributes).map(([k, v]) => (
                <div key={k} className="flex justify-between text-xs">
                  <span className="text-gray-500">{k}</span>
                  <span className="text-gray-300">{v}</span>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Incoming relationships */}
        {incoming.length > 0 && (
          <div>
            <p className="text-[11px] font-medium text-gray-500 uppercase tracking-wider">
              Incoming ({incoming.length})
            </p>
            <div className="mt-1 space-y-1">
              {incoming.map((e) => {
                const source = nodeMap.get(e.sourceId);
                return (
                  <div key={e.id} className="flex items-center gap-2 rounded border border-gray-800 bg-gray-900/30 px-2 py-1.5">
                    <span className="text-[11px] text-gray-400">{source?.name ?? "?"}</span>
                    <span className="text-[10px] text-gray-600">→ {e.type.replace("_", " ")}</span>
                  </div>
                );
              })}
            </div>
          </div>
        )}

        {/* Outgoing relationships */}
        {outgoing.length > 0 && (
          <div>
            <p className="text-[11px] font-medium text-gray-500 uppercase tracking-wider">
              Outgoing ({outgoing.length})
            </p>
            <div className="mt-1 space-y-1">
              {outgoing.map((e) => {
                const target = nodeMap.get(e.targetId);
                return (
                  <div key={e.id} className="flex items-center gap-2 rounded border border-gray-800 bg-gray-900/30 px-2 py-1.5">
                    <span className="text-[10px] text-gray-600">{e.type.replace("_", " ")} →</span>
                    <span className="text-[11px] text-gray-400">{target?.name ?? "?"}</span>
                  </div>
                );
              })}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
