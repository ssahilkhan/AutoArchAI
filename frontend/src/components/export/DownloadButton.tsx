import { ArrowDownTrayIcon } from "@heroicons/react/24/outline";

export function DownloadButton({
  onClick,
  loading,
  label,
}: {
  onClick: () => void;
  loading?: boolean;
  label?: string;
}) {
  return (
    <button
      onClick={onClick}
      disabled={loading}
      className="inline-flex items-center gap-1.5 rounded-md bg-primary-600 px-3 py-1.5 text-xs font-medium text-white transition-colors hover:bg-primary-500 disabled:cursor-not-allowed disabled:opacity-50"
    >
      <ArrowDownTrayIcon className={`h-3.5 w-3.5 ${loading ? "animate-bounce" : ""}`} />
      {label || "Download"}
    </button>
  );
}
