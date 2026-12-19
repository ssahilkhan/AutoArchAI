import { useState } from "react";
import { useTechnology } from "@/hooks/useResults";
import type { TechnologyRecommendationDto, TechnologyAlternativeDto } from "@/types/results.types";
import { MetricCard, ScoreBadge, ConfidenceBadge, ResultCard, TabEmpty } from "@/components/results";
import { Card, Loader } from "@/components";

const catColor: Record<string, string> = {
  PROGRAMMING_LANGUAGE: "text-blue-400 bg-blue-500/10 border-blue-500/20",
  FRAMEWORK: "text-purple-400 bg-purple-500/10 border-purple-500/20",
  DATABASE: "text-amber-400 bg-amber-500/10 border-amber-500/20",
  ORM: "text-teal-400 bg-teal-500/10 border-teal-500/20",
  CLOUD_PROVIDER: "text-emerald-400 bg-emerald-500/10 border-emerald-500/20",
  CONTAINER_PLATFORM: "text-cyan-400 bg-cyan-500/10 border-cyan-500/20",
  TESTING_FRAMEWORK: "text-pink-400 bg-pink-500/10 border-pink-500/20",
  BUILD_TOOL: "text-orange-400 bg-orange-500/10 border-orange-500/20",
  CI_CD: "text-red-400 bg-red-500/10 border-red-500/20",
  FRONTEND: "text-sky-400 bg-sky-500/10 border-sky-500/20",
  MESSAGING: "text-yellow-400 bg-yellow-500/10 border-yellow-500/20",
  CACHING: "text-lime-400 bg-lime-500/10 border-lime-500/20",
  API_GATEWAY: "text-violet-400 bg-violet-500/10 border-violet-500/20",
  AUTHENTICATION: "text-rose-400 bg-rose-500/10 border-rose-500/20",
  MONITORING: "text-indigo-400 bg-indigo-500/10 border-indigo-500/20",
  LOGGING: "text-fuchsia-400 bg-fuchsia-500/10 border-fuchsia-500/20",
  SEARCH_ENGINE: "text-cyan-400 bg-cyan-500/10 border-cyan-500/20",
};

function catBadge(cat: string) {
  return catColor[cat] || "text-muted-foreground bg-gray-500/10 border-gray-500/20";
}

export function TechnologyTab({ projectId }: { projectId: string }) {
  const { data, isLoading, error } = useTechnology(projectId);
  const [expandedId, setExpandedId] = useState<string | null>(null);

  if (isLoading) return <Card><Loader text="Loading technology recommendations..." /></Card>;
  if (error) return <Card><TabEmpty text="Failed to load technology recommendations" /></Card>;
  if (!data || data.length === 0) return <Card><TabEmpty text="No technology recommendations found. Run the pipeline first." /></Card>;

  const categories = [...new Set(data.map((t) => t.category))];

  return (
    <div className="space-y-4">
      <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
        <MetricCard label="Total Recommendations" value={data.length} />
        <MetricCard label="Categories" value={categories.length} />
        <MetricCard label="Avg Confidence" value={`${Math.round(data.reduce((s, t) => s + t.confidence, 0) / data.length * 100)}%`} />
        <MetricCard
          label="With Alternatives"
          value={data.filter((t) => t.alternatives && t.alternatives.length > 0).length}
        />
      </div>

      <div className="space-y-3">
        {data.map((t) => (
          <TechCard key={t.id} tech={t} expanded={expandedId === t.id} onToggle={() => setExpandedId(expandedId === t.id ? null : t.id)} />
        ))}
      </div>
    </div>
  );
}

