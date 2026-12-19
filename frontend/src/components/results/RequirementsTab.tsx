import { useState } from "react";
import { useRequirements } from "@/hooks/useResults";
import type { RequirementDto } from "@/types/results.types";
import { MetricCard, ConfidenceBadge, ResultCard, TabEmpty } from "@/components/results";
import { SearchBox, Card, Loader } from "@/components";
import { FunnelIcon } from "@heroicons/react/24/outline";

const typeColors: Record<string, string> = {
  FUNCTIONAL: "text-blue-400 bg-blue-500/10 border-blue-500/20",
  NON_FUNCTIONAL: "text-purple-400 bg-purple-500/10 border-purple-500/20",
  BUSINESS_RULE: "text-amber-400 bg-amber-500/10 border-amber-500/20",
  CONSTRAINT: "text-red-400 bg-red-500/10 border-red-500/20",
  ACTOR: "text-teal-400 bg-teal-500/10 border-teal-500/20",
};

const priorityColors: Record<string, string> = {
  CRITICAL: "text-red-400",
  HIGH: "text-orange-400",
  MEDIUM: "text-amber-400",
  LOW: "text-blue-400",
};

export function RequirementsTab({ projectId }: { projectId: string }) {
  const { data, isLoading, error } = useRequirements(projectId);
  const [search, setSearch] = useState("");
  const [typeFilter, setTypeFilter] = useState("ALL");

  if (isLoading) return <Card><Loader text="Loading requirements..." /></Card>;
  if (error) return <Card><TabEmpty text="Failed to load requirements" /></Card>;
  if (!data || data.length === 0) return <Card><TabEmpty text="No requirements found. Run the pipeline first." /></Card>;

  const types = ["ALL", ...new Set(data.map((r) => r.requirementType))];
  const filtered = data.filter((r) => {
    const matchSearch =
      !search ||
      r.title.toLowerCase().includes(search.toLowerCase()) ||
      r.description.toLowerCase().includes(search.toLowerCase()) ||
      r.requirementIdentifier.toLowerCase().includes(search.toLowerCase());
    const matchType = typeFilter === "ALL" || r.requirementType === typeFilter;
    return matchSearch && matchType;
  });

  const functional = data.filter((r) => r.requirementType === "FUNCTIONAL").length;
  const nonFunctional = data.filter((r) => r.requirementType === "NON_FUNCTIONAL").length;

  return (
    <div className="space-y-4">
      <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
        <MetricCard label="Total" value={data.length} />
        <MetricCard label="Functional" value={functional} />
        <MetricCard label="Non-Functional" value={nonFunctional} />
        <MetricCard label="Avg Confidence" value={`${Math.round(data.reduce((s, r) => s + r.confidenceScore, 0) / data.length)}%`} />
      </div>

      <div className="flex flex-col gap-3 sm:flex-row sm:items-center">
        <SearchBox placeholder="Search requirements..." onSearch={setSearch} className="flex-1" />
        <div className="flex items-center gap-1">
          <FunnelIcon className="h-4 w-4 text-muted-foreground" />
          {types.map((t) => (
            <button
              key={t}
              onClick={() => setTypeFilter(t)}
              className={`rounded px-2 py-1 text-xs transition-colors ${
                typeFilter === t
                  ? "bg-primary-600 text-white"
                  : "text-muted-foreground hover:bg-muted"
              }`}
            >
              {t === "ALL" ? "All" : t.replace("_", " ")}
            </button>
          ))}
        </div>
      </div>

      <div className="space-y-2">
        {filtered.map((req) => (
          <RequirementRow key={req.id} req={req} />
        ))}
      </div>
    </div>
  );
}

function RequirementRow({ req }: { req: RequirementDto }) {
  const typeClass = typeColors[req.requirementType] || typeColors.FUNCTIONAL;
  return (
    <ResultCard title={`${req.requirementIdentifier}: ${req.title}`} subtitle={req.description.slice(0, 120)}>
      <div className="flex flex-wrap items-center gap-2">
        <span className={`inline-flex items-center rounded-full border px-2 py-0.5 text-[11px] font-medium ${typeClass}`}>
          {req.requirementType.replace("_", " ")}
        </span>
        <span className={`text-xs font-medium ${priorityColors[req.priority] || "text-muted-foreground"}`}>
          {req.priority}
        </span>
        <ConfidenceBadge value={req.confidenceScore} />
        <span className="text-[11px] text-muted-foreground">•</span>
        <span className="text-[11px] text-muted-foreground">Status: {req.status}</span>
        {req.pageNumber && (
          <span className="text-[11px] text-muted-foreground">p.{req.pageNumber}</span>
        )}
      </div>
      {req.keywords.length > 0 && (
        <div className="mt-2 flex flex-wrap gap-1">
          {req.keywords.slice(0, 5).map((k) => (
            <span key={k.id} className="rounded bg-muted px-1.5 py-0.5 text-[10px] text-muted-foreground">
              {k.keyword}
            </span>
          ))}
        </div>
      )}
    </ResultCard>
  );
}
