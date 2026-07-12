import { useQuality } from "@/hooks/useResults";
import type {
  QualityDimensionScoreDto,
  TechnicalDebtItemDto,
  QualityRecommendationDto,
} from "@/types/results.types";
import { SectionHeader, MetricCard, ScoreBadge, SeverityBadge, ResultCard, TabEmpty } from "@/components/results";
import { Card, Loader } from "@/components";

function scoreVariant(score: number): "success" | "warning" | "danger" {
  if (score >= 70) return "success";
  if (score >= 40) return "warning";
  return "danger";
}

function dimLabel(dim: string) {
  return dim
    .replace(/_/g, " ")
    .toLowerCase()
    .replace(/\b\w/g, (c) => c.toUpperCase());
}

export function QualityTab({ projectId }: { projectId: string }) {
  const { data, isLoading, error } = useQuality(projectId);

  if (isLoading) return <Card><Loader text="Loading quality evaluation..." /></Card>;
  if (error) return <Card><TabEmpty text="Failed to load quality evaluation" /></Card>;
  if (!data) return <Card><TabEmpty text="No quality evaluation found. Run the pipeline first." /></Card>;

  return (
    <div className="space-y-5">
      {/* Overall */}
      <Card>
        <div className="flex items-center justify-between mb-3">
          <h4 className="text-sm font-semibold text-gray-200">Quality Overview</h4>
          <span className={`inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-medium ${
            data.evaluationStatus === "COMPLETED"
              ? "bg-emerald-500/10 text-emerald-400 border-emerald-500/20"
              : "bg-amber-500/10 text-amber-400 border-amber-500/20"
          }`}>
            {data.evaluationStatus}
          </span>
        </div>
        <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
          <MetricCard label="Overall Quality Score" value={`${Math.round(data.overallQualityScore)}%`} variant={scoreVariant(data.overallQualityScore)} />
          <MetricCard label="Dimensions Evaluated" value={data.totalDimensionsEvaluated} />
          <MetricCard label="Recommendations" value={data.totalRecommendations} />
          <MetricCard label="Debt Items" value={data.totalDebtItems} variant={data.totalDebtItems > 0 ? "warning" : "default"} />
        </div>
        <div className="mt-3 text-xs text-gray-500">
          Execution time: {(data.executionTimeMs / 1000).toFixed(1)}s
        </div>
      </Card>

      {/* Dimension Scores */}
      {data.dimensionScores.length > 0 && (
        <div>
          <SectionHeader title="Dimension Scores" subtitle={`${data.dimensionScores.length} quality dimensions`} />
          <div className="mt-3 grid grid-cols-1 gap-2 sm:grid-cols-2">
            {data.dimensionScores.map((dim: QualityDimensionScoreDto) => (
              <div key={dim.dimension} className="flex items-center gap-3 rounded-lg border border-gray-800 bg-gray-900/50 px-4 py-3">
                <div className="flex-1 min-w-0">
                  <p className="text-sm text-gray-200">{dimLabel(dim.dimension)}</p>
                  <p className="text-[11px] text-gray-600">Weight: {Math.round(dim.weight * 100)}%</p>
                </div>
                <ScoreBadge score={dim.rawScore} />
                <div className="w-20">
                  <div className="h-1.5 w-full rounded-full bg-gray-800">
                    <div
                      className={`h-full rounded-full ${
                        dim.rawScore >= 70 ? "bg-emerald-500" : dim.rawScore >= 40 ? "bg-amber-500" : "bg-red-500"
                      }`}
                      style={{ width: `${dim.rawScore}%` }}
                    />
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Technical Debt */}
      {data.debtItems.length > 0 && (
        <div>
          <SectionHeader title="Technical Debt" subtitle={`${data.debtItems.length} debt items identified`} />
          <div className="mt-3 space-y-2">
            {data.debtItems.map((debt: TechnicalDebtItemDto, i: number) => (
              <ResultCard key={i} title={debt.title} subtitle={debt.debtCategory.replace("_", " ")}>
                <div className="flex items-center gap-2 mb-2">
                  <SeverityBadge severity={debt.severity} />
                  <span className="text-[11px] text-gray-500">
                    Effort: ~{Math.round(debt.estimatedEffortHours)}h • Impact: {debt.impact}/10
                  </span>
                </div>
                <p className="text-sm text-gray-300">{debt.description}</p>
                {debt.affectedComponents.length > 0 && (
                  <div className="mt-2 flex flex-wrap gap-1">
                    {debt.affectedComponents.map((c) => (
                      <span key={c} className="rounded bg-gray-800 px-1.5 py-0.5 text-[10px] text-gray-500">{c}</span>
                    ))}
                  </div>
                )}
                <div className="mt-2 rounded border border-emerald-500/20 bg-emerald-500/5 p-2">
                  <p className="text-[11px] font-medium text-emerald-400">Recommendation</p>
                  <p className="text-xs text-gray-300">{debt.recommendation}</p>
                </div>
              </ResultCard>
            ))}
          </div>
        </div>
      )}

      {/* Recommendations */}
      {data.recommendations.length > 0 && (
        <div>
          <SectionHeader title="Quality Recommendations" subtitle={`${data.recommendations.length} improvement suggestions`} />
          <div className="mt-3 space-y-2">
            {data.recommendations.map((rec: QualityRecommendationDto, i: number) => (
              <ResultCard key={i} title={rec.title}>
                <div className="flex items-center gap-2 mb-2">
                  <SeverityBadge severity={rec.priority} />
                  <span className="text-[11px] text-gray-500">Expected improvement: {Math.round(rec.expectedImprovement)}%</span>
                </div>
                <p className="text-sm text-gray-300">{rec.description}</p>
                <div className="mt-2 rounded border border-gray-800 bg-gray-800/30 p-2">
                  <p className="text-[11px] font-medium text-gray-400">Reason</p>
                  <p className="text-xs text-gray-300">{rec.reason}</p>
                </div>
                {rec.affectedDimensions.length > 0 && (
                  <div className="mt-2 flex flex-wrap gap-1">
                    {rec.affectedDimensions.map((d) => (
                      <span key={d} className="rounded bg-blue-500/10 px-1.5 py-0.5 text-[10px] text-blue-400 border border-blue-500/20">
                        {dimLabel(d)}
                      </span>
                    ))}
                  </div>
                )}
              </ResultCard>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
