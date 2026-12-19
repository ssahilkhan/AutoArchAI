import { lazy, Suspense } from "react";
import { Routes, Route } from "react-router-dom";
import { AuthLayout } from "@/layouts/AuthLayout";
import { AppShell } from "@/layouts/AppShell";
import { ProtectedRoute } from "@/routes/protected";
import { LoginPage } from "@/features/auth/pages/LoginPage";
import { RegisterPage } from "@/features/auth/pages/RegisterPage";
import { TestSupabase } from "@/pages/TestSupabase";
import { PageLoader } from "@/components";

const DashboardPage = lazy(() => import("@/pages/DashboardPage").then((m) => ({ default: m.DashboardPage })));
const ProjectsPage = lazy(() => import("@/pages/ProjectsPage").then((m) => ({ default: m.ProjectsPage })));
const ProjectDetailPage = lazy(() => import("@/pages/ProjectDetailPage").then((m) => ({ default: m.ProjectDetailPage })));
const DocumentsPage = lazy(() => import("@/pages/DocumentsPage").then((m) => ({ default: m.DocumentsPage })));
const RequirementsPage = lazy(() => import("@/pages/RequirementsPage").then((m) => ({ default: m.RequirementsPage })));
const ArchitecturePage = lazy(() => import("@/pages/ArchitecturePage").then((m) => ({ default: m.ArchitecturePage })));
const TechnologyPage = lazy(() => import("@/pages/TechnologyPage").then((m) => ({ default: m.TechnologyPage })));
const ValidationPage = lazy(() => import("@/pages/ValidationPage").then((m) => ({ default: m.ValidationPage })));
const QualityPage = lazy(() => import("@/pages/QualityPage").then((m) => ({ default: m.QualityPage })));
const ReportsPage = lazy(() => import("@/pages/ReportsPage").then((m) => ({ default: m.ReportsPage })));
const SettingsPage = lazy(() => import("@/pages/SettingsPage").then((m) => ({ default: m.SettingsPage })));
const ProfilePage = lazy(() => import("@/pages/ProfilePage").then((m) => ({ default: m.ProfilePage })));
const NotFoundPage = lazy(() => import("@/pages/NotFoundPage").then((m) => ({ default: m.NotFoundPage })));
const PipelinePage = lazy(() => import("@/pages/PipelinePage").then((m) => ({ default: m.PipelinePage })));
const ResultsPage = lazy(() => import("@/pages/ResultsPage").then((m) => ({ default: m.ResultsPage })));
const ArchitectureStudioPage = lazy(() => import("@/pages/ArchitectureStudioPage").then((m) => ({ default: m.ArchitectureStudioPage })));
const ExecutiveDashboardPage = lazy(() => import("@/pages/ExecutiveDashboardPage").then((m) => ({ default: m.ExecutiveDashboardPage })));
const ExportCenterPage = lazy(() => import("@/pages/ExportCenterPage").then((m) => ({ default: m.ExportCenterPage })));

export default function App() {
  return (
    <Suspense fallback={<PageLoader text="Loading..." />}>
      <Routes>
        <Route element={<AuthLayout />}>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/test-supabase" element={<TestSupabase />} />
        </Route>
        <Route element={<ProtectedRoute />}>
          <Route element={<AppShell />}>
            <Route path="/" element={<DashboardPage />} />
            <Route path="/projects" element={<ProjectsPage />} />
            <Route path="/projects/:projectId" element={<ProjectDetailPage />} />
            <Route path="/projects/:projectId/documents" element={<DocumentsPage />} />
            <Route path="/projects/:projectId/pipeline" element={<PipelinePage />} />
            <Route path="/projects/:projectId/results" element={<ResultsPage />} />
            <Route path="/projects/:projectId/architecture-studio" element={<ArchitectureStudioPage />} />
            <Route path="/projects/:projectId/executive-dashboard" element={<ExecutiveDashboardPage />} />
            <Route path="/projects/:projectId/export" element={<ExportCenterPage />} />
            <Route path="/projects/:projectId/requirements" element={<RequirementsPage />} />
            <Route path="/projects/:projectId/architecture" element={<ArchitecturePage />} />
            <Route path="/projects/:projectId/technology" element={<TechnologyPage />} />
            <Route path="/projects/:projectId/validation" element={<ValidationPage />} />
            <Route path="/projects/:projectId/quality" element={<QualityPage />} />
            <Route path="/projects/:projectId/reports" element={<ReportsPage />} />
            <Route path="/settings" element={<SettingsPage />} />
            <Route path="/profile" element={<ProfilePage />} />
          </Route>
        </Route>
        <Route path="*" element={<NotFoundPage />} />
      </Routes>
    </Suspense>
  );
}
