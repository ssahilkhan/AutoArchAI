import { useParams, useNavigate } from "react-router-dom";
import { useProject } from "@/hooks";
import { PageHeader, PageLoader, Button, ErrorState } from "@/components";
import { ArrowLeftIcon, ArrowRightIcon, PresentationChartLineIcon, ChartBarIcon } from "@heroicons/react/24/outline";
import { Card, CardTitle } from "@/components";

export function ReportsPage() {
  const { projectId } = useParams<{ projectId: string }>();
  const navigate = useNavigate();
  const { data: project, isLoading } = useProject(projectId);

  if (isLoading) return <PageLoader text="Loading reports..." />;
  if (!project) {
    return (
      <ErrorState
        title="Project not found"
        description="This project may have been deleted or you don't have access."
        onRetry={() => navigate("/projects")}
      />
    );
  }

  const reportLinks = [
    {
      title: "Executive Dashboard",
      description: "High-level overview with AI-generated insights, quality scores, and validation summary.",
      icon: <PresentationChartLineIcon className="h-5 w-5 text-purple-400" />,
      onClick: () => navigate(`/projects/${projectId}/executive-dashboard`),
    },
    {
      title: "Full Results",
      description: "Detailed tabbed view of requirements, decisions, architecture model, technology, validation, and quality.",
      icon: <ChartBarIcon className="h-5 w-5 text-blue-400" />,
      onClick: () => navigate(`/projects/${projectId}/results`),
    },
    {
      title: "Export Center",
      description: "Download reports in JSON, YAML, Markdown, or HTML format.",
      icon: <ArrowRightIcon className="h-5 w-5 text-emerald-400" />,
      onClick: () => navigate(`/projects/${projectId}/export`),
    },
  ];

  return (
    <div>
      <PageHeader
        title={`Reports — ${project.projectName}`}
        description="Access analysis reports and download exports"
        actions={
          <Button variant="secondary" onClick={() => navigate(`/projects/${projectId}`)}>
            <ArrowLeftIcon className="h-4 w-4 mr-1.5" />
            Back to Project
          </Button>
        }
      />

      <div className="grid grid-cols-1 gap-4 md:grid-cols-3">
        {reportLinks.map((report) => (
          <button
            key={report.title}
            onClick={report.onClick}
            className="rounded-xl border border-gray-800 bg-gray-900 p-6 text-left transition-colors hover:border-gray-700 hover:bg-gray-800/50 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary-500/50"
          >
            <div className="mb-3">{report.icon}</div>
            <h3 className="text-base font-semibold text-gray-200">{report.title}</h3>
            <p className="mt-1 text-sm text-gray-400">{report.description}</p>
            <div className="mt-4 flex items-center gap-1 text-sm text-primary-400">
              Open <ArrowRightIcon className="h-3.5 w-3.5" />
            </div>
          </button>
        ))}
      </div>

      <Card className="mt-6">
        <CardTitle>Available Report Types</CardTitle>
        <div className="mt-4 space-y-3">
          <ReportRow type="Requirements Report" formats="JSON, YAML" description="All extracted requirements with metadata, keywords, and confidence scores" />
          <ReportRow type="Decisions Report" formats="JSON, YAML" description="Architecture decisions with reasoning, priorities, and conflict resolutions" />
          <ReportRow type="Architecture Model" formats="JSON, YAML" description="System model with elements, relationships, and validation status" />
          <ReportRow type="Technology Recommendations" formats="JSON, YAML" description="Technology stack recommendations with alternatives and explanations" />
          <ReportRow type="Validation Report" formats="JSON, YAML, Markdown, HTML" description="Compliance scores, risk assessments, smells, and requirement coverage" />
          <ReportRow type="Quality Report" formats="JSON, YAML, Markdown, HTML" description="Quality dimensions, technical debt items, and improvement recommendations" />
        </div>
      </Card>
    </div>
  );
}

function ReportRow({ type, formats, description }: { type: string; formats: string; description: string }) {
  return (
    <div className="flex items-center justify-between rounded-lg border border-gray-800 bg-gray-800/50 px-4 py-3">
      <div className="min-w-0 flex-1">
        <p className="text-sm font-medium text-gray-200">{type}</p>
        <p className="text-xs text-gray-500">{description}</p>
      </div>
      <span className="ml-4 shrink-0 rounded bg-gray-800 px-2 py-0.5 text-[11px] text-gray-400">{formats}</span>
    </div>
  );
}
