import { apiClient } from "./client";
import type { ApiResponse } from "@/types";

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
}

export interface AuthTokens {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
}

export interface UserProfile {
  id: string;
  firstName: string;
  lastName: string;
  email: string;
  role: string;
  accountStatus: string;
  emailVerified: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  user: UserProfile;
}

export const authApi = {
  login: (data: LoginRequest) =>
    apiClient.post<ApiResponse<LoginResponse>>("/api/auth/login", data).then((r) => r.data),

  register: (data: RegisterRequest) =>
    apiClient.post<ApiResponse<LoginResponse>>("/api/auth/register", data).then((r) => r.data),

  logout: () =>
    apiClient.post<ApiResponse<null>>("/api/auth/logout").then((r) => r.data),

  getMe: () =>
    apiClient.get<ApiResponse<UserProfile>>("/api/users/me").then((r) => r.data),

  refresh: (refreshToken: string) =>
    apiClient.post<ApiResponse<AuthTokens>>("/api/auth/refresh", { refreshToken }).then((r) => r.data),
};
