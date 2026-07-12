import { DocumentArrowDownIcon } from "@heroicons/react/24/outline";
import { PageHeader, Card, EmptyState } from "@/components";

export function ReportsPage() {
  return (
    <div>
      <PageHeader title="Reports" description="Export and download reports" />
      <Card>
        <EmptyState
          icon={<DocumentArrowDownIcon className="h-12 w-12" />}
          title="Coming in next version"
          description="Report generation and export will be available soon."
        />
      </Card>
    </div>
  );
}
