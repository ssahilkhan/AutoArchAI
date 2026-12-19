import { useReducer, useCallback, useRef, useState } from "react";
import { pipelineApi } from "@/api/pipeline.api";
import {
  PIPELINE_STAGES,
  type PipelineState,
  type PipelineSummary,
} from "@/types/pipeline.types";

function initPipeline(): PipelineState {
  return {
    stages: PIPELINE_STAGES.map((s) => ({
      ...s,
      status: "waiting" as const,
      startedAt: null,
      completedAt: null,
      durationMs: null,
      error: null,
    })),
    currentStageIndex: -1,
    isRunning: false,
    isComplete: false,
    startedAt: null,
    completedAt: null,
    error: null,
    failedStageIndex: null,
  };
}

type Action =
  | { type: "START" }
  | { type: "STAGE_BEGIN"; index: number }
  | { type: "STAGE_COMPLETE"; index: number; durationMs: number }
  | { type: "STAGE_FAIL"; index: number; error: string }
  | { type: "FINISH"; durationMs: number }
  | { type: "RESET" };

function reducer(state: PipelineState, action: Action): PipelineState {
  switch (action.type) {
    case "START":
      return {
        ...initPipeline(),
        isRunning: true,
        startedAt: new Date().toISOString(),
      };
    case "STAGE_BEGIN": {
      const stages = state.stages.map((s, i) =>
        i === action.index
          ? { ...s, status: "running" as const, startedAt: new Date().toISOString() }
          : s,
      );
      return { ...state, stages, currentStageIndex: action.index };
    }
    case "STAGE_COMPLETE": {
      const stages = state.stages.map((s, i) =>
        i === action.index
          ? {
              ...s,
              status: "completed" as const,
              completedAt: new Date().toISOString(),
              durationMs: action.durationMs,
            }
          : s,
      );
      return { ...state, stages };
    }
    case "STAGE_FAIL": {
      const stages = state.stages.map((s, i) =>
        i === action.index
          ? {
              ...s,
              status: "failed" as const,
              completedAt: new Date().toISOString(),
              error: action.error,
            }
          : s,
      );
      return {
        ...state,
        stages,
        isRunning: false,
        failedStageIndex: action.index,
        error: `Stage ${state.stages[action.index].shortName} failed: ${action.error}`,
      };
    }
    case "FINISH":
      return {
        ...state,
        isRunning: false,
        isComplete: true,
        completedAt: new Date().toISOString(),
      };
    case "RESET":
      return initPipeline();
    default:
      return state;
  }
}

