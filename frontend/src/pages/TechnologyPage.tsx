import { useParams, useNavigate } from "react-router-dom";
import { useProject } from "@/hooks";
import { PageHeader, PageLoader, Button, ErrorState } from "@/components";
import { TechnologyTab } from "@/components/results/TechnologyTab";
import { ArrowLeftIcon, DocumentArrowDownIcon } from "@heroicons/react/24/outline";

export function TechnologyPage() {
  const { projectId } = useParams<{ projectId: string }>();
  const navigate = useNavigate();
  const { data: project, isLoading } = useProject(projectId);

  if (isLoading) return <PageLoader text="Loading technology recommendations..." />;
  if (!project) {
    return (
      <ErrorState
        title="Project not found"
        description="This project may have been deleted or you don't have access."
        onRetry={() => navigate("/projects")}
      />
    );
  }

  return (
    <div>
      <PageHeader
        title={`Technology — ${project.projectName}`}
        description="AI-driven technology stack recommendations"
        actions={
          <div className="flex items-center gap-2">
            <Button variant="secondary" onClick={() => navigate(`/projects/${projectId}/export`)}>
              <DocumentArrowDownIcon className="h-4 w-4 mr-1.5" />
              Export
            </Button>
            <Button variant="secondary" onClick={() => navigate(`/projects/${projectId}`)}>
              <ArrowLeftIcon className="h-4 w-4 mr-1.5" />
              Back to Project
            </Button>
          </div>
        }
      />
      <TechnologyTab projectId={projectId!} />
    </div>
  );
}
