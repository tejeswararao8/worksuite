import { CalendarPlus, LogIn, LogOut, ReceiptText, UserCog } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import WorkspaceCard from '../WorkspaceCard';

function Action({ icon: Icon, label, hint, onClick, disabled, tone }) {
  return (
    <button
      type="button" onClick={onClick} disabled={disabled}
      className="group flex items-center gap-3 rounded-xl border border-line bg-white p-3 text-start outline-none transition-all duration-150 hover:border-indigo-200 hover:bg-indigo-50/40 focus-visible:ring-2 focus-visible:ring-brand-primary disabled:cursor-not-allowed disabled:opacity-60 motion-reduce:transition-none"
    >
      <span className={`grid h-9 w-9 shrink-0 place-items-center rounded-lg ${tone} transition-transform group-hover:scale-105`} aria-hidden="true"><Icon size={17} strokeWidth={1.85} /></span>
      <span className="min-w-0">
        <span className="block truncate text-sm font-medium text-ink">{label}</span>
        <span className="block truncate text-xs text-slate-500">{hint}</span>
      </span>
    </button>
  );
}

/** Shortcuts to things the employee does most. Each one maps to an existing page or API. */
export default function QuickActions({ attendance, onClock, clockBusy }) {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const clockedIn = !!attendance?.clockIn && !attendance?.clockOut;
  const finished = !!attendance?.clockIn && !!attendance?.clockOut;
  return (
    <WorkspaceCard title={t('workspace.dashboard.quickActions')} className="h-full" bodyClassName="grid gap-2.5 p-4 sm:grid-cols-2 lg:grid-cols-1">
      <Action
        icon={clockedIn ? LogOut : LogIn} tone={clockedIn ? 'bg-rose-50 text-rose-600' : 'bg-emerald-50 text-emerald-600'}
        label={clockedIn ? t('workspace.attendance.clockOutAction') : t('workspace.attendance.clockInAction')}
        hint={finished ? t('workspace.attendance.dayComplete') : t('workspace.dashboard.qaClockHint')}
        onClick={onClock} disabled={clockBusy || finished}
      />
      <Action icon={CalendarPlus} tone="bg-indigo-50 text-indigo-600" label={t('workspace.leave.apply')} hint={t('workspace.dashboard.qaLeaveHint')}
        onClick={() => navigate('/leave', { state: { openApply: true, navId: 'myLeave' } })} />
      <Action icon={ReceiptText} tone="bg-sky-50 text-sky-600" label={t('workspace.dashboard.qaPayslips')} hint={t('workspace.dashboard.qaPayslipsHint')}
        onClick={() => navigate('/payslips', { state: { navId: 'payslips' } })} />
      <Action icon={UserCog} tone="bg-violet-50 text-violet-600" label={t('workspace.dashboard.qaProfile')} hint={t('workspace.dashboard.qaProfileHint')}
        onClick={() => navigate('/profile', { state: { navId: 'profile' } })} />
    </WorkspaceCard>
  );
}