export function usePipeline(projectId: string, documentId: string | undefined) {
  const [state, dispatch] = useReducer(reducer, null, initPipeline);
  const [summary, setSummary] = useState<PipelineSummary | null>(null);
  const abortRef = useRef(false);
  const resultsRef = useRef<Record<string, unknown>>({});

  const run = useCallback(async () => {
    if (!documentId) return;
    abortRef.current = false;
    resultsRef.current = {};
    dispatch({ type: "START" });

    const t0 = performance.now();

    // Stage 1: RIM
    dispatch({ type: "STAGE_BEGIN", index: 0 });
    try {
      const parseRes = await pipelineApi.parse(documentId);
      if (abortRef.current) return;
      resultsRef.current.parse = parseRes.data;
      dispatch({ type: "STAGE_COMPLETE", index: 0, durationMs: parseRes.data.processingTimeMs });
    } catch (e: unknown) {
      dispatch({ type: "STAGE_FAIL", index: 0, error: extractError(e) });
      return;
    }

    // Stage 2: HRRE
    dispatch({ type: "STAGE_BEGIN", index: 1 });
    try {
      const reasonRes = await pipelineApi.reason(projectId, documentId);
      if (abortRef.current) return;
      resultsRef.current.reasoning = reasonRes.data;
      dispatch({ type: "STAGE_COMPLETE", index: 1, durationMs: reasonRes.data.processingTimeMs });
    } catch (e: unknown) {
      dispatch({ type: "STAGE_FAIL", index: 1, error: extractError(e) });
      return;
    }

    // Stage 3: ESADE
    dispatch({ type: "STAGE_BEGIN", index: 2 });
    const t3 = performance.now();
    try {
      const parseData = resultsRef.current.parse as {
        requirements?: { id: string; title: string; description: string; priority: string; type: string; confidenceScore?: number }[]
      } | undefined;

      const businessRules: string[] = [];
      const reqContext: Record<string, string> = {};
      let maxUsers = 0;

      const requirements = parseData?.requirements?.map((r) => {
        const desc = r.description ?? "";
        const type = r.type ?? "";
        const descLower = desc.toLowerCase();

        // Infer priority from type and description
        let priority = r.priority;
        if (!priority || priority === "unknown") {
          if (type.toLowerCase().includes("non_functional") || type.toLowerCase().includes("quality")) {
            if (descLower.includes("secure") || descLower.includes("perform") || descLower.includes("scalab")) {
              priority = "HIGH";
            } else {
              priority = "MEDIUM";
            }
          } else if (type.toLowerCase().includes("external")) {
            priority = "MEDIUM";
          } else {
            priority = "NORMAL";
          }
        }

        // Extract user counts
        const userMatch = descLower.match(/(\d{2,})\s*(?:concurrent\s+)?(?:users?|traffic|load)/);
        if (userMatch) {
          const count = parseInt(userMatch[1], 10);
          maxUsers = Math.max(maxUsers, count);
        }

        // Generate business rules from requirement content
        if (descLower.includes("payment") || descLower.includes("checkout") || descLower.includes("financial")) {
          if (!businessRules.includes("pci compliance")) businessRules.push("pci compliance");
        }
        if (descLower.includes("third.party") || descLower.includes("external") || descLower.includes("integration") || descLower.includes("api")) {
          if (!businessRules.includes("independent deployment")) businessRules.push("independent deployment");
        }
        if (descLower.includes("microservice") || descLower.includes("module") || descLower.includes("separate")) {
          if (!businessRules.includes("microservice")) businessRules.push("microservice");
        }
        if (descLower.includes("scalab") || descLower.includes("auto.scal") || descLower.includes("elastic")) {
          if (!businessRules.includes("auto-scaling")) businessRules.push("auto-scaling");
        }

        return { id: r.id, title: r.title ?? "", description: desc, priority, type, confidence: r.confidenceScore ?? 0 };
      });

      if (maxUsers > 0) reqContext.users = String(maxUsers);
      reqContext.teamCount = "3";

      const decisionRes = await pipelineApi.createDecisions(projectId, requirements, businessRules.length > 0 ? businessRules : undefined, reqContext);
      if (abortRef.current) return;
      resultsRef.current.decisions = decisionRes.data;
      dispatch({ type: "STAGE_COMPLETE", index: 2, durationMs: Math.round(performance.now() - t3) });
    } catch (e: unknown) {
      dispatch({ type: "STAGE_FAIL", index: 2, error: extractError(e) });
      return;
    }

    // Stage 4: IAME
    dispatch({ type: "STAGE_BEGIN", index: 3 });
    try {
      const modelRes = await pipelineApi.buildModel(projectId);
      if (abortRef.current) return;
      resultsRef.current.model = modelRes.data;
      dispatch({ type: "STAGE_COMPLETE", index: 3, durationMs: modelRes.data.processingTimeMs });
    } catch (e: unknown) {
      dispatch({ type: "STAGE_FAIL", index: 3, error: extractError(e) });
      return;
    }

    // Stage 5: ITRE
    dispatch({ type: "STAGE_BEGIN", index: 4 });
    try {
      const techRes = await pipelineApi.recommendTechnology(projectId);
      if (abortRef.current) return;
      resultsRef.current.technology = techRes.data;
      dispatch({ type: "STAGE_COMPLETE", index: 4, durationMs: techRes.data.processingTimeMs });
    } catch (e: unknown) {
      dispatch({ type: "STAGE_FAIL", index: 4, error: extractError(e) });
      return;
    }

    // Stage 6: AVCE
    dispatch({ type: "STAGE_BEGIN", index: 5 });
    try {
      const model = resultsRef.current.model as { id: string } | undefined;
      const validRes = await pipelineApi.validate(projectId, model!.id);
      if (abortRef.current) return;
      resultsRef.current.validation = validRes.data;
      dispatch({ type: "STAGE_COMPLETE", index: 5, durationMs: validRes.data.processingTimeMs });
    } catch (e: unknown) {
      dispatch({ type: "STAGE_FAIL", index: 5, error: extractError(e) });
      return;
    }

    // Stage 7: AQIE
    dispatch({ type: "STAGE_BEGIN", index: 6 });
    try {
      const vr = resultsRef.current.validation as { id: string } | undefined;
      const qualityRes = await pipelineApi.assessQuality(projectId, vr?.id);
      if (abortRef.current) return;
      resultsRef.current.quality = qualityRes.data;
      dispatch({ type: "STAGE_COMPLETE", index: 6, durationMs: qualityRes.data.processingTimeMs });
    } catch (e: unknown) {
      dispatch({ type: "STAGE_FAIL", index: 6, error: extractError(e) });
      return;
    }

    // Done
    const totalMs = Math.round(performance.now() - t0);
    dispatch({ type: "FINISH", durationMs: totalMs });

    const r = resultsRef.current;
    setSummary({
      totalDurationMs: totalMs,
      requirementsExtracted: (r.parse as Record<string, unknown>)?.requirementCount as number ?? null,
      decisionsGenerated: (r.decisions as Record<string, unknown>)?.version as number ?? null,
      modelCreated: !!r.model,
      technologiesRecommended: (r.technology as Record<string, unknown>)?.recommendationCount as number ?? null,
      validationCompleted: !!r.validation,
      qualityEvaluated: !!r.quality,
    });
  }, [projectId, documentId]);

  const retry = useCallback(() => {
    resultsRef.current = {};
    setSummary(null);
    run();
  }, [run]);

  const cancel = useCallback(() => {
    abortRef.current = true;
    dispatch({ type: "RESET" });
  }, []);

  return { state, summary, run, retry, cancel };
}

function extractError(e: unknown): string {
  if (e && typeof e === "object" && "response" in e) {
    const err = e as { response?: { data?: { message?: string } } };
    return err.response?.data?.message ?? "Unknown error";
  }
  if (e instanceof Error) return e.message;
  return "Unknown error";
}
