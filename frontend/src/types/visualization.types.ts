export interface GraphNodeDto {
  id: string;
  type: string;
  name: string;
  description: string;
  inDegree: number;
  outDegree: number;
  attributes: Record<string, string> | null;
}

export interface GraphEdgeDto {
  id: string;
  sourceId: string;
  targetId: string;
  type: string;
  bidirectional: boolean;
  description: string;
  metadata: Record<string, string> | null;
}

export interface ArchitectureGraphDto {
  modelId: string;
  nodes: GraphNodeDto[];
  edges: GraphEdgeDto[];
  nodeCount: number;
  edgeCount: number;
  nodesByType: Record<string, number>;
  edgesByType: Record<string, number>;
}
