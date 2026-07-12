import { WrenchIcon } from "@heroicons/react/24/outline";
import { PageHeader, Card, EmptyState } from "@/components";

export function TechnologyPage() {
  return (
    <div>
      <PageHeader title="Technology" description="Technology recommendations" />
      <Card>
        <EmptyState
          icon={<WrenchIcon className="h-12 w-12" />}
          title="Coming in next version"
          description="AI-driven technology stack recommendations will be available soon."
        />
      </Card>
    </div>
  );
}
