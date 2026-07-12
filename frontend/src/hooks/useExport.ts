import { useState, useCallback } from "react";
import { exportApi } from "@/api/export.api";
import type { ExportReportType, ExportFormat, ExportEntry } from "@/types/export.types";
import { FORMAT_FILE_EXTENSIONS, FORMAT_MIME_TYPES } from "@/types/export.types";

let exportCounter = 0;

export function useExport(projectId: string | undefined) {
  const [history, setHistory] = useState<ExportEntry[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [progress, setProgress] = useState<{ type: ExportReportType; format: ExportFormat } | null>(null);

  const runExport = useCallback(
    async (type: ExportReportType, format: ExportFormat) => {
      if (!projectId) return;

      setLoading(true);
      setError(null);
      setProgress({ type, format });

      try {
        const result = await exportApi.fetchExport(projectId, type, format);

        const blob = new Blob([result.content], {
          type: FORMAT_MIME_TYPES[result.format] || "text/plain",
        });
        const url = URL.createObjectURL(blob);
        const ext = FORMAT_FILE_EXTENSIONS[result.format] || "txt";
        const filename = `${type}-report.${ext}`;

        const entry: ExportEntry = {
          id: `export-${++exportCounter}`,
          type,
          label: type
            .split("-")
            .map((w) => w.charAt(0).toUpperCase() + w.slice(1))
            .join(" "),
          format: result.format,
          status: "completed",
          timestamp: new Date().toISOString(),
          size: blob.size,
          downloadUrl: url,
        };

        setHistory((prev) => [entry, ...prev]);

        const a = document.createElement("a");
        a.href = url;
        a.download = filename;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);

        return entry;
      } catch (err) {
        const message = err instanceof Error ? err.message : "Export failed";
        setError(message);

        const entry: ExportEntry = {
          id: `export-${++exportCounter}`,
          type,
          label: type
            .split("-")
            .map((w) => w.charAt(0).toUpperCase() + w.slice(1))
            .join(" "),
          format,
          status: "failed",
          timestamp: new Date().toISOString(),
        };
        setHistory((prev) => [entry, ...prev]);

        throw err;
      } finally {
        setLoading(false);
        setProgress(null);
      }
    },
    [projectId],
  );

  const clearError = useCallback(() => setError(null), []);

  return { history, loading, error, progress, runExport, clearError };
}
