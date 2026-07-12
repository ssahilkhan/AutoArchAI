import { FolderIcon } from "@heroicons/react/24/outline";
import { PageHeader, Button, SearchBox, EmptyState } from "@/components";
import { PlusIcon } from "@heroicons/react/24/outline";

export function ProjectsPage() {
  return (
    <div>
      <PageHeader
        title="Projects"
        description="Manage your architecture projects."
        actions={<Button><PlusIcon className="h-4 w-4" /> New Project</Button>}
      />
      <SearchBox placeholder="Search projects..." className="mb-6 max-w-md" />
      <EmptyState
        icon={<FolderIcon className="h-12 w-12" />}
        title="No projects yet"
        description="Create your first project to start the AI architecture pipeline."
        action={<Button><PlusIcon className="h-4 w-4" /> Create Project</Button>}
      />
    </div>
  );
}
