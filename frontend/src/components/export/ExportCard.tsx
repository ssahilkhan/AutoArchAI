import {
  CubeIcon,
  ShieldCheckIcon,
  ChartBarIcon,
  CpuChipIcon,
} from "@heroicons/react/24/outline";
import { FormatBadge } from "./FormatBadge";
import type { ExportConfig, ExportFormat } from "@/types/export.types";

const iconMap: Record<string, React.FC<{ className?: string }>> = {
  CubeIcon,
  ShieldCheckIcon,
  ChartBarIcon,
  CpuChipIcon,
};

export function ExportCard({
  config,
  onExport,
  loading,
  activeFormat,
}: {
  config: ExportConfig;
  onExport: (format: ExportFormat) => void;
  loading: boolean;
  activeFormat: ExportFormat | null;
}) {
  const Icon = iconMap[config.icon] || CubeIcon;

  return (
    <div className="rounded-xl border border-border bg-card/50 p-5 transition-colors hover:border-border">
      <div className="flex items-start gap-3">
        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-primary-600/10">
          <Icon className="h-5 w-5 text-primary-400" />
        </div>
        <div className="min-w-0 flex-1">
          <h3 className="text-sm font-semibold text-foreground">{config.label}</h3>
          <p className="mt-1 text-xs text-muted-foreground leading-relaxed">{config.description}</p>
        </div>
      </div>

      <div className="mt-4 flex flex-wrap items-center gap-2">
        {config.formats.map((fmt) => (
          <button
            key={fmt}
            onClick={() => onExport(fmt)}
            disabled={loading}
            className="group flex items-center gap-1.5 rounded-lg border border-border bg-muted/50 px-2.5 py-1.5 text-xs font-medium text-muted-foreground transition-all hover:border-primary-500/50 hover:bg-primary-600/10 hover:text-primary-300 disabled:cursor-not-allowed disabled:opacity-50"
          >
            <FormatBadge format={fmt} />
            {loading && activeFormat === fmt ? (
              <span className="h-3 w-3 animate-spin rounded-full border-2 border-primary-400 border-t-transparent" />
            ) : (
              <ArrowDownTrayIcon className="h-3 w-3 opacity-0 transition-opacity group-hover:opacity-100" />
            )}
          </button>
        ))}
      </div>
    </div>
  );
}

function ArrowDownTrayIcon({ className }: { className?: string }) {
  return (
    <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" strokeWidth={1.5} stroke="currentColor" className={className}>
      <path strokeLinecap="round" strokeLinejoin="round" d="M3 16.5v2.25A2.25 2.25 0 0 0 5.25 21h13.5A2.25 2.25 0 0 0 21 18.75V16.5M16.5 12 12 16.5m0 0L7.5 12m4.5 4.5V3" />
    </svg>
  );
}
