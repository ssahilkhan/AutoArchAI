import { cn } from "@/utils";

interface ProgressBarProps {
  value: number;
  max?: number;
  className?: string;
  showLabel?: boolean;
  color?: "primary" | "success" | "warning" | "danger";
}

const colorMap = {
  primary: "bg-primary-500",
  success: "bg-green-500",
  warning: "bg-yellow-500",
  danger: "bg-red-500",
};

export function ProgressBar({ value, max = 100, className, showLabel = false, color = "primary" }: ProgressBarProps) {
  const pct = Math.min(100, Math.max(0, (value / max) * 100));
  return (
    <div className={cn("w-full", className)}>
      {showLabel && <p className="mb-1 text-xs text-gray-400">{Math.round(pct)}%</p>}
      <div className="h-2 w-full overflow-hidden rounded-full bg-gray-800">
        <div className={cn("h-full rounded-full transition-all duration-300", colorMap[color])} style={{ width: `${pct}%` }} />
      </div>
    </div>
  );
}
