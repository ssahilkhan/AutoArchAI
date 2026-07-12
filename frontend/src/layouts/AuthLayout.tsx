import { Outlet } from "react-router-dom";

export function AuthLayout() {
  return (
    <div className="flex min-h-screen items-center justify-center bg-gray-950 px-4">
      <div className="w-full max-w-md">
        <div className="mb-8 text-center">
          <h1 className="text-3xl font-bold text-white">AutoArchAI</h1>
          <p className="mt-2 text-sm text-gray-400">Intelligent Architecture Platform</p>
        </div>
        <div className="rounded-2xl border border-gray-800 bg-gray-900 p-8 shadow-2xl">
          <Outlet />
        </div>
      </div>
    </div>
  );
}
