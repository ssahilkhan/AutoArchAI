import { Link, useLocation, useParams } from "react-router-dom";
import { ChevronRightIcon } from "@heroicons/react/24/outline";

const labelMap: Record<string, string> = {
  projects: "Projects",
  documents: "Documents",
  pipeline: "Pipeline",
  requirements: "Requirements",
  architecture: "Architecture",
  technology: "Technology",
  validation: "Validation",
  quality: "Quality",
  results: "Results",
  "executive-dashboard": "Executive Dashboard",
  "architecture-studio": "Architecture Studio",
  export: "Export Center",
  reports: "Reports",
  settings: "Settings",
  profile: "Profile",
};

export function Breadcrumbs() {
  const location = useLocation();
  const { projectId } = useParams();
  const segments = location.pathname.split("/").filter(Boolean);

  if (segments.length === 0) return null;

  const crumbs: { label: string; path: string }[] = [];
  let builtPath = "";

  for (const seg of segments) {
    builtPath += `/${seg}`;
    const isUuid = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i.test(seg);
    if (isUuid) {
      crumbs.push({ label: "Project", path: builtPath });
    } else {
      crumbs.push({ label: labelMap[seg] || seg.charAt(0).toUpperCase() + seg.slice(1), path: builtPath });
    }
  }

  return (
    <nav aria-label="Breadcrumb" className="mb-4 flex items-center gap-1 text-sm text-muted-foreground">
      <Link to="/" className="hover:text-muted-foreground">Home</Link>
      {crumbs.map((crumb, i) => (
        <span key={crumb.path} className="flex items-center gap-1">
          <ChevronRightIcon className="h-3 w-3" />
          {i < crumbs.length - 1 ? (
            <Link to={crumb.path} className="hover:text-muted-foreground">{crumb.label}</Link>
          ) : (
            <span className="font-medium text-muted-foreground">{crumb.label}</span>
          )}
        </span>
      ))}
    </nav>
  );
}
