import {
  FolderIcon,
  DocumentIcon,
  CpuChipIcon,
  CheckCircleIcon,
  PlusIcon,
} from "@heroicons/react/24/outline";
import { Link } from "react-router-dom";
import { Card, CardTitle, PageHeader, Button } from "@/components";

const stats = [
  { label: "Total Projects", value: "—", icon: FolderIcon, color: "text-primary-400" },
  { label: "Documents", value: "—", icon: DocumentIcon, color: "text-blue-400" },
  { label: "AI Analyses", value: "—", icon: CpuChipIcon, color: "text-purple-400" },
  { label: "Validations", value: "—", icon: CheckCircleIcon, color: "text-green-400" },
];

const pipelineStages = [
  { name: "Document Upload", status: "pending" as const },
  { name: "Requirement Extraction", status: "pending" as const },
  { name: "AI Reasoning", status: "pending" as const },
  { name: "Architecture Decisions", status: "pending" as const },
  { name: "Technology Recommendations", status: "pending" as const },
  { name: "Validation", status: "pending" as const },
  { name: "Quality Assessment", status: "pending" as const },
];

export function DashboardPage() {
  return (
    <div>
      <PageHeader
        title="Dashboard"
        description="Welcome to AutoArchAI — your intelligent architecture platform."
        actions={
          <Link to="/projects">
            <Button><PlusIcon className="h-4 w-4" /> New Project</Button>
          </Link>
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
            {pipelineStages.map((stage, i) => (
              <div key={stage.name} className="flex items-center gap-3">
                <span className="flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-gray-800 text-xs font-medium text-gray-400">
                  {i + 1}
                </span>
                <span className="flex-1 text-sm text-gray-300">{stage.name}</span>
                <span className="text-xs text-gray-600">Pending</span>
              </div>
            ))}
          </div>
        </Card>

        <Card>
          <CardTitle>Recent Projects</CardTitle>
          <p className="mb-4 text-sm text-gray-400">Your recently active projects.</p>
          <div className="flex flex-col items-center justify-center py-12 text-center">
            <FolderIcon className="mb-2 h-10 w-10 text-gray-700" />
            <p className="text-sm text-gray-500">No projects yet</p>
            <Link to="/projects" className="mt-2 text-sm text-primary-400 hover:underline">
              Create your first project
            </Link>
          </div>
        </Card>
      </div>
    </div>
  );
}
