import type { PipelineState } from "@/types/pipeline.types";
import { PipelineStage } from "./PipelineStage";
import { PipelineProgress } from "./PipelineProgress";
import { PipelineSummaryCard } from "./PipelineSummaryCard";
import type { PipelineSummary } from "@/types/pipeline.types";
import { Button } from "@/components/ui/Button";
import {
  PlayIcon,
  ArrowPathIcon,
  XMarkIcon,
  ExclamationTriangleIcon,
} from "@heroicons/react/24/outline";

interface PipelineRunnerProps {
  state: PipelineState;
  summary: PipelineSummary | null;
  onStart: () => void;
  onRetry: () => void;
  onCancel: () => void;
  showSummary: boolean;
  onDismissSummary: () => void;
}

export function PipelineRunner({
  state,
  summary,
  onStart,
  onRetry,
  onCancel,
  showSummary,
  onDismissSummary,
}: PipelineRunnerProps) {
  return (
    <div className="space-y-6">
      {/* Progress bar */}
      <PipelineProgress stages={state.stages} />

      {/* Summary card (shown when complete) */}
      {showSummary && summary && (
        <PipelineSummaryCard summary={summary} onDismiss={onDismissSummary} />
      )}

      {/* Error banner */}
      {state.error && (
        <div className="flex items-start gap-3 rounded-lg border border-red-500/20 bg-red-500/5 p-4">
          <ExclamationTriangleIcon className="h-5 w-5 shrink-0 text-red-400 mt-0.5" />
          <div className="flex-1">
            <p className="text-sm font-medium text-red-400">Pipeline Failed</p>
            <p className="mt-1 text-xs text-red-400/80">{state.error}</p>
          </div>
        </div>
      )}

      {/* Stage list */}
      <div className="space-y-3">
        {state.stages.map((stage, i) => (
          <PipelineStage key={stage.id} stage={stage} index={i} />
        ))}
      </div>

      {/* Controls */}
      <div className="flex items-center gap-3 pt-2">
        {!state.isRunning && !state.isComplete && !state.failedStageIndex && (
          <Button onClick={onStart}>
            <PlayIcon className="h-4 w-4 mr-1.5" />
            Start Analysis
          </Button>
        )}
        {state.isRunning && (
          <Button variant="secondary" onClick={onCancel}>
            <XMarkIcon className="h-4 w-4 mr-1.5" />
            Cancel
          </Button>
        )}
        {state.failedStageIndex !== null && (
          <Button onClick={onRetry}>
            <ArrowPathIcon className="h-4 w-4 mr-1.5" />
            Retry Analysis
          </Button>
        )}
        {state.isComplete && !showSummary && (
          <p className="text-sm text-emerald-400">Analysis completed successfully</p>
        )}
      </div>
    </div>
  );
}
