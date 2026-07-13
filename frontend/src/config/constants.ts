export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || "";
export const APP_NAME = "AutoArchAI";
export const APP_VERSION = "10.10.0";

export const STORAGE_KEYS = {
  ACCESS_TOKEN: "autoarchai_access_token",
  REFRESH_TOKEN: "autoarchai_refresh_token",
  THEME: "autoarchai_theme",
} as const;

export const ROUTES = {
  LOGIN: "/login",
  REGISTER: "/register",
  DASHBOARD: "/",
  PROJECTS: "/projects",
  PROJECT_DETAIL: "/projects/:projectId",
  DOCUMENTS: "/projects/:projectId/documents",
  PIPELINE: "/projects/:projectId/pipeline",
  RESULTS: "/projects/:projectId/results",
  ARCHITECTURE_STUDIO: "/projects/:projectId/architecture-studio",
  EXECUTIVE_DASHBOARD: "/projects/:projectId/executive-dashboard",
  EXPORT_CENTER: "/projects/:projectId/export",
  REQUIREMENTS: "/projects/:projectId/requirements",
  ARCHITECTURE: "/projects/:projectId/architecture",
  TECHNOLOGY: "/projects/:projectId/technology",
  VALIDATION: "/projects/:projectId/validation",
  QUALITY: "/projects/:projectId/quality",
  REPORTS: "/projects/:projectId/reports",
  SETTINGS: "/settings",
  PROFILE: "/profile",
} as const;
