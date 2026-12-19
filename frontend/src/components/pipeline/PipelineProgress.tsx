import type { PipelineStageResult } from "@/types/pipeline.types";

export function PipelineProgress({ stages }: { stages: PipelineStageResult[] }) {
  const completed = stages.filter((s) => s.status === "completed").length;
  const failed = stages.filter((s) => s.status === "failed").length;
  const total = stages.length;
  const percent = Math.round((completed / total) * 100);

  return (
    <div className="w-full">
      <div className="mb-2 flex items-center justify-between text-xs">
        <span className="text-muted-foreground">
          {completed} of {total} stages
        </span>
        <span className={failed > 0 ? "text-red-400" : "text-muted-foreground"}>
          {percent}%
        </span>
      </div>
      <div className="h-2 w-full overflow-hidden rounded-full bg-muted">
        <div
          className={`
            h-full rounded-full transition-all duration-500 ease-out
            ${failed > 0 ? "bg-red-500" : "bg-primary-500"}
          `}
          style={{ width: `${percent}%` }}
        />
      </div>
    </div>
  );
}
