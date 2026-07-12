import { ClipboardDocumentListIcon } from "@heroicons/react/24/outline";
import { PageHeader, Card, EmptyState } from "@/components";

export function RequirementsPage() {
  return (
    <div>
      <PageHeader title="Requirements" description="View extracted requirements" />
      <Card>
        <EmptyState
          icon={<ClipboardDocumentListIcon className="h-12 w-12" />}
          title="Coming in next version"
          description="AI-powered requirement extraction will be available soon."
        />
      </Card>
    </div>
  );
}
