import { useEffect, useState } from "react";
import { CheckCircleIcon, ExclamationCircleIcon, InformationCircleIcon, XMarkIcon } from "@heroicons/react/24/outline";
import { cn } from "@/utils";

type ToastVariant = "success" | "error" | "info";

interface ToastProps {
  variant?: ToastVariant;
  message: string;
  onClose: () => void;
  duration?: number;
}

const icons: Record<ToastVariant, typeof CheckCircleIcon> = {
  success: CheckCircleIcon,
  error: ExclamationCircleIcon,
  info: InformationCircleIcon,
};

const styles: Record<ToastVariant, string> = {
  success: "border-green-500/30 bg-green-500/10 text-green-400",
  error: "border-red-500/30 bg-red-500/10 text-red-400",
  info: "border-blue-500/30 bg-blue-500/10 text-blue-400",
};

export function Toast({ variant = "info", message, onClose, duration = 5000 }: ToastProps) {
  const [show, setShow] = useState(true);
  const Icon = icons[variant];

  useEffect(() => {
    const t = setTimeout(() => { setShow(false); setTimeout(onClose, 300); }, duration);
    return () => clearTimeout(t);
  }, [duration, onClose]);

  return (
    <div className={cn(
      "fixed bottom-4 right-4 z-50 flex items-center gap-3 rounded-xl border px-4 py-3 shadow-lg transition-all duration-300",
      styles[variant],
      show ? "translate-y-0 opacity-100" : "translate-y-2 opacity-0",
    )}>
      <Icon className="h-5 w-5 shrink-0" />
      <p className="text-sm font-medium">{message}</p>
      <button onClick={() => setShow(false)} aria-label="Dismiss notification" className="ml-2 shrink-0 rounded p-0.5 hover:bg-white/10 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary-500/50">
        <XMarkIcon className="h-4 w-4" />
      </button>
    </div>
  );
}
