import { Routes, Route } from "react-router-dom";
import { AuthLayout } from "@/layouts/AuthLayout";
import { AppShell } from "@/layouts/AppShell";
import { ProtectedRoute } from "@/routes/protected";
import { LoginPage } from "@/features/auth/pages/LoginPage";
import { RegisterPage } from "@/features/auth/pages/RegisterPage";
import { DashboardPage } from "@/pages/DashboardPage";
import { ProjectsPage } from "@/pages/ProjectsPage";
import { ProjectDetailPage } from "@/pages/ProjectDetailPage";
import { DocumentsPage } from "@/pages/DocumentsPage";
import { RequirementsPage } from "@/pages/RequirementsPage";
import { ArchitecturePage } from "@/pages/ArchitecturePage";
import { TechnologyPage } from "@/pages/TechnologyPage";
import { ValidationPage } from "@/pages/ValidationPage";
import { QualityPage } from "@/pages/QualityPage";
import { ReportsPage } from "@/pages/ReportsPage";
import { SettingsPage } from "@/pages/SettingsPage";
import { ProfilePage } from "@/pages/ProfilePage";
import { NotFoundPage } from "@/pages/NotFoundPage";
import { PipelinePage } from "@/pages/PipelinePage";
import { ResultsPage } from "@/pages/ResultsPage";
import { ArchitectureStudioPage } from "@/pages/ArchitectureStudioPage";
import { ExecutiveDashboardPage } from "@/pages/ExecutiveDashboardPage";
import { ExportCenterPage } from "@/pages/ExportCenterPage";

export default function App() {
  return (
    <Routes>
      <Route element={<AuthLayout />}>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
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
  );
}
