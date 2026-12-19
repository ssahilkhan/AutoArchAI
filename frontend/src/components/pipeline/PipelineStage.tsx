import type { PipelineStageResult } from "@/types/pipeline.types";
import { StageStatusBadge } from "./StageStatusBadge";
import {
  CheckCircleIcon,
  XCircleIcon,
  ArrowPathIcon,
} from "@heroicons/react/24/outline";

export function PipelineStage({ stage, index }: { stage: PipelineStageResult; index: number }) {
  const isActive = stage.status === "running";
  const isCompleted = stage.status === "completed";
  const isFailed = stage.status === "failed";
  const isWaiting = stage.status === "waiting";

  return (
    <div
      className={`
        relative flex items-center gap-4 rounded-lg border px-5 py-4 transition-all duration-300
        ${isActive ? "border-primary-500/50 bg-primary-500/5 shadow-lg shadow-primary-500/5" : ""}
        ${isCompleted ? "border-emerald-500/20 bg-emerald-500/5" : ""}
        ${isFailed ? "border-red-500/20 bg-red-500/5" : ""}
        ${isWaiting ? "border-border bg-card/30" : ""}
      `}
    >
      {/* Step number / status icon */}
      <div className="relative flex h-10 w-10 shrink-0 items-center justify-center">
        {isCompleted ? (
          <CheckCircleIcon className="h-10 w-10 text-emerald-400" />
        ) : isFailed ? (
          <XCircleIcon className="h-10 w-10 text-red-400" />
        ) : isActive ? (
          <ArrowPathIcon className="h-10 w-10 text-primary-400 animate-spin" />
        ) : (
          <span className="flex h-10 w-10 items-center justify-center rounded-full border border-border bg-muted text-sm font-semibold text-muted-foreground">
            {index + 1}
          </span>
        )}
      </div>

      {/* Info */}
      <div className="flex-1 min-w-0">
        <div className="flex items-center gap-2">
          <span className="text-sm font-medium text-foreground">{stage.name}</span>
          <span className="rounded bg-muted px-1.5 py-0.5 text-[10px] font-mono text-muted-foreground">
            {stage.shortName}
          </span>
        </div>
        {stage.error && (
          <p className="mt-1 text-xs text-red-400 truncate">{stage.error}</p>
        )}
        {!stage.error && isActive && (
          <p className="mt-1 text-xs text-primary-400 animate-pulse">Processing...</p>
        )}
        {!stage.error && !isActive && isWaiting && (
          <p className="mt-1 text-xs text-muted-foreground">Waiting for previous stage</p>
        )}
      </div>

      {/* Right side */}
      <div className="flex flex-col items-end gap-1">
        <StageStatusBadge status={stage.status} />
        {stage.durationMs !== null && (
          <span className="text-[11px] text-muted-foreground">{formatDuration(stage.durationMs)}</span>
        )}
      </div>
    </div>
  );
}

function formatDuration(ms: number): string {
  if (ms < 1000) return `${ms}ms`;
  return `${(ms / 1000).toFixed(1)}s`;
}
