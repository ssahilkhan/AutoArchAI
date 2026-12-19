import { useState, useRef, useCallback } from "react";
import { ArrowUpTrayIcon, CheckCircleIcon, ExclamationCircleIcon } from "@heroicons/react/24/outline";
import { cn } from "@/utils";
import { formatFileSize } from "@/utils";

const ACCEPTED_EXTENSIONS = ".pdf,.docx,.txt";
const MAX_SIZE = 50 * 1024 * 1024;

interface Props {
  onUpload: (file: File) => void;
  uploading?: boolean;
  progress?: number;
  error?: string | null;
  success?: boolean;
  disabled?: boolean;
}

export function UploadDropzone({ onUpload, uploading, progress, error, success, disabled }: Props) {
  const [dragOver, setDragOver] = useState(false);
  const inputRef = useRef<HTMLInputElement>(null);

  const validate = useCallback((file: File): string | null => {
    if (file.size > MAX_SIZE) return `File too large (${formatFileSize(file.size)}). Maximum is 50 MB.`;
    const ext = file.name.split(".").pop()?.toLowerCase();
    if (!["pdf", "docx", "txt"].includes(ext ?? "")) return `Unsupported file type (.${ext}). Allowed: PDF, DOCX, TXT.`;
    return null;
  }, []);

  const handleFile = useCallback((file: File) => {
    const err = validate(file);
    if (!err) onUpload(file);
  }, [validate, onUpload]);

  const handleDrop = useCallback((e: React.DragEvent) => {
    e.preventDefault();
    setDragOver(false);
    if (disabled || uploading) return;
    const file = e.dataTransfer.files?.[0];
    if (file) handleFile(file);
  }, [disabled, uploading, handleFile]);

  const handleChange = useCallback((e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) handleFile(file);
    e.target.value = "";
  }, [handleFile]);

  return (
    <div
      onDragOver={(e) => { e.preventDefault(); if (!disabled && !uploading) setDragOver(true); }}
      onDragLeave={() => setDragOver(false)}
      onDrop={handleDrop}
      onClick={() => !disabled && !uploading && inputRef.current?.click()}
      className={cn(
        "relative flex flex-col items-center justify-center rounded-xl border-2 border-dashed p-8 text-center transition-colors cursor-pointer",
        disabled ? "cursor-not-allowed opacity-50" : "",
        uploading ? "border-primary-500 bg-primary-500/5" : "",
        dragOver ? "border-primary-400 bg-primary-500/10" : "",
        !uploading && !dragOver && !error && !success ? "border-border hover:border-border hover:bg-muted/50" : "",
        error ? "border-red-500/50 bg-red-500/5" : "",
        success ? "border-green-500/50 bg-green-500/5" : "",
      )}
    >
      <input
        ref={inputRef}
        type="file"
        accept={ACCEPTED_EXTENSIONS}
        onChange={handleChange}
        className="hidden"
        disabled={disabled || uploading}
      />

      {uploading ? (
        <div className="w-full max-w-xs">
          <div className="mb-2 text-sm text-primary-400">Uploading... {progress ?? 0}%</div>
          <div className="h-2 w-full overflow-hidden rounded-full bg-muted">
            <div
              className="h-full rounded-full bg-primary-500 transition-all duration-300"
              style={{ width: `${progress ?? 0}%` }}
            />
          </div>
        </div>
      ) : error ? (
        <div className="flex flex-col items-center gap-2 text-red-400">
          <ExclamationCircleIcon className="h-10 w-10" />
          <p className="text-sm">{error}</p>
          <p className="text-xs text-muted-foreground">Click to try again</p>
        </div>
      ) : success ? (
        <div className="flex flex-col items-center gap-2 text-green-400">
          <CheckCircleIcon className="h-10 w-10" />
          <p className="text-sm">Upload successful</p>
          <p className="text-xs text-muted-foreground">Click to upload another file</p>
        </div>
      ) : (
        <>
          <ArrowUpTrayIcon className="mb-3 h-10 w-10 text-muted-foreground" />
          <p className="text-sm font-medium text-muted-foreground">
            Drag & drop or <span className="text-primary-400">click to browse</span>
          </p>
          <p className="mt-1 text-xs text-muted-foreground">PDF, DOCX, or TXT — up to 50 MB</p>
        </>
      )}
    </div>
  );
}
