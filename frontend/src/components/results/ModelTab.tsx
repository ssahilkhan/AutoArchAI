import { useArchitectureModel } from "@/hooks/useResults";
import type { ArchitectureElementDto } from "@/types/results.types";
import { SectionHeader, MetricCard, ResultCard, TabEmpty } from "@/components/results";
import { Card, Loader, StatusBadge, Button } from "@/components";
import { useNavigate } from "react-router-dom";
import { ArrowsPointingOutIcon } from "@heroicons/react/24/outline";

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

const relColor: Record<string, string> = {
  DEPENDS_ON: "text-muted-foreground",
  IMPLEMENTS: "text-emerald-400",
  CONTAINS: "text-blue-400",
  CALLS: "text-purple-400",
  USES: "text-amber-400",
  EXTENDS: "text-teal-400",
  COMPOSES: "text-cyan-400",
  DELEGATES: "text-pink-400",
  NOTIFIES: "text-orange-400",
};

export function ArchitectureModelTab({ projectId }: { projectId: string }) {
  const { data: model, isLoading, error } = useArchitectureModel(projectId);
  const navigate = useNavigate();

  if (isLoading) return <Card><Loader text="Loading architecture model..." /></Card>;
  if (error) return <Card><TabEmpty text="Failed to load architecture model" /></Card>;
  if (!model) return <Card><TabEmpty text="No architecture model found. Run the pipeline first." /></Card>;

  const elementsByType = model.elements.reduce((acc, e) => {
    (acc[e.elementType] = acc[e.elementType] || []).push(e);
    return acc;
  }, {} as Record<string, ArchitectureElementDto[]>);

  const getElementName = (id: string) =>
    model.elements.find((e) => e.id === id)?.name ?? id.slice(0, 8);

  return (
    <div className="space-y-5">
      {/* Model header */}
      <Card>
        <div className="flex items-center justify-between">
          <div>
            <h4 className="text-sm font-semibold text-foreground">{model.modelName}</h4>
            <p className="text-xs text-muted-foreground">{model.description}</p>
          </div>
          <div className="flex items-center gap-2">
            <StatusBadge variant={model.isValid ? "success" : "danger"}>
              {model.isValid ? "Valid" : "Invalid"}
            </StatusBadge>
            <Button size="sm" onClick={() => navigate(`/projects/${projectId}/architecture-studio`)}>
              <ArrowsPointingOutIcon className="h-3.5 w-3.5 mr-1" />
              Open Visualization
            </Button>
          </div>
        </div>
        <div className="mt-3 grid grid-cols-2 gap-3 sm:grid-cols-4">
          <MetricCard label="Elements" value={model.elementCount} />
          <MetricCard label="Relationships" value={model.relationshipCount} />
          <MetricCard label="Version" value={model.version} />
          <MetricCard label="Errors" value={model.validationErrorCount} variant={model.validationErrorCount > 0 ? "danger" : "default"} />
        </div>
      </Card>

      {/* Elements by type */}
      <SectionHeader title="Architecture Elements" subtitle={`${model.elements.length} elements across ${Object.keys(elementsByType).length} types`} />
      {Object.entries(elementsByType).map(([type, elements]) => (
        <div key={type}>
          <div className="mb-2 flex items-center gap-2">
            <span className={`inline-flex items-center rounded-full border px-2 py-0.5 text-[11px] font-medium ${typeColor[type] || "text-muted-foreground bg-gray-500/10 border-gray-500/20"}`}>
              {type}
            </span>
            <span className="text-[11px] text-muted-foreground">{elements.length}</span>
          </div>
          <div className="space-y-2 pl-2">
            {elements.map((el) => (
              <ResultCard key={el.id} title={el.name} subtitle={el.description.slice(0, 100)}>
                {el.attributes && Object.keys(el.attributes).length > 0 && (
                  <div className="mt-2 flex flex-wrap gap-1">
                    {Object.entries(el.attributes).map(([k, v]) => (
                      <span key={k} className="rounded bg-muted px-1.5 py-0.5 text-[10px] text-muted-foreground">
                        {k}: {v}
                      </span>
                    ))}
                  </div>
                )}
              </ResultCard>
            ))}
          </div>
        </div>
      ))}

      {/* Relationships */}
      <SectionHeader title="Relationships" subtitle={`${model.relationships.length} relationships`} />
      <div className="space-y-2">
        {model.relationships.map((rel) => (
          <div key={rel.id} className="flex items-center gap-3 rounded-lg border border-border bg-card/30 px-4 py-3">
            <span className="text-sm text-muted-foreground">{getElementName(rel.sourceElementId)}</span>
            <span className={`text-xs font-mono ${relColor[rel.relationshipType] || "text-muted-foreground"}`}>
              →{rel.isBidirectional ? "↔" : "→"} {rel.relationshipType.replace("_", " ")}
            </span>
            <span className="text-sm text-muted-foreground">{getElementName(rel.targetElementId)}</span>
            {rel.description && (
              <span className="ml-auto text-[11px] text-muted-foreground truncate max-w-[200px]">{rel.description}</span>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
