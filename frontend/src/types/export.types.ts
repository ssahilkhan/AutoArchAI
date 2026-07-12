export type ExportReportType =
  | "architecture-model"
  | "validation-report"
  | "quality-report"
  | "technology-recommendations";

export type ExportFormat = "JSON" | "YAML" | "MARKDOWN" | "HTML";

export interface ExportConfig {
  type: ExportReportType;
  label: string;
  description: string;
  formats: ExportFormat[];
  icon: string;
}

export interface ExportEntry {
  id: string;
  type: ExportReportType;
  label: string;
  format: ExportFormat;
  status: "completed" | "failed";
  timestamp: string;
  size?: number;
  downloadUrl?: string;
}

export const EXPORT_CONFIGS: ExportConfig[] = [
  {
    type: "architecture-model",
    label: "Architecture Model",
    description: "Export the full architecture model with elements, relationships, and metadata.",
    formats: ["JSON", "YAML"],
    icon: "CubeIcon",
  },
  {
    type: "validation-report",
    label: "Validation Report",
    description: "Export validation findings, compliance scores, architecture smells, and risk assessments.",
    formats: ["JSON", "YAML", "MARKDOWN", "HTML"],
    icon: "ShieldCheckIcon",
  },
  {
    type: "quality-report",
    label: "Quality Report",
    description: "Export quality evaluation scores, technical debt items, and improvement recommendations.",
    formats: ["JSON", "YAML", "MARKDOWN", "HTML"],
    icon: "ChartBarIcon",
  },
  {
    type: "technology-recommendations",
    label: "Technology Recommendations",
    description: "Export recommended technologies with alternatives, trade-offs, and confidence scores.",
    formats: ["JSON", "YAML", "MARKDOWN"],
    icon: "CpuChipIcon",
  },
];

export const FORMAT_LABELS: Record<ExportFormat, string> = {
  JSON: "JSON",
  YAML: "YAML",
  MARKDOWN: "Markdown",
  HTML: "HTML",
};

export const FORMAT_FILE_EXTENSIONS: Record<ExportFormat, string> = {
  JSON: "json",
  YAML: "yaml",
  MARKDOWN: "md",
  HTML: "html",
};

export const FORMAT_MIME_TYPES: Record<ExportFormat, string> = {
  JSON: "application/json",
  YAML: "text/yaml",
  MARKDOWN: "text/markdown",
  HTML: "text/html",
};
