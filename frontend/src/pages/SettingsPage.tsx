import { useNavigate } from "react-router-dom";
import { useAuthStore, useThemeStore } from "@/store";
import { PageHeader, Card, CardTitle, Button } from "@/components";
import { useTheme } from "@/hooks";
import {
  ArrowLeftIcon,
  SunIcon,
  MoonIcon,
  ComputerDesktopIcon,
} from "@heroicons/react/24/outline";

export function SettingsPage() {
  const navigate = useNavigate();
  const user = useAuthStore((s) => s.user);
  const { theme, setTheme } = useTheme();

  const themeOptions = [
    { value: "light" as const, label: "Light", icon: SunIcon, description: "Light mode for daytime use" },
    { value: "dark" as const, label: "Dark", icon: MoonIcon, description: "Dark mode for low-light environments" },
    { value: "system" as const, label: "System", icon: ComputerDesktopIcon, description: "Match your operating system preference" },
  ];

  return (
    <div>
      <PageHeader
        title="Settings"
        description="Manage your application preferences"
        actions={
          <Button variant="secondary" onClick={() => navigate("/")}>
            <ArrowLeftIcon className="h-4 w-4 mr-1.5" />
            Back to Dashboard
          </Button>
        }
      />

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
        {/* Appearance */}
        <Card>
          <CardTitle>Appearance</CardTitle>
          <p className="mt-1 text-sm text-gray-400">Customize how AutoArchAI looks on your device.</p>
          <div className="mt-4 space-y-2">
            {themeOptions.map((opt) => (
              <button
                key={opt.value}
                onClick={() => setTheme(opt.value)}
                className={`flex w-full items-center gap-3 rounded-lg border px-4 py-3 text-left transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary-500/50 ${
                  theme === opt.value
                    ? "border-primary-500 bg-primary-600/10"
                    : "border-gray-800 bg-gray-800/50 hover:border-gray-700"
                }`}
              >
                <opt.icon className={`h-5 w-5 shrink-0 ${theme === opt.value ? "text-primary-400" : "text-gray-400"}`} />
                <div className="min-w-0 flex-1">
                  <p className={`text-sm font-medium ${theme === opt.value ? "text-primary-400" : "text-gray-200"}`}>
                    {opt.label}
                  </p>
                  <p className="text-xs text-gray-500">{opt.description}</p>
                </div>
                {theme === opt.value && (
                  <span className="h-2 w-2 shrink-0 rounded-full bg-primary-400" />
                )}
              </button>
            ))}
          </div>
        </Card>

        {/* Account */}
        <Card>
          <CardTitle>Account</CardTitle>
          <p className="mt-1 text-sm text-gray-400">Your account information.</p>
          <div className="mt-4 space-y-4">
            <div className="rounded-lg border border-gray-800 bg-gray-800/50 p-4">
              <p className="text-xs text-gray-500">Name</p>
              <p className="mt-1 text-sm text-gray-200">{user?.firstName} {user?.lastName}</p>
            </div>
            <div className="rounded-lg border border-gray-800 bg-gray-800/50 p-4">
              <p className="text-xs text-gray-500">Email</p>
              <p className="mt-1 text-sm text-gray-200">{user?.email}</p>
            </div>
            <div className="rounded-lg border border-gray-800 bg-gray-800/50 p-4">
              <p className="text-xs text-gray-500">Role</p>
              <p className="mt-1 text-sm text-gray-200">{user?.role?.replace("ROLE_", "") || "User"}</p>
            </div>
            <div className="rounded-lg border border-gray-800 bg-gray-800/50 p-4">
              <p className="text-xs text-gray-500">Account Status</p>
              <p className="mt-1 text-sm text-gray-200">{user?.accountStatus || "Active"}</p>
            </div>
            <Button variant="secondary" onClick={() => navigate("/profile")} className="w-full">
              Edit Profile
            </Button>
          </div>
        </Card>

        {/* About */}
        <Card>
          <CardTitle>About AutoArchAI</CardTitle>
          <p className="mt-1 text-sm text-gray-400">Application information.</p>
          <div className="mt-4 space-y-3">
            <div className="flex justify-between text-sm">
              <span className="text-gray-400">Version</span>
              <span className="font-medium text-gray-200">10.9.0</span>
            </div>
            <div className="flex justify-between text-sm">
              <span className="text-gray-400">AI Pipeline</span>
              <span className="font-medium text-gray-200">7-Stage Analysis</span>
            </div>
            <div className="flex justify-between text-sm">
              <span className="text-gray-400">Modules</span>
              <span className="font-medium text-gray-200">RIM, HRRE, ESADE, IAME, ITRE, AVCE, AQIE</span>
            </div>
          </div>
        </Card>

        {/* Keyboard Shortcuts */}
        <Card>
          <CardTitle>Quick Actions</CardTitle>
          <p className="mt-1 text-sm text-gray-400">Navigate quickly to common areas.</p>
          <div className="mt-4 space-y-2">
            <ShortcutLink label="Go to Dashboard" onClick={() => navigate("/")} />
            <ShortcutLink label="View Projects" onClick={() => navigate("/projects")} />
            <ShortcutLink label="View Profile" onClick={() => navigate("/profile")} />
          </div>
        </Card>
      </div>
    </div>
  );
}

function ShortcutLink({ label, onClick }: { label: string; onClick: () => void }) {
  return (
    <button
      onClick={onClick}
      className="flex w-full items-center justify-between rounded-lg border border-gray-800 bg-gray-800/50 px-3 py-2 text-left transition-colors hover:border-gray-700 hover:bg-gray-800 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary-500/50"
    >
      <span className="text-sm text-gray-300">{label}</span>
      <span className="text-xs text-gray-600">→</span>
    </button>
  );
}
