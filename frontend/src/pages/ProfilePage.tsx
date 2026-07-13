import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuthStore } from "@/store";
import { useCurrentUser } from "@/hooks";
import { PageHeader, Card, CardTitle, Button, PageLoader } from "@/components";
import {
  ArrowLeftIcon,
  UserCircleIcon,
  Cog6ToothIcon,
} from "@heroicons/react/24/outline";

export function ProfilePage() {
  const navigate = useNavigate();
  const user = useAuthStore((s) => s.user);
  const { isLoading } = useCurrentUser();

  if (isLoading) return <PageLoader text="Loading profile..." />;

  return (
    <div>
      <PageHeader
        title="Profile"
        description="Your account details and settings"
        actions={
          <div className="flex items-center gap-2">
            <Button variant="secondary" onClick={() => navigate("/settings")}>
              <Cog6ToothIcon className="h-4 w-4 mr-1.5" />
              Settings
            </Button>
            <Button variant="secondary" onClick={() => navigate("/")}>
              <ArrowLeftIcon className="h-4 w-4 mr-1.5" />
              Back to Dashboard
            </Button>
          </div>
        }
      />

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
        {/* Profile Card */}
        <Card className="lg:col-span-1">
          <div className="flex flex-col items-center text-center">
            <div className="mb-4 flex h-20 w-20 items-center justify-center rounded-full bg-primary-600/10">
              <UserCircleIcon className="h-14 w-14 text-primary-400" />
            </div>
            <h2 className="text-lg font-semibold text-gray-100">
              {user?.firstName} {user?.lastName}
            </h2>
            <p className="mt-1 text-sm text-gray-400">{user?.email}</p>
            <div className="mt-3">
              <span className="inline-flex items-center rounded-full bg-primary-500/10 px-3 py-1 text-xs font-medium text-primary-400 border border-primary-500/20">
                {user?.role?.replace("ROLE_", "") || "User"}
              </span>
            </div>
          </div>
        </Card>

        {/* Account Details */}
        <Card className="lg:col-span-2">
          <CardTitle>Account Details</CardTitle>
          <div className="mt-4 space-y-4">
            <ProfileField label="First Name" value={user?.firstName || "—"} />
            <ProfileField label="Last Name" value={user?.lastName || "—"} />
            <ProfileField label="Email Address" value={user?.email || "—"} />
            <ProfileField label="Role" value={user?.role?.replace("ROLE_", "") || "User"} />
            <ProfileField label="Account Status" value={user?.accountStatus || "Active"} />
            <ProfileField label="Email Verified" value={user?.emailVerified ? "Yes" : "No"} />
            <ProfileField label="Member Since" value={user?.createdAt ? new Date(user.createdAt).toLocaleDateString() : "—"} />
            <ProfileField label="Last Updated" value={user?.updatedAt ? new Date(user.updatedAt).toLocaleDateString() : "—"} />
          </div>
        </Card>
      </div>
    </div>
  );
}

function ProfileField({ label, value }: { label: string; value: string }) {
  return (
    <div className="flex items-center justify-between rounded-lg border border-gray-800 bg-gray-800/50 px-4 py-3">
      <span className="text-sm text-gray-400">{label}</span>
      <span className="text-sm font-medium text-gray-200">{value}</span>
    </div>
  );
}
