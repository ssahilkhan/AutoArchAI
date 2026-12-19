import type { PipelineSummary } from "@/types/pipeline.types";
import { Card, CardTitle } from "@/components/ui/Card";
import {
  CheckCircleIcon,
  DocumentTextIcon,
  CpuChipIcon,
  ShieldCheckIcon,
  SparklesIcon,
} from "@heroicons/react/24/outline";

export function PipelineSummaryCard({
  summary,
  onDismiss,
}: {
  summary: PipelineSummary;
  onDismiss?: () => void;
}) {
  const totalSec = (summary.totalDurationMs / 1000).toFixed(1);

  const items = [
    {
      icon: DocumentTextIcon,
      label: "Requirements Extracted",
      value: summary.requirementsExtracted?.toString() ?? "—",
      ok: summary.requirementsExtracted !== null,
    },
    {
      icon: CpuChipIcon,
      label: "Architecture Decisions Generated",
      value: summary.decisionsGenerated?.toString() ?? "—",
      ok: summary.decisionsGenerated !== null,
    },
    {
      icon: SparklesIcon,
      label: "Architecture Model Created",
      value: summary.modelCreated ? "Yes" : "No",
      ok: summary.modelCreated,
    },
    {
      icon: CpuChipIcon,
      label: "Technology Recommendations",
      value: summary.technologiesRecommended?.toString() ?? "—",
      ok: summary.technologiesRecommended !== null,
    },
    {
      icon: ShieldCheckIcon,
      label: "Validation Completed",
      value: summary.validationCompleted ? "Yes" : "No",
      ok: summary.validationCompleted,
    },
    {
      icon: CheckCircleIcon,
      label: "Quality Evaluated",
      value: summary.qualityEvaluated ? "Yes" : "No",
      ok: summary.qualityEvaluated,
    },
  ];

  return (
    <Card className="border border-emerald-500/20 bg-emerald-500/5">
      <div className="flex items-center gap-3">
        <div className="flex h-10 w-10 items-center justify-center rounded-full bg-emerald-500/10">
          <CheckCircleIcon className="h-6 w-6 text-emerald-400" />
        </div>
        <div>
          <CardTitle className="text-emerald-400">Analysis Complete</CardTitle>
          <p className="text-xs text-muted-foreground">Completed in {totalSec}s</p>
        </div>
      </div>
      <div className="mt-5 grid grid-cols-2 gap-3 sm:grid-cols-3">
        {items.map((item) => (
          <div
            key={item.label}
            className="rounded-lg border border-border bg-card/50 p-3"
          >
            <item.icon className="h-4 w-4 text-muted-foreground" />
            <p className="mt-1.5 text-xs text-muted-foreground">{item.label}</p>
            <p className="mt-0.5 text-sm font-semibold text-foreground">{item.value}</p>
          </div>
        ))}
      </div>
      {onDismiss && (
        <button
          onClick={onDismiss}
          className="mt-4 text-xs text-muted-foreground hover:text-muted-foreground transition-colors"
        >
          Dismiss
        </button>
      )}
    </Card>
  );
}
