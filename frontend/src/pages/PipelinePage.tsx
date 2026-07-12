import { useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { usePipeline, useDocuments } from "@/hooks";
import { useProject } from "@/hooks";
import { PipelineRunner } from "@/components/pipeline";
import { PageHeader, PageLoader, Button, Card } from "@/components";
import {
  DocumentTextIcon,
  ArrowLeftIcon,
  ChartBarIcon,
} from "@heroicons/react/24/outline";

export function PipelinePage() {
  const { projectId } = useParams<{ projectId: string }>();
  const navigate = useNavigate();
  const { data: project, isLoading: projectLoading } = useProject(projectId);
  const { data: documents, isLoading: docsLoading } = useDocuments(projectId);

  const firstDoc = documents?.[0];
  const { state, summary, run, retry, cancel } = usePipeline(
    projectId!,
    firstDoc?.id,
  );
  const [showSummary, setShowSummary] = useState(false);

  const handleDismissSummary = () => {
    setShowSummary(false);
  };

  if (projectLoading || docsLoading) {
    return <PageLoader text="Loading project..." />;
  }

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
        title="AI Pipeline Analysis"
        description={`${project.projectName} — Run the complete architecture analysis pipeline`}
        actions={
          <Button variant="secondary" onClick={() => navigate(`/projects/${projectId}`)}>
            <ArrowLeftIcon className="h-4 w-4 mr-1.5" />
            Back to Project
          </Button>
        }
      />

      {/* Document info card */}
      <Card className="mb-6">
        <div className="flex items-center gap-3">
          <DocumentTextIcon className="h-5 w-5 text-gray-400" />
          <div>
            <p className="text-sm font-medium text-gray-200">
              {firstDoc ? firstDoc.originalFilename : "No document found"}
            </p>
            <p className="text-xs text-gray-500">
              {firstDoc
                ? "Document will be parsed and analyzed through all 7 pipeline stages"
                : "Upload an SRS document to this project before running analysis"}
            </p>
          </div>
        </div>
      </Card>

      {/* Pipeline runner */}
      {firstDoc ? (
        <>
          <PipelineRunner
            state={state}
            summary={summary}
            onStart={run}
            onRetry={retry}
            onCancel={cancel}
            showSummary={showSummary && state.isComplete}
            onDismissSummary={handleDismissSummary}
          />
          {state.isComplete && (
            <Button onClick={() => navigate(`/projects/${projectId}/results`)} className="mt-4">
              <ChartBarIcon className="h-4 w-4 mr-1.5" />
              View Results
            </Button>
          )}
        </>
      ) : (
        <Card className="flex flex-col items-center justify-center py-12">
          <DocumentTextIcon className="h-12 w-12 text-gray-700" />
          <p className="mt-4 text-sm text-gray-400">
            Upload an SRS document before running analysis.
          </p>
          <Button
            className="mt-4"
            onClick={() => navigate(`/projects/${projectId}/documents`)}
          >
            Go to Documents
          </Button>
        </Card>
      )}
    </div>
  );
}
