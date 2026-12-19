import { CheckCircleIcon, XCircleIcon } from "@heroicons/react/24/outline";
import { FormatBadge } from "./FormatBadge";
import type { ExportEntry } from "@/types/export.types";
import { FORMAT_FILE_EXTENSIONS } from "@/types/export.types";

function formatFileSize(bytes: number): string {
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
}

function formatTimestamp(iso: string): string {
  const d = new Date(iso);
  return d.toLocaleString(undefined, {
    month: "short",
    day: "numeric",
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit",
  });
}

export function HistoryTable({ entries }: { entries: ExportEntry[] }) {
  if (entries.length === 0) return null;

  return (
    <div className="rounded-xl border border-border bg-card/50 overflow-hidden">
      <div className="px-5 py-3 border-b border-border">
        <h3 className="text-sm font-semibold text-foreground">Export History</h3>
      </div>
      <div className="overflow-x-auto">
        <table className="w-full text-xs">
          <thead>
            <tr className="border-b border-border text-left text-muted-foreground">
              <th className="px-5 py-2.5 font-medium">Report</th>
              <th className="px-5 py-2.5 font-medium">Format</th>
              <th className="px-5 py-2.5 font-medium">Status</th>
              <th className="px-5 py-2.5 font-medium">Size</th>
              <th className="px-5 py-2.5 font-medium">Time</th>
              <th className="px-5 py-2.5 font-medium text-right">Action</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-border">
            {entries.map((entry) => (
              <tr key={entry.id} className="text-foreground hover:bg-muted/30">
                <td className="px-5 py-2.5 font-medium">{entry.label}</td>
                <td className="px-5 py-2.5"><FormatBadge format={entry.format} /></td>
                <td className="px-5 py-2.5">
                  {entry.status === "completed" ? (
                    <span className="inline-flex items-center gap-1 text-emerald-400">
                      <CheckCircleIcon className="h-3.5 w-3.5" />
                      Done
                    </span>
                  ) : (
                    <span className="inline-flex items-center gap-1 text-red-400">
                      <XCircleIcon className="h-3.5 w-3.5" />
                      Failed
                    </span>
                  )}
                </td>
                <td className="px-5 py-2.5 text-muted-foreground">
                  {entry.size ? formatFileSize(entry.size) : "—"}
                </td>
                <td className="px-5 py-2.5 text-muted-foreground">{formatTimestamp(entry.timestamp)}</td>
                <td className="px-5 py-2.5 text-right">
                  {entry.status === "completed" && entry.downloadUrl ? (
                    <a
                      href={entry.downloadUrl}
                      download={`${entry.type}-report.${FORMAT_FILE_EXTENSIONS[entry.format]}`}
                      className="text-primary-400 hover:text-primary-300 font-medium"
                    >
                      Re-download
                    </a>
                  ) : (
                    <span className="text-muted-foreground">—</span>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
