import { NavLink, useParams } from "react-router-dom";
import {
  HomeIcon,
  FolderIcon,
  DocumentIcon,
  PlayIcon,
  ListBulletIcon,
  CubeIcon,
  CpuChipIcon,
  CheckCircleIcon,
  StarIcon,
  ChartBarIcon,
  PresentationChartLineIcon,
  CubeTransparentIcon,
  DocumentArrowDownIcon,
  Cog6ToothIcon,
} from "@heroicons/react/24/outline";
import { cn } from "@/utils";

const navItems = [
  { to: "/", icon: HomeIcon, label: "Dashboard" },
  { to: "/projects", icon: FolderIcon, label: "Projects" },
];

const projectNavItems = [
  { suffix: "", icon: FolderIcon, label: "Overview" },
  { suffix: "/documents", icon: DocumentIcon, label: "Documents" },
  { suffix: "/pipeline", icon: PlayIcon, label: "Pipeline" },
  { suffix: "/requirements", icon: ListBulletIcon, label: "Requirements" },
  { suffix: "/architecture", icon: CubeIcon, label: "Architecture" },
  { suffix: "/technology", icon: CpuChipIcon, label: "Technology" },
  { suffix: "/validation", icon: CheckCircleIcon, label: "Validation" },
  { suffix: "/quality", icon: StarIcon, label: "Quality" },
];

const projectToolItems = [
  { suffix: "/results", icon: ChartBarIcon, label: "Results" },
  { suffix: "/executive-dashboard", icon: PresentationChartLineIcon, label: "Dashboard" },
  { suffix: "/architecture-studio", icon: CubeTransparentIcon, label: "Studio" },
  { suffix: "/export", icon: DocumentArrowDownIcon, label: "Export" },
  { suffix: "/reports", icon: ChartBarIcon, label: "Reports" },
];

function NavItem({ to, icon: Icon, label }: { to: string; icon: typeof HomeIcon; label: string }) {
  return (
    <NavLink
      end
      to={to}
      className={({ isActive }) =>
        cn(
          "flex items-center gap-3 rounded-lg px-3 py-2 text-sm font-medium transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary-500/50 focus-visible:ring-offset-2 focus-visible:ring-offset-background",
          isActive
            ? "bg-primary-600/10 text-primary-400"
            : "text-muted-foreground hover:bg-muted hover:text-foreground",
        )
      }
    >
      <Icon className="h-5 w-5 shrink-0" />
      {label}
    </NavLink>
  );
}

export function Sidebar() {
  const { projectId } = useParams();

  return (
    <aside className="flex h-full w-64 flex-col border-r border-border bg-card">
      <div className="flex h-16 items-center gap-2 border-b border-border px-5">
        <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-primary-600 text-sm font-bold text-white">
          AA
        </div>
        <span className="text-lg font-semibold text-card-foreground">AutoArchAI</span>
      </div>

      <nav aria-label="Main navigation" className="flex-1 space-y-1 overflow-y-auto p-3">
        {navItems.map((item) => (
          <NavItem key={item.to} {...item} />
        ))}

        {projectId && (
          <>
            <div className="my-3 border-t border-border" />
            <p className="px-3 pb-1 pt-2 text-xs font-semibold uppercase tracking-wider text-muted-foreground">
              Project
            </p>
            {projectNavItems.map((item) => (
              <NavItem
                key={item.suffix}
                to={`/projects/${projectId}${item.suffix}`}
                icon={item.icon}
                label={item.label}
              />
            ))}

            <div className="my-3 border-t border-border" />
            <p className="px-3 pb-1 pt-2 text-xs font-semibold uppercase tracking-wider text-muted-foreground">
              Tools
            </p>
            {projectToolItems.map((item) => (
              <NavItem
                key={item.suffix}
                to={`/projects/${projectId}${item.suffix}`}
                icon={item.icon}
                label={item.label}
              />
            ))}
          </>
        )}
      </nav>

      <div className="border-t border-border p-3">
        <NavItem to="/settings" icon={Cog6ToothIcon} label="Settings" />
      </div>
    </aside>
  );
}
