import { Outlet } from "react-router-dom";

export function AuthLayout() {
  return (
    <div className="flex min-h-screen items-center justify-center bg-background px-4">
      <div className="w-full max-w-md">
        <div className="mb-8 text-center">
          <h1 className="text-3xl font-bold text-foreground">AutoArchAI</h1>
          <p className="mt-2 text-sm text-muted-foreground">Intelligent Architecture Platform</p>
        </div>
        <div className="rounded-2xl border border-border bg-card p-8 shadow-2xl">
          <Outlet />
        </div>
      </div>
    </div>
  );
}
