import { useMutation, useQueryClient } from '@tanstack/react-query';
import { RefreshCw } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { attendanceApi } from '../../api/services';
import OrganizationOverview from '../../components/dashboard/OrganizationOverview';
import ClockCard from '../../components/workspace/attendance/ClockCard';
import QuickActions from '../../components/workspace/dashboard/QuickActions';
import {
  LeaveOverviewWidget, MonthAttendanceWidget, RecentActivityWidget, RecentLeaveWidget, UpcomingEventsWidget,
} from '../../components/workspace/dashboard/WorkspaceWidgets';
import { WsButton } from '../../components/workspace/FormFields';
import WorkspaceHeader from '../../components/workspace/WorkspaceHeader';
import { useAuth } from '../../context/AuthContext';
import { useLanguage } from '../../context/LanguageContext';
import { useDashboard } from '../../hooks/useDashboard';
import { useAttendanceMonth, useAttendanceToday, useMyProfile } from '../../hooks/useWorkspace';
import { toastError, toastSuccess } from '../../utils/errorHandler';
import { fmtDate } from '../../utils/format';
import { displayName } from '../../utils/userDisplay';

/**
 * My Workspace dashboard: a personal overview for the signed-in employee.
 * The organisation-wide HR analytics that used to be the whole page now sit underneath,
 * and only render for users whose account can read them.
 */
export default function DashboardPage() {
  const { t } = useTranslation();
  const qc = useQueryClient();
  const { user } = useAuth();
  const { currentLang } = useLanguage();
  const { refreshAll, isFetching: orgFetching } = useDashboard();
  const profileQ = useMyProfile();
  const todayQ = useAttendanceToday();
  const now = new Date();
  const monthQ = useAttendanceMonth(now.getFullYear(), now.getMonth());

  const name = profileQ.data?.firstName || displayName(user).split(' ')[0];
  const hour = now.getHours();
  const greeting = hour < 12 ? 'greetingMorning' : hour < 18 ? 'greetingAfternoon' : 'greetingEvening';

  const refreshAttendance = () => { qc.invalidateQueries({ queryKey: ['attendance-today'] }); qc.invalidateQueries({ queryKey: ['attendance-month'] }); };
  const clockIn = useMutation({ mutationFn: attendanceApi.clockIn, onSuccess: () => { refreshAttendance(); toastSuccess(t('workspace.attendance.clockedIn')); }, onError: toastError });
  const clockOut = useMutation({ mutationFn: attendanceApi.clockOut, onSuccess: () => { refreshAttendance(); toastSuccess(t('workspace.attendance.clockedOut')); }, onError: toastError });
  const busy = clockIn.isPending || clockOut.isPending;
  const toggleClock = () => (todayQ.data?.clockIn && !todayQ.data?.clockOut ? clockOut.mutate() : clockIn.mutate());

  const refreshAll2 = () => {
    ['my-profile', 'attendance-today', 'attendance-month', 'leave-balance', 'leave-requests', 'holidays', 'announcements', 'notifications'].forEach((k) => qc.invalidateQueries({ queryKey: [k] }));
    qc.invalidateQueries({ queryKey: ['notifications-list'] });
    refreshAll();
  };

  return (
    <div>
      <WorkspaceHeader
        title={`${t(`shell.dashboard.${greeting}`)}${name ? `, ${name}` : ''}`}
        description={`${t('workspace.dashboard.subtitle')} \u00b7 ${fmtDate(now, currentLang, { weekday: 'long', day: 'numeric', month: 'long' })}`}
        actions={(
          <WsButton variant="secondary" onClick={refreshAll2} disabled={orgFetching}>
            <RefreshCw size={14} className={orgFetching ? 'animate-spin' : ''} aria-hidden="true" />{t('shell.dashboard.refresh')}
          </WsButton>
        )}
      />

      <div className="space-y-5">
        <div className="grid gap-5 lg:grid-cols-3">
          <div className="lg:col-span-2">
            <ClockCard record={todayQ.data} loading={todayQ.isLoading} busy={busy} onClockIn={() => clockIn.mutate()} onClockOut={() => clockOut.mutate()} />
          </div>
          <QuickActions attendance={todayQ.data} onClock={toggleClock} clockBusy={busy} />
        </div>

        <div className="grid gap-5 md:grid-cols-2 xl:grid-cols-3">
          <MonthAttendanceWidget records={monthQ.data} loading={monthQ.isLoading} error={monthQ.isError} onRetry={monthQ.refetch} />
          <LeaveOverviewWidget />
          <div className="md:col-span-2 xl:col-span-1"><UpcomingEventsWidget /></div>
        </div>

        <div className="grid gap-5 lg:grid-cols-3">
          <div className="lg:col-span-2"><RecentActivityWidget /></div>
          <RecentLeaveWidget />
        </div>
      </div>

      <OrganizationOverview />
    </div>
  );
}
