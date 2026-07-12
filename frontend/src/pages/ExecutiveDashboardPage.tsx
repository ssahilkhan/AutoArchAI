import { useParams, useNavigate } from "react-router-dom";
import {
  useProject,
  useRequirements,
  useDecisions,
  useArchitectureModel,
  useTechnology,
  useValidation,
  useQuality,
  useDocuments,
} from "@/hooks";
import { PageHeader, PageLoader, Button } from "@/components";
import {
  ProgressRing,
  MetricTile,
  StatusChip,
  SummarySection,
  ScoreBar,
} from "@/components/dashboard";
import {
  ArrowLeftIcon,
  DocumentTextIcon,
  CpuChipIcon,
  CubeIcon,
  CheckCircleIcon,
  SparklesIcon,
  ArrowRightIcon,
  ChartBarIcon,
  CubeTransparentIcon,
  DocumentArrowDownIcon,
} from "@heroicons/react/24/outline";

export function ExecutiveDashboardPage() {
  const { projectId } = useParams<{ projectId: string }>();
  const navigate = useNavigate();

  const { data: project, isLoading: projectLoading } = useProject(projectId);
  const { data: documents } = useDocuments(projectId);
  const { data: requirements } = useRequirements(projectId);
  const { data: decisions } = useDecisions(projectId);
  const { data: model } = useArchitectureModel(projectId);
  const { data: technology } = useTechnology(projectId);
  const { data: validation } = useValidation(projectId);
  const { data: quality } = useQuality(projectId);

  if (projectLoading) return <PageLoader text="Loading executive dashboard..." />;
  if (!project) {
    return (
      <div className="flex flex-col items-center justify-center py-20">
        <h2 className="text-xl font-semibold text-gray-300">Project not found</h2>
        <Button className="mt-4" onClick={() => navigate("/projects")}>Back to Projects</Button>
      </div>
    );
  }

  const hasData = requirements || decisions || model || technology || validation || quality;

  // Compute derived metrics
  const qualityScore = quality?.overallQualityScore ?? 0;
  const complianceScore = validation?.overallComplianceScore ?? 0;
  const riskScore = validation?.riskScore ?? 0;
  const coverageScore = validation?.coverageScore ?? 0;
  const criticalCount = validation?.criticalCount ?? 0;
  const highCount = validation?.highCount ?? 0;

  // AI Executive Summary: derive strengths, weaknesses, risks from data
  const strengths: string[] = [];
  const weaknesses: string[] = [];
  const risks: string[] = [];
  const recommendations: string[] = [];

  if (qualityScore >= 70) strengths.push("Strong overall quality score");
  if (complianceScore >= 70) strengths.push("High architecture compliance");
  if (coverageScore >= 70) strengths.push("Good requirement coverage");
  if (model?.isValid) strengths.push("Architecture model is valid");
  if (technology && technology.length >= 3) strengths.push(`${technology.length} technology recommendations generated`);

  if (qualityScore < 50) weaknesses.push("Low quality score — improvement needed");
  if (complianceScore < 50) weaknesses.push("Architecture compliance below threshold");
  if (coverageScore < 50) weaknesses.push("Low requirement coverage");
  if (validation && !validation.isValid) weaknesses.push("Validation found issues");

  if (criticalCount > 0) risks.push(`${criticalCount} critical findings require attention`);
  if (highCount > 0) risks.push(`${highCount} high-severity findings`);
  if (riskScore > 50) risks.push("Risk score is elevated");
  if (quality && quality.totalDebtItems > 0) risks.push(`${quality.totalDebtItems} technical debt items identified`);

  if (qualityScore < 70) recommendations.push("Focus on improving code quality metrics");
  if (complianceScore < 70) recommendations.push("Address architecture compliance gaps");
  if (coverageScore < 70) recommendations.push("Improve requirement coverage");
  if (criticalCount > 0) recommendations.push("Resolve critical validation findings first");
  if (quality && quality.totalRecommendations > 0) recommendations.push(`Review ${quality.totalRecommendations} quality improvement suggestions`);

  if (strengths.length === 0) strengths.push("Project is in early stages — run analysis to generate insights");
  if (weaknesses.length === 0 && hasData) weaknesses.push("No significant weaknesses detected");
  if (risks.length === 0 && hasData) risks.push("No elevated risks at this time");
  if (recommendations.length === 0 && hasData) recommendations.push("Current architecture looks healthy");

  return (
    <div>
      <PageHeader
        title="Executive Dashboard"
        description={`${project.projectName} — Complete analysis overview`}
        actions={
          <div className="flex items-center gap-2">
            <Button variant="secondary" onClick={() => navigate(`/projects/${projectId}`)}>
              <ArrowLeftIcon className="h-4 w-4 mr-1.5" />
              Project
            </Button>
            <Button onClick={() => navigate(`/projects/${projectId}/results`)}>
              <ChartBarIcon className="h-4 w-4 mr-1.5" />
              Full Results
            </Button>
            <Button variant="secondary" onClick={() => navigate(`/projects/${projectId}/export`)}>
              <DocumentArrowDownIcon className="h-4 w-4 mr-1.5" />
              Export
            </Button>
          </div>
        }
      />

      {/* Section 1: Project Summary */}
      <div className="mb-6 grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-6">
        <MetricTile label="Project" value={project.projectName} icon={<CubeTransparentIcon className="h-5 w-5" />} />
        <MetricTile label="Status" value={project.projectStatus} icon={<CheckCircleIcon className="h-5 w-5" />} variant={project.projectStatus === "ACTIVE" ? "success" : "default"} />
        <MetricTile label="Documents" value={documents?.length ?? 0} icon={<DocumentTextIcon className="h-5 w-5" />} />
        <MetricTile label="Requirements" value={requirements?.length ?? 0} icon={<DocumentTextIcon className="h-5 w-5" />} />
        <MetricTile label="Decisions" value={decisions?.length ?? 0} icon={<CpuChipIcon className="h-5 w-5" />} />
        <MetricTile label="Technologies" value={technology?.length ?? 0} icon={<SparklesIcon className="h-5 w-5" />} />
      </div>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
        {/* Left column: Architecture + Quality + Validation */}
        <div className="lg:col-span-2 space-y-6">
          {/* Section 2: Architecture Overview */}
          <SummarySection title="Architecture Overview">
            <div className="grid grid-cols-2 gap-4 sm:grid-cols-4">
              <MetricTile label="Elements" value={model?.elementCount ?? 0} icon={<CubeIcon className="h-5 w-5" />} />
              <MetricTile label="Relationships" value={model?.relationshipCount ?? 0} icon={<CpuChipIcon className="h-5 w-5" />} />
              <MetricTile label="Model Valid" value={model?.isValid ? "Yes" : "No"} variant={model?.isValid ? "success" : "danger"} />
              <MetricTile label="Validation Errors" value={model?.validationErrorCount ?? 0} variant={(model?.validationErrorCount ?? 0) > 0 ? "danger" : "success"} />
            </div>
          </SummarySection>

          {/* Section 3: Quality Summary */}
          <SummarySection title="Quality Summary">
            <div className="flex items-start gap-6">
              <div className="shrink-0">
                <ProgressRing value={qualityScore} label="Overall" size={80} strokeWidth={6} />
              </div>
              <div className="flex-1 space-y-2">
                <ScoreBar label="Maintainability" score={quality?.scoresByDimension?.MAINTAINABILITY ?? 0} />
                <ScoreBar label="Security" score={quality?.scoresByDimension?.SECURITY ?? 0} />
                <ScoreBar label="Performance" score={quality?.scoresByDimension?.PERFORMANCE_READINESS ?? 0} />
                <ScoreBar label="Scalability" score={quality?.scoresByDimension?.SCALABILITY ?? 0} />
                <ScoreBar label="Technical Debt" score={quality ? Math.max(0, 100 - quality.totalDebtItems * 10) : 0} />
              </div>
            </div>
          </SummarySection>

          {/* Section 4: Validation Summary */}
          <SummarySection title="Validation Summary">
            <div className="flex items-start gap-6">
              <div className="shrink-0">
                <ProgressRing value={complianceScore} label="Compliance" size={80} strokeWidth={6} />
              </div>
              <div className="flex-1 space-y-2">
                <ScoreBar label="Compliance" score={complianceScore} />
                <ScoreBar label="Coverage" score={coverageScore} />
                <div className="grid grid-cols-2 gap-3 pt-2">
                  <div className="rounded-lg border border-gray-800 bg-gray-800/50 p-2">
                    <p className="text-[10px] text-gray-600">Risk Score</p>
                    <p className={`text-sm font-bold ${riskScore > 50 ? "text-red-400" : riskScore > 30 ? "text-amber-400" : "text-emerald-400"}`}>
                      {Math.round(riskScore)}%
                    </p>
                  </div>
                  <div className="rounded-lg border border-gray-800 bg-gray-800/50 p-2">
                    <p className="text-[10px] text-gray-600">Total Findings</p>
                    <p className="text-sm font-bold text-gray-200">{validation?.totalFindings ?? 0}</p>
                  </div>
                  <div className="rounded-lg border border-gray-800 bg-gray-800/50 p-2">
                    <p className="text-[10px] text-gray-600">Critical Issues</p>
                    <p className={`text-sm font-bold ${criticalCount > 0 ? "text-red-400" : "text-emerald-400"}`}>{criticalCount}</p>
                  </div>
                  <div className="rounded-lg border border-gray-800 bg-gray-800/50 p-2">
                    <p className="text-[10px] text-gray-600">Warnings</p>
                    <p className={`text-sm font-bold ${highCount > 0 ? "text-amber-400" : "text-gray-200"}`}>{highCount}</p>
                  </div>
                </div>
              </div>
            </div>
          </SummarySection>

          {/* Section 5: Technology Summary */}
          <SummarySection title="Technology Summary">
            {technology && technology.length > 0 ? (
              <div className="space-y-3">
                <div className="flex flex-wrap gap-2">
                  {technology.slice(0, 6).map((t) => (
                    <StatusChip
                      key={t.id}
                      label={t.technologyName}
                      color={t.confidence >= 0.8 ? "green" : t.confidence >= 0.6 ? "blue" : "amber"}
                    />
                  ))}
                  {technology.length > 6 && (
                    <StatusChip label={`+${technology.length - 6} more`} color="gray" />
                  )}
                </div>
                <div className="grid grid-cols-3 gap-3">
                  <div className="rounded-lg border border-gray-800 bg-gray-800/50 p-2 text-center">
                    <p className="text-lg font-bold text-gray-200">{technology.length}</p>
                    <p className="text-[10px] text-gray-600">Total</p>
                  </div>
                  <div className="rounded-lg border border-gray-800 bg-gray-800/50 p-2 text-center">
                    <p className="text-lg font-bold text-gray-200">
                      {technology.reduce((sum, t) => sum + (t.alternatives?.length ?? 0), 0)}
                    </p>
                    <p className="text-[10px] text-gray-600">Alternatives</p>
                  </div>
                  <div className="rounded-lg border border-gray-800 bg-gray-800/50 p-2 text-center">
                    <p className="text-lg font-bold text-emerald-400">
                      {validation?.technologyCheckCount ?? 0}
                    </p>
                    <p className="text-[10px] text-gray-600">Compatible</p>
                  </div>
                </div>
              </div>
            ) : (
              <p className="text-sm text-gray-500">No technology recommendations available</p>
            )}
          </SummarySection>
        </div>

        {/* Right column: AI Summary */}
        <div className="space-y-6">
          {/* Section 6: AI Executive Summary */}
          <SummarySection title="AI Executive Summary">
            <div className="space-y-4">
              <SummaryBlock title="Strengths" items={strengths} color="green" />
              <SummaryBlock title="Weaknesses" items={weaknesses} color="red" />
              <SummaryBlock title="Risks" items={risks} color="amber" />
              <SummaryBlock title="Recommendations" items={recommendations} color="blue" />
            </div>
          </SummarySection>

          {/* Quick links */}
          <SummarySection title="Quick Actions">
            <div className="space-y-2">
              <QuickLink label="View Requirements" count={requirements?.length} onClick={() => navigate(`/projects/${projectId}/results`)} />
              <QuickLink label="Architecture Studio" onClick={() => navigate(`/projects/${projectId}/architecture-studio`)} />
              <QuickLink label="Run Pipeline" onClick={() => navigate(`/projects/${projectId}/pipeline`)} />
              <QuickLink label="Upload Documents" onClick={() => navigate(`/projects/${projectId}/documents`)} />
            </div>
          </SummarySection>
        </div>
      </div>
    </div>
  );
}

