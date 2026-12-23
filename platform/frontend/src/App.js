import { Suspense, lazy } from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { Toaster } from 'react-hot-toast';
import { AuthProvider, useAuth } from './context/AuthContext';
import { LanguageProvider } from './context/LanguageContext';
import AppLayout from './components/layout/AppLayout';
import { ROUTES } from './constants/routes';

import LoginPage          from './pages/auth/LoginPage';
import AuthCallbackPage   from './pages/auth/AuthCallbackPage';
import DashboardPage      from './pages/dashboard/DashboardPage';
import EmployeesPage      from './pages/employees/EmployeesPage';
import DepartmentsPage    from './pages/departments/DepartmentsPage';
import BranchesPage       from './pages/branches/BranchesPage';
import DesignationsPage   from './pages/designations/DesignationsPage';
import TeamsPage          from './pages/teams/TeamsPage';
import CompanyPage        from './pages/company/CompanyPage';
import AssetsPage         from './pages/assets/AssetsPage';
import DocumentsPage      from './pages/documents/DocumentsPage';
import TransfersPage      from './pages/transfers/TransfersPage';
import PromotionsPage     from './pages/promotions/PromotionsPage';
import ProbationPage      from './pages/probation/ProbationPage';
import OnboardingPage     from './pages/onboarding/OnboardingPage';
import OffboardingPage    from './pages/offboarding/OffboardingPage';
import SkillsPage         from './pages/skills/SkillsPage';
import UsersPage          from './pages/users/UsersPage';
import NotificationsPage  from './pages/notifications/NotificationsPage';
import ReportsPage        from './pages/reports/ReportsPage';
import RolesPage          from './pages/roles/RolesPage';
import AuditPage          from './pages/audit/AuditPage';
import ProfilePage        from './pages/profile/ProfilePage';
import ChatPage           from './pages/chat/ChatPage';
import AttendancePage     from './pages/attendance/AttendancePage';
import LeavePage          from './pages/leave/LeavePage';
import EmployeeDetailPage from './pages/employees/EmployeeDetailPage';
import RecruitmentPage    from './pages/recruitment/RecruitmentPage';
import PerformancePage    from './pages/performance/PerformancePage';
import ProjectsPage       from './pages/projects/ProjectsPage';
import HelpdeskPage       from './pages/helpdesk/HelpdeskPage';
import TimesheetPage      from './pages/timesheet/TimesheetPage';
import ExpensePage        from './pages/expense/ExpensePage';
import AnnouncementsPage  from './pages/announcements/AnnouncementsPage';
import RemindersPage      from './pages/reminders/RemindersPage';
import CalendarPage       from './pages/calendar/CalendarPage';
import OvertimePage       from './pages/overtime/OvertimePage';
import SeparationPage     from './pages/separation/SeparationPage';
import FeedbackPage       from './pages/feedback/FeedbackPage';
import OrgChartPage       from './pages/orgchart/OrgChartPage';
import OkrPage            from './pages/okr/OkrPage';
import PayrollPage        from './pages/payroll/PayrollPage';
import PayslipsPage       from './pages/payroll/PayslipsPage';
import ApprovalsPage     from './pages/approvals/ApprovalsPage';
import WorkflowPage       from './pages/workflow/WorkflowPage';

// Public website is code-split so the authenticated app bundle is unaffected.
const HomePage  = lazy(() => import('./pages/public/HomePage'));
const LegalPage = lazy(() => import('./pages/public/LegalPage'));
const PublicShell = lazy(() => import('./pages/public/PublicShell'));

const queryClient = new QueryClient({
  defaultOptions: { queries: { retry: 1, staleTime: 60000 } },
});

function ProtectedRoute({ children }) {
  const { isAuthenticated } = useAuth();
  return isAuthenticated ? children : <Navigate to={ROUTES.LOGIN} replace />;
}

