import { useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { useProject } from "@/hooks";
import { PageHeader, PageLoader, Button, ErrorState } from "@/components";
import { DecisionsTab } from "@/components/results/DecisionsTab";
import { ArchitectureModelTab } from "@/components/results/ModelTab";
import { ArrowLeftIcon, ArrowsPointingOutIcon } from "@heroicons/react/24/outline";

const tabs = [
  { id: "decisions", label: "Decisions" },
  { id: "model", label: "Architecture Model" },
] as const;

type TabId = (typeof tabs)[number]["id"];

export function ArchitecturePage() {
  const { projectId } = useParams<{ projectId: string }>();
  const navigate = useNavigate();
  const { data: project, isLoading } = useProject(projectId);
  const [activeTab, setActiveTab] = useState<TabId>("decisions");

  if (isLoading) return <PageLoader text="Loading architecture..." />;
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
        title={`Architecture — ${project.projectName}`}
        description="Architecture decisions and system model"
        actions={
          <div className="flex items-center gap-2">
            <Button variant="secondary" onClick={() => navigate(`/projects/${projectId}/architecture-studio`)}>
              <ArrowsPointingOutIcon className="h-4 w-4 mr-1.5" />
              Visualization
            </Button>
            <Button variant="secondary" onClick={() => navigate(`/projects/${projectId}`)}>
              <ArrowLeftIcon className="h-4 w-4 mr-1.5" />
              Back to Project
            </Button>
          </div>
        }
      />

      <div role="tablist" aria-label="Architecture sections" className="mb-6 flex gap-1 rounded-lg border border-gray-800 bg-gray-900 p-1">
        {tabs.map((tab) => (
          <button
            key={tab.id}
            role="tab"
            aria-selected={activeTab === tab.id}
            onClick={() => setActiveTab(tab.id)}
            className={`whitespace-nowrap rounded-md px-4 py-2 text-sm font-medium transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary-500/50 ${
              activeTab === tab.id
                ? "bg-primary-600 text-white"
                : "text-gray-400 hover:bg-gray-800 hover:text-gray-200"
            }`}
          >
            {tab.label}
          </button>
        ))}
      </div>

      {activeTab === "decisions" && <DecisionsTab projectId={projectId!} />}
      {activeTab === "model" && <ArchitectureModelTab projectId={projectId!} />}
    </div>
  );
}
