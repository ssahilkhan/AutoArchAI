import { useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { useProject } from "@/hooks";
import { PageHeader, PageLoader, Button, ErrorState } from "@/components";
import { ArrowLeftIcon, DocumentArrowDownIcon } from "@heroicons/react/24/outline";
import { RequirementsTab } from "@/components/results/RequirementsTab";
import { DecisionsTab } from "@/components/results/DecisionsTab";
import { ArchitectureModelTab } from "@/components/results/ModelTab";
import { TechnologyTab } from "@/components/results/TechnologyTab";
import { ValidationTab } from "@/components/results/ValidationTab";
import { QualityTab } from "@/components/results/QualityTab";

const tabs = [
  { id: "requirements", label: "Requirements" },
  { id: "decisions", label: "Decisions" },
  { id: "model", label: "Architecture" },
  { id: "technology", label: "Technology" },
  { id: "validation", label: "Validation" },
  { id: "quality", label: "Quality" },
] as const;

type TabId = (typeof tabs)[number]["id"];

export function ResultsPage() {
  const { projectId } = useParams<{ projectId: string }>();
  const navigate = useNavigate();
  const { data: project, isLoading } = useProject(projectId);
  const [activeTab, setActiveTab] = useState<TabId>("requirements");

  if (isLoading) return <PageLoader text="Loading project..." />;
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
        title={`Results — ${project.projectName}`}
        description="Browse analysis results from the AI pipeline"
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

      {/* Tab bar */}
      <div role="tablist" aria-label="Results sections" className="mb-6 flex gap-1 overflow-x-auto rounded-lg border border-gray-800 bg-gray-900 p-1">
        {tabs.map((tab) => (
          <button
            key={tab.id}
            role="tab"
            aria-selected={activeTab === tab.id}
            aria-controls={`tabpanel-${tab.id}`}
            id={`tab-${tab.id}`}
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

      {/* Tab content */}
      <div role="tabpanel" id={`tabpanel-${activeTab}`} aria-labelledby={`tab-${activeTab}`}>
        {activeTab === "requirements" && <RequirementsTab projectId={projectId!} />}
        {activeTab === "decisions" && <DecisionsTab projectId={projectId!} />}
        {activeTab === "model" && <ArchitectureModelTab projectId={projectId!} />}
        {activeTab === "technology" && <TechnologyTab projectId={projectId!} />}
        {activeTab === "validation" && <ValidationTab projectId={projectId!} />}
        {activeTab === "quality" && <QualityTab projectId={projectId!} />}
      </div>
    </div>
  );
}
