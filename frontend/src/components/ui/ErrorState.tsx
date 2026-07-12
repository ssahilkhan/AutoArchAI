import type { ReactNode } from "react";
import { ExclamationTriangleIcon } from "@heroicons/react/24/outline";
import { cn } from "@/utils";
import { Button } from "./Button";

interface ErrorStateProps {
  title?: string;
  description?: string;
  action?: ReactNode;
  onRetry?: () => void;
  className?: string;
}

export function ErrorState({
  title = "Something went wrong",
  description,
  action,
  onRetry,
  className,
}: ErrorStateProps) {
  return (
    <div className={cn("flex flex-col items-center justify-center py-20 text-center", className)}>
      <ExclamationTriangleIcon className="h-12 w-12 text-gray-600" />
      <h2 className="mt-4 text-xl font-semibold text-gray-300">{title}</h2>
      {description && (
        <p className="mt-2 max-w-md text-sm text-gray-500">{description}</p>
      )}
      <div className="mt-6 flex items-center gap-3">
        {action}
        {onRetry && (
          <Button variant="secondary" onClick={onRetry}>
            Try Again
          </Button>
        )}
      </div>
    </div>
  );
}
