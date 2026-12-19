import { useState } from "react";
import { useNavigate } from "react-router-dom";
import {
  FolderIcon,
  PlusIcon,
  TrashIcon,
  MagnifyingGlassIcon,
} from "@heroicons/react/24/outline";
import { PageHeader, Button, Card, EmptyState, PageLoader, StatusBadge, ConfirmDialog } from "@/components";
import { useProjects, useDeleteProject } from "@/hooks";
import { formatDate, truncate } from "@/utils";
import { CreateProjectModal } from "@/components/CreateProjectModal";
import type { ProjectResponse } from "@/types";

const statusFilters = ["All", "DRAFT", "ACTIVE", "ARCHIVED", "COMPLETED"] as const;

export function ProjectsPage() {
  const navigate = useNavigate();
  const { data: projects, isLoading } = useProjects();
  const deleteProject = useDeleteProject();

  const [search, setSearch] = useState("");
  const [statusFilter, setStatusFilter] = useState<string>("All");
  const [showCreate, setShowCreate] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState<ProjectResponse | null>(null);

  const filtered = (projects ?? []).filter((p) => {
    const matchesSearch = p.projectName.toLowerCase().includes(search.toLowerCase());
    const matchesStatus = statusFilter === "All" || p.projectStatus === statusFilter;
    return matchesSearch && matchesStatus;
  });

  const handleDelete = async () => {
    if (!deleteTarget) return;
    await deleteProject.mutateAsync(deleteTarget.id);
    setDeleteTarget(null);
  };

  if (isLoading) {
    return <PageLoader text="Loading projects..." />;
  }

  return (
    <div>
      <PageHeader
        title="Projects"
        description="Manage your architecture projects."
        actions={
          <Button onClick={() => setShowCreate(true)}>
            <PlusIcon className="h-4 w-4" /> New Project
          </Button>
        }
      />

      <div className="mb-6 flex flex-col gap-3 sm:flex-row sm:items-center">
        <div className="relative flex-1">
          <MagnifyingGlassIcon className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-gray-500" />
          <input
            type="text"
            placeholder="Search projects..."
            aria-label="Search projects"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="w-full rounded-lg border border-gray-700 bg-gray-800 py-2 pl-10 pr-4 text-sm text-gray-100 placeholder-gray-500 focus:border-primary-500 focus:outline-none focus-visible:ring-2 focus-visible:ring-primary-500/50"
          />
        </div>
        <select
          value={statusFilter}
          onChange={(e) => setStatusFilter(e.target.value)}
          aria-label="Filter by status"
          className="rounded-lg border border-gray-700 bg-gray-800 px-3 py-2 text-sm text-gray-300 focus:border-primary-500 focus:outline-none focus-visible:ring-2 focus-visible:ring-primary-500/50"
        >
          {statusFilters.map((s) => (
            <option key={s} value={s}>{s === "All" ? "All Statuses" : s}</option>
          ))}
        </select>
      </div>

      {filtered.length === 0 ? (
        <Card>
          <EmptyState
            icon={<FolderIcon className="h-12 w-12" />}
            title={search || statusFilter !== "All" ? "No matching projects" : "No projects yet"}
            description={search || statusFilter !== "All" ? "Try adjusting your search or filters." : "Create your first project to start the AI architecture pipeline."}
            action={!search && statusFilter === "All" ? (
              <Button onClick={() => setShowCreate(true)}>
                <PlusIcon className="h-4 w-4" /> Create Project
              </Button>
            ) : undefined}
          />
        </Card>
      ) : (
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-3">
          {filtered.map((project) => (
            <Card key={project.id} className="group relative">
              <button
                onClick={() => navigate(`/projects/${project.id}`)}
                className="w-full text-left focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary-500/50 focus-visible:ring-inset rounded-lg"
              >
                <div className="mb-2 flex items-start justify-between">
                  <h3 className="text-base font-semibold text-gray-100 group-hover:text-primary-400">
                    {project.projectName}
                  </h3>
                  <StatusBadge variant={project.projectStatus === "ACTIVE" ? "success" : project.projectStatus === "COMPLETED" ? "info" : project.projectStatus === "ARCHIVED" ? "warning" : "neutral"}>
                    {project.projectStatus}
                  </StatusBadge>
                </div>
                {project.projectDescription && (
                  <p className="mb-3 text-sm text-gray-400">
                    {truncate(project.projectDescription, 120)}
                  </p>
                )}
                <p className="text-xs text-gray-600">Created {formatDate(project.createdAt)}</p>
              </button>
              <button
                onClick={(e) => { e.stopPropagation(); setDeleteTarget(project); }}
                aria-label={`Delete ${project.projectName}`}
                className="absolute bottom-3 right-3 rounded-lg p-1.5 text-gray-600 opacity-0 transition-opacity hover:bg-red-500/10 hover:text-red-400 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-red-500/50 group-hover:opacity-100"
              >
                <TrashIcon className="h-4 w-4" />
              </button>
            </Card>
          ))}
        </div>
      )}

      <CreateProjectModal open={showCreate} onClose={() => setShowCreate(false)} />

      <ConfirmDialog
        open={!!deleteTarget}
        onClose={() => setDeleteTarget(null)}
        onConfirm={handleDelete}
        title="Delete Project"
        message={`Are you sure you want to delete "${deleteTarget?.projectName}"? This action cannot be undone.`}
        confirmLabel="Delete"
        loading={deleteProject.isPending}
      />
    </div>
  );
}
