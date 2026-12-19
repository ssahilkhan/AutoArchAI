import type { ExportFormat } from "@/types/export.types";

const colorMap: Record<ExportFormat, string> = {
  JSON: "bg-emerald-400/10 text-emerald-400 ring-emerald-400/20",
  YAML: "bg-blue-400/10 text-blue-400 ring-blue-400/20",
  MARKDOWN: "bg-purple-400/10 text-purple-400 ring-purple-400/20",
  HTML: "bg-amber-400/10 text-amber-400 ring-amber-400/20",
};

const labelMap: Record<ExportFormat, string> = {
  JSON: "JSON",
  YAML: "YAML",
  MARKDOWN: "MD",
  HTML: "HTML",
};

export function FormatBadge({ format }: { format: ExportFormat }) {
  return (
    <span
      className={`inline-flex items-center rounded-md px-1.5 py-0.5 text-[10px] font-medium ring-1 ring-inset ${colorMap[format] || "bg-gray-400/10 text-muted-foreground ring-gray-400/20"}`}
    >
      {labelMap[format] || format}
    </span>
  );
}
