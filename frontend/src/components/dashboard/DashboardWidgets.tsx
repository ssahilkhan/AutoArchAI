import type { ReactNode } from "react";
import { cn } from "@/utils";

export function ProgressRing({
  value,
  max = 100,
  size = 64,
  strokeWidth = 5,
  label,
}: {
  value: number;
  max?: number;
  size?: number;
  strokeWidth?: number;
  label?: string;
}) {
  const pct = Math.min(Math.round((value / max) * 100), 100);
  const radius = (size - strokeWidth) / 2;
  const circumference = 2 * Math.PI * radius;
  const offset = circumference - (pct / 100) * circumference;

  const color =
    pct >= 80 ? "#10b981" : pct >= 60 ? "#3b82f6" : pct >= 40 ? "#f59e0b" : "#ef4444";

  return (
    <div className="flex flex-col items-center gap-1">
      <svg width={size} height={size} className="-rotate-90">
        <circle
          cx={size / 2}
          cy={size / 2}
          r={radius}
          fill="none"
          stroke="#1f2937"
          strokeWidth={strokeWidth}
        />
        <circle
          cx={size / 2}
          cy={size / 2}
          r={radius}
          fill="none"
          stroke={color}
          strokeWidth={strokeWidth}
          strokeDasharray={circumference}
          strokeDashoffset={offset}
          strokeLinecap="round"
          className="transition-all duration-700 ease-out"
        />
      </svg>
      <div className="absolute flex flex-col items-center justify-center" style={{ width: size, height: size }}>
        <span className="text-sm font-bold text-gray-100">{pct}%</span>
      </div>
      {label && <span className="text-[11px] text-gray-500">{label}</span>}
    </div>
  );
}

export function MetricTile({
  label,
  value,
  icon,
  variant = "default",
}: {
  label: string;
  value: string | number;
  icon?: ReactNode;
  variant?: "default" | "success" | "warning" | "danger" | "info";
}) {
  const colors = {
    default: "text-gray-200",
    success: "text-emerald-400",
    warning: "text-amber-400",
    danger: "text-red-400",
    info: "text-blue-400",
  };
  return (
    <div className="flex items-center gap-3 rounded-xl border border-gray-800 bg-gray-900 p-4">
      {icon && <div className="shrink-0 text-gray-500">{icon}</div>}
      <div className="min-w-0 flex-1">
        <p className="text-xs text-gray-500 truncate">{label}</p>
        <p className={cn("text-xl font-bold", colors[variant])}>{value}</p>
      </div>
    </div>
  );
}

export function StatusChip({
  label,
  color = "gray",
}: {
  label: string;
  color?: "green" | "red" | "amber" | "blue" | "gray";
}) {
  const styles = {
    green: "bg-emerald-500/10 text-emerald-400 border-emerald-500/20",
    red: "bg-red-500/10 text-red-400 border-red-500/20",
    amber: "bg-amber-500/10 text-amber-400 border-amber-500/20",
    blue: "bg-blue-500/10 text-blue-400 border-blue-500/20",
    gray: "bg-gray-500/10 text-gray-400 border-gray-500/20",
  };
  return (
    <span className={cn("inline-flex items-center rounded-full border px-2 py-0.5 text-[11px] font-medium", styles[color])}>
      {label}
    </span>
  );
}

export function SummarySection({
  title,
  children,
  className,
}: {
  title: string;
  children: ReactNode;
  className?: string;
}) {
  return (
    <div className={cn("rounded-xl border border-gray-800 bg-gray-900 p-5", className)}>
      <h3 className="mb-3 text-sm font-semibold text-gray-200">{title}</h3>
      {children}
    </div>
  );
}

export function ScoreBar({
  label,
  score,
  max = 100,
}: {
  label: string;
  score: number;
  max?: number;
}) {
  const pct = Math.min(Math.round((score / max) * 100), 100);
  const color =
    pct >= 80 ? "bg-emerald-500" : pct >= 60 ? "bg-blue-500" : pct >= 40 ? "bg-amber-500" : "bg-red-500";
  return (
    <div className="flex items-center gap-3">
      <span className="w-28 shrink-0 text-xs text-gray-400 truncate">{label}</span>
      <div className="flex-1">
        <div className="h-2 w-full rounded-full bg-gray-800">
          <div className={cn("h-full rounded-full transition-all duration-500", color)} style={{ width: `${pct}%` }} />
        </div>
      </div>
      <span className="w-10 text-right text-xs font-medium text-gray-300">{pct}%</span>
    </div>
  );
}
