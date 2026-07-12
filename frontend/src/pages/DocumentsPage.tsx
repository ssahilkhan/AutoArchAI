import { DocumentIcon } from "@heroicons/react/24/outline";
import { PageHeader, Card, EmptyState } from "@/components";

export function DocumentsPage() {
  return (
    <div>
      <PageHeader title="Documents" description="Upload and manage project documents" />
      <Card>
        <EmptyState
          icon={<DocumentIcon className="h-12 w-12" />}
          title="Coming in next version"
          description="Document upload and management will be available soon."
        />
      </Card>
    </div>
  );
}