function TechCard({
  tech: t,
  expanded,
  onToggle,
}: {
  tech: TechnologyRecommendationDto;
  expanded: boolean;
  onToggle: () => void;
}) {
  return (
    <ResultCard title={t.technologyName} subtitle={t.category.replace("_", " ")}>
      <div className="space-y-3">
        <div className="flex flex-wrap items-center gap-2">
          <span className={`inline-flex items-center rounded-full border px-2 py-0.5 text-[11px] font-medium ${catBadge(t.category)}`}>
            {t.category.replace("_", " ")}
          </span>
          <ScoreBadge score={t.confidence * 100} />
          <ConfidenceBadge value={t.confidence} />
          <span className="text-[11px] text-muted-foreground">v{t.version}</span>
        </div>

        <div className="rounded-lg border border-border bg-muted/50 p-3">
          <p className="text-xs font-medium text-muted-foreground">Reason</p>
          <p className="mt-1 text-sm text-muted-foreground">{t.reason}</p>
        </div>

        {/* Explanation */}
        {t.explanation && (
          <div className="space-y-2">
            <div className="rounded-lg border border-border bg-card/30 p-3">
              <p className="text-xs font-medium text-emerald-400">Why this technology</p>
              <p className="mt-1 text-sm text-muted-foreground">{t.explanation.why}</p>
            </div>
            {t.explanation.whyNot && (
              <div className="rounded-lg border border-border bg-card/30 p-3">
                <p className="text-xs font-medium text-red-400">Why not alternatives</p>
                <p className="mt-1 text-sm text-muted-foreground">{t.explanation.whyNot}</p>
              </div>
            )}
            {t.explanation.tradeOffs && (
              <div className="rounded-lg border border-border bg-card/30 p-3">
                <p className="text-xs font-medium text-amber-400">Trade-offs</p>
                <p className="mt-1 text-sm text-muted-foreground">{t.explanation.tradeOffs}</p>
              </div>
            )}
          </div>
        )}

        {/* Scores */}
        <div className="flex flex-wrap gap-3">
          {t.ruleMatchScore !== null && <ScoreRow label="Rule Match" value={t.ruleMatchScore} />}
          {t.architectureConsistencyScore !== null && <ScoreRow label="Arch Consistency" value={t.architectureConsistencyScore} />}
          {t.requirementConfidenceScore !== null && <ScoreRow label="Req Confidence" value={t.requirementConfidenceScore} />}
          {t.decisionConfidenceScore !== null && <ScoreRow label="Decision Confidence" value={t.decisionConfidenceScore} />}
          {t.aiAgreementScore !== null && <ScoreRow label="AI Agreement" value={t.aiAgreementScore} />}
        </div>

        {/* Alternatives */}
        {t.alternatives && t.alternatives.length > 0 && (
          <div>
            <button onClick={onToggle} className="text-xs text-primary-400 hover:text-primary-300">
              {expanded ? "Hide" : "Show"} {t.alternatives.length} alternatives
            </button>
            {expanded && (
              <div className="mt-2 space-y-2">
                {t.alternatives.map((alt: TechnologyAlternativeDto) => (
                  <div key={alt.id} className="rounded-lg border border-border bg-card/30 p-3">
                    <div className="flex items-center gap-2">
                      <span className="text-xs text-muted-foreground">#{alt.rank}</span>
                      <span className="text-sm font-medium text-foreground">{alt.technologyName}</span>
                      <ScoreBadge score={alt.confidence * 100} />
                    </div>
                    <p className="mt-1 text-xs text-muted-foreground">{alt.whenToChoose}</p>
                    <div className="mt-2 grid grid-cols-2 gap-2">
                      <div>
                        <p className="text-[11px] font-medium text-emerald-400">Pros</p>
                        <p className="text-xs text-muted-foreground whitespace-pre-wrap">{alt.pros}</p>
                      </div>
                      <div>
                        <p className="text-[11px] font-medium text-red-400">Cons</p>
                        <p className="text-xs text-muted-foreground whitespace-pre-wrap">{alt.cons}</p>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}
      </div>
    </ResultCard>
  );
}

function ScoreRow({ label, value }: { label: string; value: number }) {
  return (
    <div className="text-center">
      <p className="text-[10px] text-muted-foreground">{label}</p>
      <ScoreBadge score={value * 100} />
    </div>
  );
}
