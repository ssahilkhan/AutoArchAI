import { UserCircleIcon } from "@heroicons/react/24/outline";
import { PageHeader, Card, EmptyState } from "@/components";

export function ProfilePage() {
  return (
    <div>
      <PageHeader title="Profile" description="Your account settings" />
      <Card>
        <EmptyState
          icon={<UserCircleIcon className="h-12 w-12" />}
          title="Coming in next version"
          description="Profile management and account settings will be available soon."
        />
      </Card>
    </div>
  );
}
