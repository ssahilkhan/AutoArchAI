import { CubeIcon } from "@heroicons/react/24/outline";
import { PageHeader, Card, EmptyState } from "@/components";

export function ArchitecturePage() {
  return (
    <div>
      <PageHeader title="Architecture" description="Architecture decisions and model" />
      <Card>
        <EmptyState
          icon={<CubeIcon className="h-12 w-12" />}
          title="Coming in next version"
          description="Architecture decision tracking and modeling will be available soon."
        />
      </Card>
    </div>
  );
}
