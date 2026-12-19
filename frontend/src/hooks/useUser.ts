import { useQuery } from "@tanstack/react-query";
import { authApi } from "@/api";
import { useAuthStore } from "@/store";

export function useCurrentUser() {
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated);
  const setUser = useAuthStore((s) => s.setUser);

  return useQuery({
    queryKey: ["currentUser"],
    queryFn: async () => {
      const response = await authApi.getMe();
      setUser(response.data);
      return response.data;
    },
    enabled: isAuthenticated,
    retry: false,
    staleTime: 300_000,
  });
}
