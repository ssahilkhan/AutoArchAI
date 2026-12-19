import type { PipelineStageStatus } from "@/types/pipeline.types";
import { StatusBadge } from "@/components/ui/StatusBadge";

const variantMap: Record<PipelineStageStatus, "success" | "warning" | "danger" | "neutral"> = {
  waiting: "neutral",
  running: "warning",
  completed: "success",
  failed: "danger",
};

const labelMap: Record<PipelineStageStatus, string> = {
  waiting: "Waiting",
  running: "Running",
  completed: "Completed",
  failed: "Failed",
};

export function StageStatusBadge({ status }: { status: PipelineStageStatus }) {
  return <StatusBadge variant={variantMap[status]}>{labelMap[status]}</StatusBadge>;
}
