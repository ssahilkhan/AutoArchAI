import { ChartBarIcon } from "@heroicons/react/24/outline";
import { PageHeader, Card, EmptyState } from "@/components";

export function QualityPage() {
  return (
    <div>
      <PageHeader title="Quality" description="Quality assessment and metrics" />
      <Card>
        <EmptyState
          icon={<ChartBarIcon className="h-12 w-12" />}
          title="Coming in next version"
          description="Quality assessment and metrics dashboard will be available soon."
        />
      </Card>
    </div>
  );
}
