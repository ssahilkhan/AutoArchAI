import { useDecisions } from "@/hooks/useResults";
import type { ArchitectureDecisionDto } from "@/types/results.types";
import { MetricCard, ConfidenceBadge, SeverityBadge, ResultCard, TabEmpty } from "@/components/results";
import { Card, Loader } from "@/components";

export function DecisionsTab({ projectId }: { projectId: string }) {
  const { data, isLoading, error } = useDecisions(projectId);

  if (isLoading) return <Card><Loader text="Loading decisions..." /></Card>;
  if (error) return <Card><TabEmpty text="Failed to load decisions" /></Card>;
  if (!data || data.length === 0) return <Card><TabEmpty text="No decisions found. Run the pipeline first." /></Card>;

  return (
    <div className="space-y-4">
      <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
        <MetricCard label="Total Decisions" value={data.length} />
        <MetricCard
          label="Avg Confidence"
          value={`${Math.round(data.reduce((s, d) => s + d.confidence, 0) / data.length * 100)}%`}
        />
        <MetricCard label="Priority High" value={data.filter((d) => d.priority === "HIGH").length} />
        <MetricCard label="With Conflicts" value={data.filter((d) => d.conflictResolutionNote).length} />
      </div>

      <div className="space-y-3">
        {data.map((d) => (
          <DecisionCard key={d.id} decision={d} />
        ))}
      </div>
    </div>
  );
}

function DecisionCard({ decision: d }: { decision: ArchitectureDecisionDto }) {
  return (
    <ResultCard title={`${d.decisionId}: ${d.decisionName}`} subtitle={`Version ${d.version}`}>
      <div className="space-y-3">
        <div className="flex flex-wrap items-center gap-2">
          <SeverityBadge severity={d.priority} />
          <ConfidenceBadge value={d.confidence} />
          <span className="text-[11px] text-muted-foreground">Status: {d.status}</span>
          {d.conflictResolutionNote && (
            <span className="inline-flex items-center rounded bg-amber-500/10 px-2 py-0.5 text-[11px] text-amber-400 border border-amber-500/20">
              Has Conflict Resolution
            </span>
          )}
        </div>

        <div className="rounded-lg border border-border bg-muted/50 p-3">
          <p className="text-xs font-medium text-muted-foreground">Reason</p>
          <p className="mt-1 text-sm text-muted-foreground">{d.reason}</p>
        </div>

        {d.supportingRequirements && (
          <FieldBlock label="Supporting Requirements" value={d.supportingRequirements} />
        )}
        {d.supportingRules && (
          <FieldBlock label="Supporting Rules" value={d.supportingRules} />
        )}
        {d.supportingAiObservation && (
          <FieldBlock label="AI Observations" value={d.supportingAiObservation} />
        )}
        {d.conflictResolutionNote && (
          <FieldBlock label="Conflict Resolution" value={d.conflictResolutionNote} highlight />
        )}
      </div>
    </ResultCard>
  );
}

function FieldBlock({ label, value, highlight }: { label: string; value: string; highlight?: boolean }) {
  return (
    <div className={`rounded-lg border p-3 ${highlight ? "border-amber-500/20 bg-amber-500/5" : "border-border bg-card/30"}`}>
      <p className="text-xs font-medium text-muted-foreground">{label}</p>
      <p className="mt-1 text-sm text-muted-foreground whitespace-pre-wrap">{value}</p>
    </div>
  );
}
