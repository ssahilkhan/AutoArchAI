import { CheckCircleIcon } from "@heroicons/react/24/outline";
import { PageHeader, Card, EmptyState } from "@/components";

export function ValidationPage() {
  return (
    <div>
      <PageHeader title="Validation" description="Architecture validation reports" />
      <Card>
        <EmptyState
          icon={<CheckCircleIcon className="h-12 w-12" />}
          title="Coming in next version"
          description="Automated architecture validation reports will be available soon."
        />
      </Card>
    </div>
  );
}
