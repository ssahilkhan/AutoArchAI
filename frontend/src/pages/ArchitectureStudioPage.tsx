import { useState, useMemo, useCallback } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { useVisualization } from "@/hooks";
import { GraphViewer } from "@/components/visualization/GraphViewer";
import { ElementDetailsPanel } from "@/components/visualization/ElementDetailsPanel";
import { SummaryPanel } from "@/components/visualization/SummaryPanel";
import { SearchBar } from "@/components/visualization/SearchBar";
import { PageHeader, PageLoader, Button, EmptyState, StatusBadge, ErrorState } from "@/components";
import {
  ArrowLeftIcon,
  CubeIcon,
  ArrowPathIcon,
} from "@heroicons/react/24/outline";
import type { GraphNodeDto } from "@/types/visualization.types";

type ViewMode = "component" | "layer" | "relationship" | "dependency";

const viewModes: { id: ViewMode; label: string }[] = [
  { id: "component", label: "Component" },
  { id: "layer", label: "Layer" },
  { id: "relationship", label: "Relationship" },
  { id: "dependency", label: "Dependency" },
];

export function ArchitectureStudioPage() {
  const { projectId } = useParams<{ projectId: string }>();
  const navigate = useNavigate();
  const { data, isLoading, error, refetch } = useVisualization(projectId);

  const [selectedNodeId, setSelectedNodeId] = useState<string | null>(null);
  const [search, setSearch] = useState("");
  const [typeFilter, setTypeFilter] = useState("ALL");
  const [viewMode, setViewMode] = useState<ViewMode>("component");

  const nodeMap = useMemo(() => {
    if (!data?.graph) return new Map<string, GraphNodeDto>();
    return new Map(data.graph.nodes.map((n) => [n.id, n]));
  }, [data?.graph]);

  const selectedNode = useMemo(() => {
    if (!selectedNodeId || !data?.graph) return null;
    return data.graph.nodes.find((n) => n.id === selectedNodeId) ?? null;
  }, [selectedNodeId, data?.graph]);

  const nodeTypes = useMemo(() => {
    if (!data?.graph) return [];
    return Object.keys(data.graph.nodesByType).sort();
  }, [data?.graph]);

  const filteredNodes = useMemo(() => {
    if (!data?.graph) return [];
    return data.graph.nodes.filter((n) => {
      const matchSearch =
        !search || n.name.toLowerCase().includes(search.toLowerCase()) || n.type.toLowerCase().includes(search.toLowerCase());
      const matchType = typeFilter === "ALL" || n.type === typeFilter;
      return matchSearch && matchType;
    });
  }, [data?.graph, search, typeFilter]);

  const filteredNodeIds = useMemo(() => new Set(filteredNodes.map((n) => n.id)), [filteredNodes]);

  const highlightedEdgeIds = useMemo(() => {
    if (!selectedNodeId || !data?.graph) return new Set<string>();
    return new Set(
      data.graph.edges
        .filter((e) => e.sourceId === selectedNodeId || e.targetId === selectedNodeId)
        .map((e) => e.id),
    );
  }, [selectedNodeId, data?.graph]);

  const highlightedNodeIds = useMemo(() => {
    if (!selectedNodeId || !data?.graph) return filteredNodeIds;
    const ids = new Set<string>([selectedNodeId]);
    data.graph.edges.forEach((e) => {
      if (e.sourceId === selectedNodeId) ids.add(e.targetId);
      if (e.targetId === selectedNodeId) ids.add(e.sourceId);
    });
    return ids;
  }, [selectedNodeId, data?.graph, filteredNodeIds]);

  const onSelectNode = useCallback((id: string | null) => {
    setSelectedNodeId(id);
  }, []);

  if (isLoading) return <PageLoader text="Loading architecture..." />;
  if (error) {
    return (
      <ErrorState
        title="Failed to load architecture"
        description="The architecture model could not be loaded."
        onRetry={() => navigate(`/projects/${projectId}`)}
      />
    );
  }

  if (!data || !data.model || !data.graph || data.graph.nodes.length === 0) {
    return (
      <div>
        <PageHeader
          title="Architecture Studio"
          description="Interactive architecture visualization"
          actions={
            <Button variant="secondary" onClick={() => navigate(`/projects/${projectId}`)}>
              <ArrowLeftIcon className="h-4 w-4 mr-1.5" />
              Back to Project
            </Button>
          }
        />
        <EmptyState
          icon={<CubeIcon className="h-12 w-12" />}
          title="No architecture model"
          description="Run the AI pipeline to generate an architecture model before visualizing."
          action={
            <Button onClick={() => navigate(`/projects/${projectId}/pipeline`)}>
              Run Pipeline
            </Button>
          }
        />
      </div>
    );
  }

  const { model, graph } = data;

  return (
    <div className="flex h-[calc(100vh-4rem)] flex-col">
      {/* Header */}
      <div className="flex items-center justify-between border-b border-gray-800 px-4 py-2">
        <div className="flex items-center gap-3">
          <Button variant="ghost" size="sm" onClick={() => navigate(`/projects/${projectId}`)} aria-label="Back to project">
            <ArrowLeftIcon className="h-4 w-4" />
          </Button>
          <div>
            <h1 className="text-base font-semibold text-gray-200">{model.modelName}</h1>
            <div className="flex items-center gap-2">
              <StatusBadge variant={model.isValid ? "success" : "danger"}>
                {model.isValid ? "Valid" : "Invalid"}
              </StatusBadge>
              <span className="text-xs text-gray-500">
                {graph.nodeCount} elements • {graph.edgeCount} relationships
              </span>
            </div>
          </div>
        </div>

        <div className="flex items-center gap-2">
          {/* View modes */}
          <div className="flex gap-1 rounded-lg border border-gray-800 bg-gray-900 p-0.5">
            {viewModes.map((vm) => (
              <button
                key={vm.id}
                onClick={() => setViewMode(vm.id)}
                aria-pressed={viewMode === vm.id}
                className={`rounded px-2.5 py-1 text-xs font-medium transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary-500/50 ${
                  viewMode === vm.id
                    ? "bg-primary-600 text-white"
                    : "text-gray-400 hover:text-gray-200"
                }`}
              >
                {vm.label}
              </button>
            ))}
          </div>

          <Button variant="ghost" size="sm" onClick={() => refetch()} aria-label="Refresh architecture">
            <ArrowPathIcon className="h-4 w-4" />
          </Button>
        </div>
      </div>

      {/* Main layout */}
      <div className="flex flex-1 overflow-hidden">
        {/* Left sidebar - search + summary */}
        <div className="flex w-64 flex-col border-r border-gray-800 bg-gray-950">
          <SearchBar
            search={search}
            onSearchChange={setSearch}
            typeFilter={typeFilter}
            onTypeFilterChange={setTypeFilter}
            nodeTypes={nodeTypes}
          />
          <div className="flex-1 overflow-y-auto">
            <SummaryPanel model={model} graph={graph} />
          </div>
        </div>

        {/* Graph */}
        <div className="flex-1 bg-gray-950">
          <GraphViewer
            nodes={filteredNodes}
            edges={graph.edges}
            selectedNodeId={selectedNodeId}
            onSelectNode={onSelectNode}
            highlightedNodeIds={highlightedNodeIds}
            highlightedEdgeIds={highlightedEdgeIds}
          />
        </div>

        {/* Right panel - element details */}
        {selectedNode && (
          <div className="w-72 border-l border-gray-800 bg-gray-950">
            <ElementDetailsPanel
              node={selectedNode}
              edges={graph.edges}
              nodeMap={nodeMap}
              onClose={() => setSelectedNodeId(null)}
            />
          </div>
        )}
      </div>
    </div>
  );
}
