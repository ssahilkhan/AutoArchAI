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
