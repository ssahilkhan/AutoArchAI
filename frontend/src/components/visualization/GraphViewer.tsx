import { useCallback, useMemo, useState, useEffect } from "react";
import {
  ReactFlow,
  Background,
  Controls,
  MiniMap,
  useNodesState,
  useEdgesState,
  type Node,
  type Edge,
} from "@xyflow/react";
import "@xyflow/react/dist/style.css";
import type { GraphNodeDto, GraphEdgeDto } from "@/types/visualization.types";

const typeColors: Record<string, string> = {
  COMPONENT: "#3b82f6",
  SERVICE: "#8b5cf6",
  DATABASE: "#f59e0b",
  API: "#14b8a6",
  LAYER: "#10b981",
  MODULE: "#06b6d4",
  INTERFACE: "#ec4899",
  QUEUE: "#f97316",
  CACHE: "#ef4444",
};

const defaultColor = "#6b7280";

function getNodeColor(type: string): string {
  return typeColors[type] || defaultColor;
}

function getEdgeColor(type: string): string {
  const colors: Record<string, string> = {
    DEPENDS_ON: "#6b7280",
    IMPLEMENTS: "#10b981",
    CONTAINS: "#3b82f6",
    CALLS: "#8b5cf6",
    USES: "#f59e0b",
    EXTENDS: "#14b8a6",
    COMPOSES: "#06b6d4",
    DELEGATES: "#ec4899",
    NOTIFIES: "#f97316",
  };
  return colors[type] || "#4b5563";
}

interface GraphViewerProps {
  nodes: GraphNodeDto[];
  edges: GraphEdgeDto[];
  selectedNodeId: string | null;
  onSelectNode: (id: string | null) => void;
  highlightedNodeIds: Set<string>;
  highlightedEdgeIds: Set<string>;
}

export function GraphViewer({
  nodes: graphNodes,
  edges: graphEdges,
  selectedNodeId,
  onSelectNode,
  highlightedNodeIds,
  highlightedEdgeIds,
}: GraphViewerProps) {
  const [, setRfInstance] = useState<{ fitView: (opts?: { padding?: number }) => void } | null>(null);

  const flowNodes: Node[] = useMemo(() => {
    return graphNodes.map((n, i) => {
      const angle = (2 * Math.PI * i) / graphNodes.length;
      const radius = Math.max(150, graphNodes.length * 20);
      return {
        id: n.id,
        position: { x: Math.cos(angle) * radius, y: Math.sin(angle) * radius },
        data: { label: n.name, type: n.type, dto: n },
        style: {
          background: getNodeColor(n.type),
          color: "#fff",
          border: selectedNodeId === n.id ? "3px solid #fff" : "2px solid rgba(255,255,255,0.2)",
          borderRadius: "8px",
          padding: "8px 14px",
          fontSize: "12px",
          fontWeight: 600,
          opacity: highlightedNodeIds.size === 0 || highlightedNodeIds.has(n.id) ? 1 : 0.25,
          boxShadow: selectedNodeId === n.id ? "0 0 20px rgba(255,255,255,0.3)" : undefined,
          minWidth: "100px",
          textAlign: "center" as const,
        },
      };
    });
  }, [graphNodes, selectedNodeId, highlightedNodeIds]);

  const flowEdges: Edge[] = useMemo(() => {
    return graphEdges.map((e) => ({
      id: e.id,
      source: e.sourceId,
      target: e.targetId,
      label: e.type.replace("_", " "),
      labelStyle: { fontSize: "10px", fill: "#9ca3af", fontWeight: 500 },
      labelBgStyle: { fill: "#111827", fillOpacity: 0.9 },
      labelBgPadding: [4, 2] as [number, number],
      style: {
        stroke: getEdgeColor(e.type),
        strokeWidth: highlightedEdgeIds.size === 0 ? 1.5 : highlightedEdgeIds.has(e.id) ? 3 : 0.5,
        opacity: highlightedEdgeIds.size === 0 || highlightedEdgeIds.has(e.id) ? 1 : 0.15,
      },
      markerEnd: e.bidirectional ? undefined : { type: "arrowclosed" as const, color: getEdgeColor(e.type) },
      animated: highlightedEdgeIds.has(e.id),
    }));
  }, [graphEdges, highlightedEdgeIds]);

  const [nodes, setNodes, onNodesChange] = useNodesState(flowNodes);
  const [edges, setEdges, onEdgesChange] = useEdgesState(flowEdges);

  useEffect(() => {
    setNodes(flowNodes);
  }, [flowNodes, setNodes]);

  useEffect(() => {
    setEdges(flowEdges);
  }, [flowEdges, setEdges]);

  const onNodeClick = useCallback(
    (_: React.MouseEvent, node: Node) => {
      onSelectNode(node.id === selectedNodeId ? null : node.id);
    },
    [selectedNodeId, onSelectNode],
  );

  const onPaneClick = useCallback(() => {
    onSelectNode(null);
  }, [onSelectNode]);

  const onInit = useCallback((instance: { fitView: (opts?: { padding?: number }) => void }) => {
    setRfInstance(instance);
    setTimeout(() => instance.fitView({ padding: 0.2 }), 100);
  }, []);

  return (
    <div className="h-full w-full">
      <ReactFlow
        nodes={nodes}
        edges={edges}
        onNodesChange={onNodesChange}
        onEdgesChange={onEdgesChange}
        onNodeClick={onNodeClick}
        onPaneClick={onPaneClick}
        onInit={onInit}
        fitView
        fitViewOptions={{ padding: 0.2 }}
        minZoom={0.1}
        maxZoom={3}
        proOptions={{ hideAttribution: true }}
        defaultEdgeOptions={{ type: "smoothstep" }}
      >
        <Background color="#374151" gap={20} />
        <Controls
          className="!bg-gray-800 !border-gray-700 !rounded-lg [&>button]:!bg-gray-800 [&>button]:!border-gray-700 [&>button]:!text-gray-300 [&>button:hover]:!bg-gray-700"
        />
        <MiniMap
          nodeColor={(n) => getNodeColor(n.data.type as string)}
          maskColor="rgba(0,0,0,0.7)"
          className="!bg-gray-900 !border-gray-700"
        />
      </ReactFlow>
    </div>
  );
}