function SummaryBlock({
  title,
  items,
  color,
}: {
  title: string;
  items: string[];
  color: "green" | "red" | "amber" | "blue";
}) {
  const dot = { green: "bg-emerald-400", red: "bg-red-400", amber: "bg-amber-400", blue: "bg-blue-400" }[color];
  const text = { green: "text-emerald-400", red: "text-red-400", amber: "text-amber-400", blue: "text-blue-400" }[color];
  return (
    <div>
      <p className={`text-xs font-medium ${text}`}>{title}</p>
      <ul className="mt-1 space-y-1">
        {items.map((item, i) => (
          <li key={i} className="flex items-start gap-2 text-xs text-gray-400">
            <span className={`mt-1 h-1.5 w-1.5 shrink-0 rounded-full ${dot}`} />
            {item}
          </li>
        ))}
      </ul>
    </div>
  );
}

function QuickLink({
  label,
  count,
  onClick,
}: {
  label: string;
  count?: number;
  onClick: () => void;
}) {
  return (
    <button
      onClick={onClick}
      className="flex w-full items-center justify-between rounded-lg border border-gray-800 bg-gray-800/50 px-3 py-2 text-left transition-colors hover:border-gray-700 hover:bg-gray-800"
    >
      <span className="text-sm text-gray-300">{label}</span>
      <div className="flex items-center gap-2">
        {count !== undefined && <span className="text-xs text-gray-600">{count}</span>}
        <ArrowRightIcon className="h-3.5 w-3.5 text-gray-600" />
      </div>
    </button>
  );
}
