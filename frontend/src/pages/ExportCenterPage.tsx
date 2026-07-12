import { useParams, useNavigate } from "react-router-dom";
import { useProject } from "@/hooks";
import { useExport } from "@/hooks/useExport";
import { PageHeader, PageLoader, Button, EmptyState } from "@/components";
import { ExportCard, HistoryTable } from "@/components/export";
import { EXPORT_CONFIGS } from "@/types/export.types";
import type { ExportFormat } from "@/types/export.types";
import {
  ArrowRightIcon,
  DocumentArrowDownIcon,
  ExclamationTriangleIcon,
  PresentationChartLineIcon,
} from "@heroicons/react/24/outline";

export function ExportCenterPage() {
  const { projectId } = useParams<{ projectId: string }>();
  const navigate = useNavigate();
  const { data: project, isLoading: projectLoading } = useProject(projectId);
  const { history, loading, error, progress, runExport, clearError } = useExport(projectId);

  const handleExport = async (type: (typeof EXPORT_CONFIGS)[number]["type"], format: ExportFormat) => {
    try {
      await runExport(type, format);
    } catch {
      // error is surfaced via hook state
    }
  };

  if (projectLoading) return <PageLoader text="Loading export center..." />;
  if (!project) {
    return (
      <div className="flex flex-col items-center justify-center py-20">
        <h2 className="text-xl font-semibold text-gray-300">Project not found</h2>
        <Button className="mt-4" onClick={() => navigate("/projects")}>Back to Projects</Button>
      </div>
    );
  }

  return (
    <div>
      <PageHeader
        title="Export Center"
        description={`${project.projectName} — Download analysis reports in multiple formats`}
        actions={
          <div className="flex items-center gap-2">
            <Button variant="secondary" onClick={() => navigate(`/projects/${projectId}/executive-dashboard`)}>
              <PresentationChartLineIcon className="h-4 w-4 mr-1.5" />
              Dashboard
            </Button>
            <Button variant="secondary" onClick={() => navigate(`/projects/${projectId}/results`)}>
              <ArrowRightIcon className="h-4 w-4 mr-1.5" />
              Results
            </Button>
          </div>
        }
      />

      {/* Error banner */}
      {error && (
        <div role="alert" aria-live="assertive" className="mb-6 flex items-center gap-3 rounded-xl border border-red-500/20 bg-red-500/10 px-4 py-3">
          <ExclamationTriangleIcon className="h-5 w-5 shrink-0 text-red-400" />
          <p className="flex-1 text-sm text-red-300">{error}</p>
          <button onClick={clearError} aria-label="Dismiss error" className="text-xs text-red-400 hover:text-red-300 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-red-500/50 rounded">Dismiss</button>
        </div>
      )}

      {/* Export cards grid */}
      <div className="mb-6 grid grid-cols-1 gap-4 md:grid-cols-2">
        {EXPORT_CONFIGS.map((config) => (
          <ExportCard
            key={config.type}
            config={config}
            onExport={(fmt) => handleExport(config.type, fmt)}
            loading={loading}
            activeFormat={progress?.type === config.type ? progress.format : null}
          />
        ))}
      </div>

      {/* Preview hint */}
      <div className="mb-6 rounded-xl border border-gray-800 bg-gray-900/50 px-5 py-4">
        <div className="flex items-start gap-3">
          <DocumentArrowDownIcon className="h-5 w-5 shrink-0 text-gray-500" />
          <div>
            <p className="text-sm text-gray-300">How exports work</p>
            <p className="mt-1 text-xs text-gray-500 leading-relaxed">
              Click any format badge above to download a report. The backend generates the content in
              the selected format and returns it as a file. JSON and YAML are available for all report
              types. Markdown and HTML are available for validation and quality reports.
            </p>
          </div>
        </div>
      </div>

      {/* History */}
      <HistoryTable entries={history} />

      {/* Empty state for history */}
      {history.length === 0 && (
        <EmptyState
          icon={<DocumentArrowDownIcon className="h-10 w-10" />}
          title="No exports yet"
          description="Click a format badge above to generate and download your first report."
          className="mt-6"
        />
      )}
    </div>
  );
}
