import { Cog6ToothIcon } from "@heroicons/react/24/outline";
import { PageHeader, Card, EmptyState } from "@/components";

export function SettingsPage() {
  return (
    <div>
      <PageHeader title="Settings" description="Application settings" />
      <Card>
        <EmptyState
          icon={<Cog6ToothIcon className="h-12 w-12" />}
          title="Coming in next version"
          description="Application settings and preferences will be available soon."
        />
      </Card>
    </div>
  );
}
