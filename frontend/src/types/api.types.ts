export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  statusCode: number | null;
  timestamp: string;
  path: string | null;
}

export interface PaginatedResponse<T> {
  data: T[];
  total: number;
  page: number;
  size: number;
}

export interface ApiError {
  success: boolean;
  message: string;
  statusCode: number;
  timestamp: string;
  path: string;
}

export interface ProjectResponse {
  id: string;
  ownerId: string;
  projectName: string;
  projectDescription: string | null;
  projectStatus: "DRAFT" | "ACTIVE" | "ARCHIVED" | "COMPLETED";
  createdAt: string;
  updatedAt: string;
}

export interface ProjectRequest {
  projectName: string;
  projectDescription?: string;
}
