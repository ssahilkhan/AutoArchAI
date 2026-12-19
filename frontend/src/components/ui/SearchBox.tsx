import { MagnifyingGlassIcon } from "@heroicons/react/24/outline";
import { cn } from "@/utils";
import type { InputHTMLAttributes } from "react";

interface SearchBoxProps extends Omit<InputHTMLAttributes<HTMLInputElement>, "size"> {
  onSearch?: (value: string) => void;
}

export function SearchBox({ className, onSearch, ...props }: SearchBoxProps) {
  return (
    <div className={cn("relative", className)}>
      <MagnifyingGlassIcon className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
      <input
        type="text"
        className="w-full rounded-lg border border-border bg-muted py-2 pl-10 pr-4 text-sm text-foreground placeholder-muted-foreground/50 focus:border-primary-500 focus:outline-none focus:ring-1 focus:ring-primary-500"
        onChange={(e) => onSearch?.(e.target.value)}
        {...props}
      />
    </div>
  );
}
