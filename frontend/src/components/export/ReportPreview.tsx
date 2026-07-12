import { XMarkIcon } from "@heroicons/react/24/outline";

export function ReportPreview({
  content,
  format,
  onClose,
}: {
  content: string;
  format: string;
  onClose: () => void;
}) {
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4">
      <div className="flex max-h-[80vh] w-full max-w-3xl flex-col rounded-xl border border-gray-700 bg-gray-900 shadow-2xl">
        <div className="flex items-center justify-between border-b border-gray-800 px-5 py-3">
          <div className="flex items-center gap-2">
            <span className="text-sm font-semibold text-gray-200">Report Preview</span>
            <span className="rounded bg-gray-800 px-1.5 py-0.5 text-[10px] text-gray-400">{format}</span>
          </div>
          <button onClick={onClose} className="rounded-md p-1 text-gray-500 hover:text-gray-300">
            <XMarkIcon className="h-5 w-5" />
          </button>
        </div>
        <div className="flex-1 overflow-auto p-5">
          {format === "HTML" ? (
            <div
              className="prose prose-invert prose-sm max-w-none"
              dangerouslySetInnerHTML={{ __html: content }}
            />
          ) : (
            <pre className="whitespace-pre-wrap break-words font-mono text-xs text-gray-300 leading-relaxed">
              {content}
            </pre>
          )}
        </div>
      </div>
    </div>
  );
}
