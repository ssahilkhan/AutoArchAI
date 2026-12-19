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

export interface DocumentMetadata {
  pageCount: number | null;
  wordCount: number | null;
  characterCount: number | null;
  lineCount: number | null;
  paragraphCount: number | null;
  language: string | null;
  encoding: string | null;
  processingStatus: "PENDING" | "PROCESSING" | "COMPLETED" | "FAILED";
}

export interface DocumentVersion {
  versionNumber: number;
  fileSize: number;
  checksumSha256: string;
  uploadedBy: string;
  uploadedAt: string;
}

export interface DocumentResponse {
  id: string;
  projectId: string;
  originalFilename: string;
  fileExtension: string;
  mimeType: string;
  fileSize: number;
  uploadStatus: "UPLOADED" | "VALIDATING" | "STORED" | "FAILED" | "ARCHIVED";
  currentVersion: number;
  checksumSha256: string;
  metadata: DocumentMetadata | null;
  versions: DocumentVersion[];
  createdAt: string;
  updatedAt: string;
}

export interface DocumentUploadResponse {
  documentId: string;
  projectId: string;
  originalFilename: string;
  fileExtension: string;
  fileSize: number;
  checksumSha256: string;
  versionNumber: number;
  status: string;
}
