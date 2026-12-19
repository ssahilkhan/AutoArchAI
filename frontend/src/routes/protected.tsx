import { Navigate, Outlet } from "react-router-dom";
import { useAuthStore } from "@/store";
import { useCurrentUser } from "@/hooks";
import { PageLoader } from "@/components";

function AuthInitializer() {
  const user = useAuthStore((s) => s.user);
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated);
  const { isLoading, isError } = useCurrentUser();

  if (isAuthenticated && !user && isLoading) {
    return <PageLoader text="Loading your session..." />;
  }

  if (isAuthenticated && isError) {
    return <Navigate to="/login" replace />;
  }

  return <Outlet />;
}

export function ProtectedRoute() {
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated);
  if (!isAuthenticated) return <Navigate to="/login" replace />;
  return <AuthInitializer />;
}
