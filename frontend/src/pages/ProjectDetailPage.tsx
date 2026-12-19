import { useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import {
  PencilIcon,
  TrashIcon,
  CalendarIcon,
  UserIcon,
  PlayIcon,
  ChartBarIcon,
  PresentationChartLineIcon,
  DocumentArrowDownIcon,
} from "@heroicons/react/24/outline";
import { PageHeader, Card, CardTitle, StatusBadge, Button, PageLoader, ConfirmDialog, ErrorState } from "@/components";
import { useProject, useDeleteProject, useDocuments, useRequirements, useDecisions, useArchitectureModel, useTechnology, useValidation, useQuality } from "@/hooks";
import { formatDate } from "@/utils";
import { EditProjectModal } from "@/components/EditProjectModal";

const pipelineStages = [
  "Documents",
  "Requirements",
  "Decisions",
  "Architecture Model",
  "Technology",
  "Validation",
  "Quality",
];

export function ProjectDetailPage() {
  const { projectId } = useParams<{ projectId: string }>();
  const navigate = useNavigate();
  const { data: project, isLoading, error } = useProject(projectId);
  const { data: documents } = useDocuments(projectId);
  const { data: requirements } = useRequirements(projectId);
  const { data: decisions } = useDecisions(projectId);
  const { data: model } = useArchitectureModel(projectId);
  const { data: technology } = useTechnology(projectId);
  const { data: validation } = useValidation(projectId);
  const { data: quality } = useQuality(projectId);
  const deleteProject = useDeleteProject();
  const [showEdit, setShowEdit] = useState(false);
  const [showDelete, setShowDelete] = useState(false);

  const handleDelete = async () => {
    if (!projectId) return;
    await deleteProject.mutateAsync(projectId);
    navigate("/projects");
  };

  if (isLoading) {
    return <PageLoader text="Loading project..." />;
  }

  if (error || !project) {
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
        title={project.projectName}
        description={project.projectDescription || "No description"}
        actions={
          <div className="flex flex-wrap items-center gap-2">
            {documents && documents.length > 0 ? (
              <Button onClick={() => navigate(`/projects/${projectId}/pipeline`)}>
                <PlayIcon className="h-4 w-4 mr-1" /> Analyze
              </Button>
            ) : (
              <div className="group relative">
                <Button disabled aria-describedby="analyze-tooltip">
                  <PlayIcon className="h-4 w-4 mr-1" /> Analyze
                </Button>
                <div id="analyze-tooltip" role="tooltip" className="pointer-events-none absolute right-0 top-full z-10 mt-1 hidden w-64 rounded-lg border border-gray-700 bg-gray-800 p-2 text-xs text-gray-400 shadow-lg group-hover:block">
                  Upload an SRS document before running analysis.
                </div>
              </div>
            )}
            <Button variant="secondary" onClick={() => navigate(`/projects/${projectId}/results`)}>
              <ChartBarIcon className="h-4 w-4 mr-1" /> Results
            </Button>
            <Button variant="secondary" onClick={() => navigate(`/projects/${projectId}/executive-dashboard`)}>
              <PresentationChartLineIcon className="h-4 w-4 mr-1" /> Dashboard
            </Button>
            <Button variant="secondary" onClick={() => navigate(`/projects/${projectId}/export`)}>
              <DocumentArrowDownIcon className="h-4 w-4 mr-1" /> Export
            </Button>
            <Button variant="secondary" onClick={() => setShowEdit(true)}>
              <PencilIcon className="h-4 w-4" /> Edit
            </Button>
            <Button variant="danger" onClick={() => setShowDelete(true)}>
              <TrashIcon className="h-4 w-4" /> Delete
            </Button>
          </div>
        }
      />

      <div className="mb-6 grid grid-cols-2 gap-4 text-sm sm:grid-cols-4">
        <Card padding>
          <p className="text-gray-400">Status</p>
          <StatusBadge
            variant={project.projectStatus === "ACTIVE" ? "success" : project.projectStatus === "COMPLETED" ? "info" : project.projectStatus === "ARCHIVED" ? "warning" : "neutral"}
            className="mt-1"
          >
            {project.projectStatus}
          </StatusBadge>
        </Card>
        <Card padding>
          <p className="text-gray-400">Created</p>
          <div className="mt-1 flex items-center gap-1 text-gray-200">
            <CalendarIcon className="h-4 w-4 text-gray-500" />
            {formatDate(project.createdAt)}
          </div>
        </Card>
        <Card padding>
          <p className="text-gray-400">Updated</p>
          <div className="mt-1 flex items-center gap-1 text-gray-200">
            <CalendarIcon className="h-4 w-4 text-gray-500" />
            {formatDate(project.updatedAt)}
          </div>
        </Card>
        <Card padding>
          <p className="text-gray-400">Owner</p>
          <div className="mt-1 flex items-center gap-1 text-gray-200">
            <UserIcon className="h-4 w-4 text-gray-500" />
            You
          </div>
        </Card>
      </div>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
        <Card className="lg:col-span-2">
          <CardTitle>Pipeline Progress</CardTitle>
          <div className="mt-4 space-y-3">
            {pipelineStages.map((stage, i) => {
              const stageComplete = (() => {
                switch (i) {
                  case 0: return (documents?.length ?? 0) > 0;
                  case 1: return (requirements?.length ?? 0) > 0;
                  case 2: return (decisions?.length ?? 0) > 0;
                  case 3: return model != null;
                  case 4: return (technology?.length ?? 0) > 0;
                  case 5: return validation != null;
                  case 6: return quality != null;
                  default: return false;
                }
              })();
              return (
                <div key={stage} className="flex items-center gap-3">
                  <span className={`flex h-6 w-6 shrink-0 items-center justify-center rounded-full text-xs ${
                    stageComplete ? "bg-emerald-500/10 text-emerald-400" : "bg-gray-800 text-gray-400"
                  }`}>
                    {stageComplete ? "✓" : i + 1}
                  </span>
                  {i === 0 && projectId ? (
                    <button
                      onClick={() => navigate(`/projects/${projectId}/documents`)}
                      className="flex-1 text-sm text-primary-400 hover:text-primary-300 text-left"
                    >
                      {stage}
                    </button>
                  ) : (
                    <span className="flex-1 text-sm text-gray-300">{stage}</span>
                  )}
                  {stageComplete ? (
                    <StatusBadge variant="success">Done</StatusBadge>
                  ) : (
                    <StatusBadge variant="neutral">Pending</StatusBadge>
                  )}
                </div>
              );
            })}
          </div>
        </Card>
        <Card>
          <CardTitle>Quick Stats</CardTitle>
          <div className="mt-4 space-y-4">
            {[
              ["Documents", documents?.length?.toString() ?? "0"],
              ["Requirements", requirements?.length?.toString() ?? "0"],
              ["Decisions", decisions?.length?.toString() ?? "0"],
              ["Technologies", technology?.length?.toString() ?? "0"],
            ].map(([label, value]) => (
              <div key={label} className="flex justify-between text-sm">
                <span className="text-gray-400">{label}</span>
                <span className="font-medium text-gray-200">{value}</span>
              </div>
            ))}
          </div>
        </Card>
      </div>

      <EditProjectModal open={showEdit} onClose={() => setShowEdit(false)} project={project} />

      <ConfirmDialog
        open={showDelete}
        onClose={() => setShowDelete(false)}
        onConfirm={handleDelete}
        title="Delete Project"
        message={`Are you sure you want to delete "${project.projectName}"? This will permanently remove all project data. This action cannot be undone.`}
        confirmLabel="Delete"
        loading={deleteProject.isPending}
      />
    </div>
  );
}
