export type PipelineStageStatus = "waiting" | "running" | "completed" | "failed";

export interface PipelineStageResult {
  id: string;
  name: string;
  shortName: string;
  status: PipelineStageStatus;
  startedAt: string | null;
  completedAt: string | null;
  durationMs: number | null;
  error: string | null;
}

export interface PipelineState {
  stages: PipelineStageResult[];
  currentStageIndex: number;
  isRunning: boolean;
  isComplete: boolean;
  startedAt: string | null;
  completedAt: string | null;
  error: string | null;
  failedStageIndex: number | null;
}

export interface PipelineSummary {
  totalDurationMs: number;
  requirementsExtracted: number | null;
  decisionsGenerated: number | null;
  modelCreated: boolean;
  technologiesRecommended: number | null;
  validationCompleted: boolean;
  qualityEvaluated: boolean;
}

export const PIPELINE_STAGES: { id: string; name: string; shortName: string }[] = [
  { id: "rim",  name: "Requirement Intelligence",           shortName: "RIM" },
  { id: "hrre", name: "Hybrid Requirement Reasoning",       shortName: "HRRE" },
  { id: "esade", name: "Architecture Decisions",             shortName: "ESADE" },
  { id: "iame", name: "Intelligent Architecture Modeling",  shortName: "IAME" },
  { id: "itre", name: "Technology Recommendation",          shortName: "ITRE" },
  { id: "avce", name: "Architecture Validation",            shortName: "AVCE" },
  { id: "aqie", name: "Architecture Quality Intelligence",  shortName: "AQIE" },
];
