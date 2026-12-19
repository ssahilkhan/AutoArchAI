import { useValidation } from "@/hooks/useResults";
import type {
  RiskAssessmentDto,
  ArchitectureSmellDto,
  RequirementCoverageDto,
} from "@/types/results.types";
import { SectionHeader, MetricCard, SeverityBadge, ResultCard, TabEmpty } from "@/components/results";
import { Card, Loader } from "@/components";

export function ValidationTab({ projectId }: { projectId: string }) {
  const { data: report, isLoading, error } = useValidation(projectId);

  if (isLoading) return <Card><Loader text="Loading validation results..." /></Card>;
  if (error) return <Card><TabEmpty text="Failed to load validation results" /></Card>;
  if (!report) return <Card><TabEmpty text="No validation results found. Run the pipeline first." /></Card>;

  return (
    <div className="space-y-5">
      {/* Summary */}
      <Card>
        <div className="flex items-center justify-between mb-3">
          <h4 className="text-sm font-semibold text-gray-200">Validation Summary</h4>
          <span className={`inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-medium ${
            report.isValid
              ? "bg-emerald-500/10 text-emerald-400 border-emerald-500/20"
              : "bg-red-500/10 text-red-400 border-red-500/20"
          }`}>
            {report.isValid ? "Valid" : "Invalid"}
          </span>
        </div>
        <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
          <MetricCard label="Compliance Score" value={`${Math.round(report.overallComplianceScore)}%`} variant={report.overallComplianceScore >= 70 ? "success" : "warning"} />
          <MetricCard label="Risk Score" value={`${Math.round(report.riskScore)}%`} variant={report.riskScore <= 30 ? "success" : "danger"} />
          <MetricCard label="Coverage" value={`${Math.round(report.coverageScore)}%`} variant={report.coverageScore >= 60 ? "success" : "warning"} />
          <MetricCard label="Total Findings" value={report.totalFindings} />
        </div>
        <div className="mt-3 grid grid-cols-3 gap-3 sm:grid-cols-6">
          <MetricCard label="Critical" value={report.criticalCount} variant="danger" />
          <MetricCard label="High" value={report.highCount} variant="warning" />
          <MetricCard label="Medium" value={report.mediumCount} />
          <MetricCard label="Low" value={report.lowCount} />
          <MetricCard label="Info" value={report.infoCount} />
          <MetricCard label="Smells" value={report.smellCount} />
        </div>
      </Card>

      {/* Rules */}
      <Card>
        <SectionHeader title="Execution Summary" />
        <div className="mt-3 grid grid-cols-3 gap-3">
          <MetricCard label="Rules Evaluated" value={report.totalRulesEvaluated} />
          <MetricCard label="Rules Passed" value={report.totalRulesPassed} variant="success" />
          <MetricCard label="Rules Failed" value={report.totalRulesFailed} variant={report.totalRulesFailed > 0 ? "danger" : "default"} />
        </div>
        <div className="mt-3 text-xs text-gray-500">
          Execution time: {report.executionTimeMs}ms • Engine: {report.validationEngineVersion}
        </div>
      </Card>

      {/* Risks */}
      {report.risks && report.risks.length > 0 && (
        <div>
          <SectionHeader title="Risk Assessments" subtitle={`${report.risks.length} risks identified`} />
          <div className="mt-3 space-y-2">
            {report.risks.map((risk: RiskAssessmentDto, i: number) => (
              <ResultCard key={i} title={risk.riskCategory.replace("_", " ")} subtitle={`Score: ${Math.round(risk.riskScore)}%`}>
                <p className="text-sm text-gray-300">{risk.description}</p>
                <div className="mt-2 flex flex-wrap gap-3 text-xs text-gray-500">
                  <span>Impact: {risk.impact}/10</span>
                  <span>Likelihood: {risk.likelihood}/10</span>
                  <span>Affects: {risk.affectedComponents}</span>
                </div>
                <div className="mt-2 rounded border border-emerald-500/20 bg-emerald-500/5 p-2">
                  <p className="text-[11px] font-medium text-emerald-400">Mitigation</p>
                  <p className="text-xs text-gray-300">{risk.mitigation}</p>
                </div>
              </ResultCard>
            ))}
          </div>
        </div>
      )}

      {/* Smells */}
      {report.smells && report.smells.length > 0 && (
        <div>
          <SectionHeader title="Architecture Smells" subtitle={`${report.smells.length} smells detected`} />
          <div className="mt-3 space-y-2">
            {report.smells.map((smell: ArchitectureSmellDto, i: number) => (
              <ResultCard key={i} title={`${smell.smellType.replace("_", " ")} — ${smell.componentName}`}>
                <div className="flex items-center gap-2 mb-2">
                  <SeverityBadge severity={smell.severity} />
                </div>
                <p className="text-sm text-gray-300">{smell.description}</p>
                <div className="mt-2 rounded border border-gray-800 bg-gray-800/30 p-2">
                  <p className="text-[11px] font-medium text-gray-400">Evidence</p>
                  <p className="text-xs text-gray-300">{smell.evidence}</p>
                </div>
                <div className="mt-2 rounded border border-emerald-500/20 bg-emerald-500/5 p-2">
                  <p className="text-[11px] font-medium text-emerald-400">Recommended Fix</p>
                  <p className="text-xs text-gray-300">{smell.recommendedFix}</p>
                </div>
              </ResultCard>
            ))}
          </div>
        </div>
      )}

      {/* Coverage */}
      {report.coverage && report.coverage.length > 0 && (
        <div>
          <SectionHeader
            title="Requirement Coverage"
            subtitle={`${report.coverage.filter((c: RequirementCoverageDto) => c.isCovered).length}/${report.coverage.length} requirements covered`}
          />
          <div className="mt-3 space-y-2">
            {report.coverage.map((cov: RequirementCoverageDto, i: number) => (
              <div
                key={i}
                className={`flex items-start gap-3 rounded-lg border px-4 py-3 ${
                  cov.isCovered
                    ? "border-emerald-500/20 bg-emerald-500/5"
                    : "border-red-500/20 bg-red-500/5"
                }`}
              >
                <span className={`mt-0.5 h-2 w-2 shrink-0 rounded-full ${cov.isCovered ? "bg-emerald-400" : "bg-red-400"}`} />
                <div className="flex-1 min-w-0">
                  <p className="text-sm text-gray-200 truncate">{cov.requirementTitle}</p>
                  {!cov.isCovered && cov.coverageGaps.length > 0 && (
                    <p className="mt-1 text-xs text-red-400">Gaps: {cov.coverageGaps.join(", ")}</p>
                  )}
                </div>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
