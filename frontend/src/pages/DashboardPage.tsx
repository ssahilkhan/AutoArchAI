import { useNavigate } from "react-router-dom";
import {
  FolderIcon,
  DocumentIcon,
  CpuChipIcon,
  CheckCircleIcon,
  PlusIcon,
  ArrowRightIcon,
} from "@heroicons/react/24/outline";
import { Card, CardTitle, PageHeader, Button, PageLoader, EmptyState } from "@/components";
import { useProjects, useCurrentUser } from "@/hooks";
import { useAuthStore } from "@/store";
import { formatDate } from "@/utils";

const pipelineStages = [
  "Document Upload",
  "Requirement Extraction",
  "AI Reasoning",
  "Architecture Decisions",
  "Technology Recommendations",
  "Validation",
  "Quality Assessment",
];

export function DashboardPage() {
  const navigate = useNavigate();
  const user = useAuthStore((s) => s.user);
  const { data: projects, isLoading: projectsLoading } = useProjects();
  useCurrentUser();

  const recentProjects = projects?.slice(0, 5) ?? [];
  const projectCount = projects?.length ?? 0;

  const stats = [
    { label: "Total Projects", value: projectCount.toString(), icon: FolderIcon, color: "text-primary-400" },
    { label: "Documents", value: "—", icon: DocumentIcon, color: "text-blue-400" },
    { label: "AI Analyses", value: "—", icon: CpuChipIcon, color: "text-purple-400" },
    { label: "Validations", value: "—", icon: CheckCircleIcon, color: "text-green-400" },
  ];

  if (projectsLoading) {
    return <PageLoader text="Loading dashboard..." />;
  }

  return (
    <div>
      <PageHeader
        title={`Welcome, ${user?.firstName ?? "there"}`}
        description="Your intelligent architecture platform at a glance."
        actions={
          <Button onClick={() => navigate("/projects")}>
            <PlusIcon className="h-4 w-4" /> New Project
          </Button>
        }
      />

      <div className="mb-6 grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
        {stats.map((stat) => (
          <Card key={stat.label}>
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm text-gray-400">{stat.label}</p>
                <p className="mt-1 text-2xl font-bold text-gray-100">{stat.value}</p>
              </div>
              <stat.icon className={`h-8 w-8 ${stat.color}`} />
            </div>
          </Card>
        ))}
      </div>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
        <Card>
          <CardTitle>AI Pipeline</CardTitle>
          <p className="mb-4 text-sm text-gray-400">Upload a document to start the pipeline.</p>
          <div className="space-y-3">
            {pipelineStages.map((name, i) => (
              <div key={name} className="flex items-center gap-3">
                <span className="flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-gray-800 text-xs font-medium text-gray-400">
                  {i + 1}
                </span>
                <span className="flex-1 text-sm text-gray-300">{name}</span>
                <span className="text-xs text-gray-600">Pending</span>
              </div>
            ))}
          </div>
        </Card>

        <Card>
          <div className="mb-4 flex items-center justify-between">
            <CardTitle>Recent Projects</CardTitle>
            {projectCount > 0 && (
              <button
                onClick={() => navigate("/projects")}
                className="flex items-center gap-1 text-sm text-primary-400 hover:text-primary-300 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary-500/50 rounded"
              >
                View all <ArrowRightIcon className="h-4 w-4" />
              </button>
            )}
          </div>

          {recentProjects.length === 0 ? (
            <EmptyState
              icon={<FolderIcon className="h-10 w-10" />}
              title="No projects yet"
              description="Create your first project to get started."
              action={
                <Button size="sm" onClick={() => navigate("/projects")}>
                  <PlusIcon className="h-4 w-4" /> Create Project
                </Button>
              }
            />
          ) : (
            <div className="space-y-3">
              {recentProjects.map((project) => (
                <button
                  key={project.id}
                  onClick={() => navigate(`/projects/${project.id}`)}
                  className="flex w-full items-center justify-between rounded-lg border border-gray-800 bg-gray-800/50 p-3 text-left transition-colors hover:border-gray-700 hover:bg-gray-800 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary-500/50"
                >
                  <div className="min-w-0 flex-1">
                    <p className="truncate text-sm font-medium text-gray-200">{project.projectName}</p>
                    <p className="mt-0.5 text-xs text-gray-500">
                      {project.projectStatus} · {formatDate(project.createdAt)}
                    </p>
                  </div>
                  <ArrowRightIcon className="h-4 w-4 shrink-0 text-gray-600" />
                </button>
              ))}
            </div>
          )}
        </Card>
      </div>
    </div>
  );
}
