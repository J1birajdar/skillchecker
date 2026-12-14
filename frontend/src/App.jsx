import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { ProtectedRoute } from './components/layout/ProtectedRoute';
import { AppShell } from './components/layout/AppShell';
import { LandingPage } from './pages/LandingPage';
import { LoginPage } from './pages/LoginPage';
import { RegisterPage } from './pages/RegisterPage';
import { DashboardPage } from './pages/DashboardPage';
import { EmployeesPage } from './pages/EmployeesPage';
import { ProblemsPage } from './pages/ProblemsPage';
import { AssessmentReportPage } from './pages/AssessmentReportPage';
import { CandidateAssessmentPage } from './pages/CandidateAssessmentPage';

function PrivatePage({ children }) {
  return (
    <ProtectedRoute>
      <AppShell>{children}</AppShell>
    </ProtectedRoute>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<LandingPage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/assess/:accessCode" element={<CandidateAssessmentPage />} />
          <Route
            path="/dashboard"
            element={
              <PrivatePage>
                <DashboardPage />
              </PrivatePage>
            }
          />
          <Route
            path="/employees"
            element={
              <PrivatePage>
                <EmployeesPage />
              </PrivatePage>
            }
          />
          <Route
            path="/problems"
            element={
              <PrivatePage>
                <ProblemsPage />
              </PrivatePage>
            }
          />
          <Route
            path="/assessments/:id"
            element={
              <PrivatePage>
                <AssessmentReportPage />
              </PrivatePage>
            }
          />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
