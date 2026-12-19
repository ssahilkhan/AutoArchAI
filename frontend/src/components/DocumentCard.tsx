import {
  DocumentIcon,
  ArrowDownTrayIcon,
  TrashIcon,
} from "@heroicons/react/24/outline";
import { Card, StatusBadge, Button } from "@/components";
import { formatDate, formatFileSize } from "@/utils";
import type { DocumentResponse } from "@/types";

interface Props {
  document: DocumentResponse;
  onDownload: () => void;
  onDelete: () => void;
}

const statusVariant: Record<string, "success" | "warning" | "danger" | "info" | "neutral"> = {
  STORED: "success",
  UPLOADED: "info",
  VALIDATING: "warning",
  FAILED: "danger",
  ARCHIVED: "neutral",
};

const extColors: Record<string, string> = {
  pdf: "text-red-400 bg-red-500/10",
  docx: "text-blue-400 bg-blue-500/10",
  txt: "text-muted-foreground bg-gray-500/10",
};

export function DocumentCard({ document, onDownload, onDelete }: Props) {
  const ext = document.fileExtension.toLowerCase();
  const colorClass = extColors[ext] ?? "text-muted-foreground bg-gray-500/10";

  return (
    <Card className="group relative">
      <div className="flex items-start gap-4">
        <div className={`flex h-12 w-12 shrink-0 items-center justify-center rounded-lg ${colorClass}`}>
          <DocumentIcon className="h-6 w-6" />
        </div>
        <div className="min-w-0 flex-1">
          <div className="flex items-start justify-between gap-2">
            <h3 className="truncate text-sm font-medium text-foreground">
              {document.originalFilename}
            </h3>
            <StatusBadge variant={statusVariant[document.uploadStatus] ?? "neutral"}>
              {document.uploadStatus}
            </StatusBadge>
          </div>
          <div className="mt-1 flex flex-wrap items-center gap-x-3 gap-y-1 text-xs text-muted-foreground">
            <span>{formatFileSize(document.fileSize)}</span>
            <span className="uppercase">{document.fileExtension}</span>
            <span>v{document.currentVersion}</span>
            <span>{formatDate(document.createdAt)}</span>
          </div>
          {document.metadata && (
            <div className="mt-2 flex flex-wrap gap-2 text-xs text-muted-foreground">
              {document.metadata.pageCount != null && <span>{document.metadata.pageCount} pages</span>}
              {document.metadata.wordCount != null && <span>{document.metadata.wordCount.toLocaleString()} words</span>}
              {document.metadata.lineCount != null && <span>{document.metadata.lineCount} lines</span>}
              {document.metadata.language && <span>{document.metadata.language}</span>}
            </div>
          )}
        </div>
      </div>
      <div className="absolute bottom-3 right-3 flex gap-1 opacity-0 transition-opacity group-hover:opacity-100">
        <Button variant="ghost" size="sm" onClick={onDownload} title="Download">
          <ArrowDownTrayIcon className="h-4 w-4" />
        </Button>
        <Button variant="ghost" size="sm" onClick={onDelete} title="Delete" className="hover:text-red-400">
          <TrashIcon className="h-4 w-4" />
        </Button>
      </div>
    </Card>
  );
}