function AppRoutes() {
  return (
    <Suspense fallback={null}>
    <Routes>
      {/* Public website (no auth required) */}
      <Route path={ROUTES.HOME} element={<HomePage />} />
      <Route path="/privacy" element={<LegalPage kind="privacy" />} />
      <Route path="/terms" element={<LegalPage kind="terms" />} />
      <Route path={ROUTES.LOGIN} element={<PublicShell><LoginPage /></PublicShell>} />
      <Route path="/auth/callback" element={<AuthCallbackPage />} />
      <Route
        path="/*"
        element={
          <ProtectedRoute>
            <AppLayout>
              <Routes>
                <Route path="/dashboard"    element={<DashboardPage />} />
                <Route path="/employees"    element={<EmployeesPage />} />
                <Route path="/departments"  element={<DepartmentsPage />} />
                <Route path="/branches"     element={<BranchesPage />} />
                <Route path="/designations" element={<DesignationsPage />} />
                <Route path="/teams"        element={<TeamsPage />} />
                <Route path="/company"      element={<CompanyPage />} />
                <Route path="/assets"       element={<AssetsPage />} />
                <Route path="/documents"    element={<DocumentsPage />} />
                <Route path="/transfers"    element={<TransfersPage />} />
                <Route path="/promotions"   element={<PromotionsPage />} />
                <Route path="/probation"    element={<ProbationPage />} />
                <Route path="/onboarding"   element={<OnboardingPage />} />
                <Route path="/offboarding"  element={<OffboardingPage />} />
                <Route path="/skills"       element={<SkillsPage />} />
                <Route path="/users"        element={<UsersPage />} />
                <Route path="/notifications" element={<NotificationsPage />} />
                <Route path="/reports"      element={<ReportsPage />} />
                <Route path="/roles"        element={<RolesPage />} />
                <Route path="/audit"        element={<AuditPage />} />
                <Route path="/profile"      element={<ProfilePage />} />
                <Route path="/chat"         element={<ChatPage />} />
                <Route path="/attendance"   element={<AttendancePage />} />
                <Route path="/leave"        element={<LeavePage />} />
                <Route path="/employees/:id"  element={<EmployeeDetailPage />} />
                <Route path="/recruitment"    element={<RecruitmentPage />} />
                <Route path="/performance"    element={<PerformancePage />} />
                <Route path="/goals"          element={<PerformancePage />} />
                <Route path="/appraisals"     element={<PerformancePage />} />
                <Route path="/projects"       element={<ProjectsPage />} />
                <Route path="/helpdesk"       element={<HelpdeskPage />} />
                <Route path="/timesheet"      element={<TimesheetPage />} />
                <Route path="/expenses"       element={<ExpensePage />} />
                <Route path="/announcements"  element={<AnnouncementsPage />} />
                <Route path="/reminders"      element={<RemindersPage />} />
                <Route path="/calendar"       element={<CalendarPage />} />
                <Route path="/overtime"       element={<OvertimePage />} />
                <Route path="/separation"     element={<SeparationPage />} />
                <Route path="/feedback"       element={<FeedbackPage />} />
                <Route path="/org-chart"      element={<OrgChartPage />} />
                <Route path="/okr"            element={<OkrPage />} />
                <Route path="/payroll"        element={<PayrollPage />} />
                <Route path="/payslips"       element={<PayslipsPage />} />
                <Route path="/approvals"      element={<ApprovalsPage />} />
                <Route path="/workflows"      element={<WorkflowPage />} />
                <Route path="*"              element={<Navigate to={ROUTES.DASHBOARD} replace />} />
              </Routes>
            </AppLayout>
          </ProtectedRoute>
        }
      />
    </Routes>
    </Suspense>
  );
}

export default function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <AuthProvider>
          <LanguageProvider>
            <AppRoutes />
            <Toaster position="top-right" toastOptions={{ duration: 3000 }} />
          </LanguageProvider>
        </AuthProvider>
      </BrowserRouter>
    </QueryClientProvider>
  );
}
