import { Link } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { Bell, CalendarClock, CalendarDays, Megaphone, PartyPopper } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { announcementsApi } from '../../../api/services';
import { useLanguage } from '../../../context/LanguageContext';
import { useNotifications } from '../../../hooks/useNotifications';
import { useHolidays, useLeaveBalances, useMyLeaveRequests } from '../../../hooks/useWorkspace';
import { errorInfo } from '../../../utils/apiError';
import { fmtDate, todayISO } from '../../../utils/format';
import { formatDateTime } from '../../../utils/dateUtils';
import { STATUS, SUMMARY_KEYS } from '../attendance/attendanceConfig';
import { ACCENTS, fmtDays, LEAVE_TONE, num } from '../leave/leaveConfig';
import StatusPill from '../StatusPill';
import WorkspaceCard from '../WorkspaceCard';
import WorkspaceEmptyState from '../WorkspaceEmptyState';
import WorkspaceError from '../WorkspaceError';
import WorkspaceLoading from '../WorkspaceLoading';

const viewAll = (to, label) => (
  <Link to={to} className="rounded text-xs font-medium text-indigo-600 outline-none hover:text-indigo-700 focus-visible:ring-2 focus-visible:ring-brand-primary">{label}</Link>
);

/** This month's attendance counts (same data as My Attendance). */
export function MonthAttendanceWidget({ records, loading, error, onRetry }) {
  const { t } = useTranslation();
  const counts = (records || []).reduce((a, r) => { a[r.status] = (a[r.status] || 0) + 1; return a; }, {});
  return (
    <WorkspaceCard title={t('workspace.dashboard.monthAttendance')} action={viewAll('/attendance', t('workspace.dashboard.viewAll'))} className="h-full" bodyClassName="p-0">
      {loading ? <WorkspaceLoading variant="rows" rows={3} label={t('workspace.common.loading')} />
        : error ? <WorkspaceError compact title={t('workspace.attendance.loadError')} onRetry={onRetry} retryLabel={t('workspace.common.retry')} />
          : (
            <ul className="grid grid-cols-2 gap-px bg-line">
              {SUMMARY_KEYS.map((k) => (
                <li key={k} className="bg-white p-4">
                  <p className="flex items-center gap-2 text-xs text-slate-500"><span className={`h-2 w-2 rounded-full ${STATUS[k].dot}`} aria-hidden="true" />{t(`workspace.attendance.status.${k}`)}</p>
                  <p className="mt-1 text-2xl font-semibold tabular-nums text-ink">{counts[k] || 0}</p>
                </li>
              ))}
            </ul>
          )}
    </WorkspaceCard>
  );
}

/** Leave balances (top categories) plus upcoming approved leave. */
export function LeaveOverviewWidget() {
  const { t } = useTranslation();
  const { currentLang } = useLanguage();
  const balances = useLeaveBalances();
  const requests = useMyLeaveRequests();
  const today = todayISO();
  const upcoming = (requests.data || []).filter((r) => r.status === 'APPROVED' && r.endDate >= today).sort((a, b) => (a.startDate > b.startDate ? 1 : -1)).slice(0, 2);
  const loading = balances.isLoading || requests.isLoading;
  return (
    <WorkspaceCard title={t('workspace.dashboard.leaveOverview')} action={viewAll('/leave', t('workspace.dashboard.viewAll'))} className="h-full" bodyClassName="p-5">
      {loading ? <WorkspaceLoading variant="rows" rows={3} label={t('workspace.common.loading')} />
        : balances.isError ? <WorkspaceError compact title={t('workspace.leave.balancesError')} description={errorInfo(balances.error).message} onRetry={balances.refetch} retryLabel={t('workspace.common.retry')} />
          : (balances.data || []).length === 0 ? <WorkspaceEmptyState compact icon={CalendarDays} title={t('workspace.leave.noBalancesTitle')} description={t('workspace.leave.noBalancesDesc')} />
            : (
              <div className="space-y-4">
                <ul className="space-y-3">
                  {balances.data.slice(0, 4).map((b, i) => {
                    const total = num(b.totalDays) + num(b.carriedForwardDays);
                    const pct = total > 0 ? Math.min(100, (num(b.usedDays) / total) * 100) : 0;
                    return (
                      <li key={b.id || b.leaveTypeId}>
                        <div className="flex items-baseline justify-between text-sm"><span className="truncate text-slate-600">{b.leaveTypeName}</span><span className="font-semibold tabular-nums text-ink">{fmtDays(b.remainingDays)}<span className="ms-1 text-xs font-normal text-slate-400">{t('workspace.leave.daysLeft')}</span></span></div>
                        <div className="mt-1.5 h-1.5 overflow-hidden rounded-full bg-slate-100"><div className={`h-full rounded-full ${ACCENTS[i % ACCENTS.length].bar}`} style={{ width: `${pct}%` }} /></div>
                      </li>
                    );
                  })}
                </ul>
                <div className="border-t border-line pt-4">
                  <p className="mb-2 text-xs font-semibold uppercase tracking-wide text-slate-500">{t('workspace.dashboard.upcomingLeave')}</p>
                  {upcoming.length === 0 ? <p className="text-sm text-slate-400">{t('workspace.dashboard.noUpcomingLeave')}</p> : (
                    <ul className="space-y-2">
                      {upcoming.map((r) => (
                        <li key={r.id} className="flex items-center justify-between gap-2 rounded-xl bg-slate-50 px-3 py-2 text-sm">
                          <span className="truncate font-medium text-ink">{r.leaveTypeName}</span>
                          <span className="shrink-0 text-xs text-slate-500">{fmtDate(r.startDate, currentLang, { day: 'numeric', month: 'short' })} {'\u2013'} {fmtDate(r.endDate, currentLang, { day: 'numeric', month: 'short' })}</span>
                        </li>
                      ))}
                    </ul>
                  )}
                </div>
              </div>
            )}
    </WorkspaceCard>
  );
}

/** Next company holidays and latest announcements. */
export function UpcomingEventsWidget() {
  const { t } = useTranslation();
  const { currentLang } = useLanguage();
  const today = todayISO();
  const holidays = useHolidays(new Date().getFullYear());
  const news = useQuery({
    queryKey: ['announcements', 'latest'],
    queryFn: () => announcementsApi.list({ page: 0, size: 3 }),
    select: (r) => r?.data?.data?.content || r?.data?.data || [],
    retry: false,
  });
  const next = (holidays.data || []).filter((h) => h.date >= today).sort((a, b) => (a.date > b.date ? 1 : -1)).slice(0, 3);
  const items = news.data || [];
  const loading = holidays.isLoading || news.isLoading;
  return (
    <WorkspaceCard title={t('workspace.dashboard.upcomingEvents')} action={viewAll('/announcements', t('workspace.dashboard.viewAll'))} className="h-full" bodyClassName="p-5">
      {loading ? <WorkspaceLoading variant="rows" rows={3} label={t('workspace.common.loading')} /> : (
        <div className="space-y-5">
          <div>
            <p className="mb-2 flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wide text-slate-500"><PartyPopper size={13} aria-hidden="true" />{t('workspace.dashboard.holidays')}</p>
            {holidays.isError ? <p className="text-sm text-slate-400">{t('workspace.dashboard.holidaysError')}</p>
              : next.length === 0 ? <p className="text-sm text-slate-400">{t('workspace.dashboard.noHolidays')}</p> : (
                <ul className="space-y-2">
                  {next.map((h) => (
                    <li key={h.id || h.date} className="flex items-center gap-3">
                      <span className="grid h-10 w-10 shrink-0 place-items-center rounded-xl bg-violet-50 text-center leading-none text-violet-700">
                        <span><span className="block text-sm font-semibold">{new Date(`${h.date}T00:00:00`).getDate()}</span><span className="block text-[9px] uppercase">{fmtDate(h.date, currentLang, { month: 'short' })}</span></span>
                      </span>
                      <span className="min-w-0"><span className="block truncate text-sm font-medium text-ink">{h.name}</span><span className="block text-xs text-slate-500">{fmtDate(h.date, currentLang, { weekday: 'long' })}</span></span>
                    </li>
                  ))}
                </ul>
              )}
          </div>
          <div className="border-t border-line pt-4">
            <p className="mb-2 flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wide text-slate-500"><Megaphone size={13} aria-hidden="true" />{t('workspace.dashboard.announcements')}</p>
            {news.isError ? <p className="text-sm text-slate-400">{t('workspace.dashboard.announcementsError')}</p>
              : items.length === 0 ? <p className="text-sm text-slate-400">{t('workspace.dashboard.noAnnouncements')}</p> : (
                <ul className="space-y-2">{items.map((a) => <li key={a.id} className="truncate rounded-xl bg-slate-50 px-3 py-2 text-sm text-slate-700" title={a.title}>{a.title}</li>)}</ul>
              )}
          </div>
        </div>
      )}
    </WorkspaceCard>
  );
}

/** Latest notifications for the signed-in user (real activity from the notifications API). */
export function RecentActivityWidget() {
  const { t } = useTranslation();
  const { notifications, isLoading, isError, refetch } = useNotifications();
  const list = notifications.slice(0, 5);
  return (
    <WorkspaceCard title={t('workspace.dashboard.recentActivity')} action={viewAll('/notifications', t('workspace.dashboard.viewAll'))} className="h-full" bodyClassName="p-0">
      {isLoading ? <WorkspaceLoading variant="rows" rows={4} label={t('workspace.common.loading')} />
        : isError ? <WorkspaceError compact title={t('shell.topbar.notifError')} onRetry={refetch} retryLabel={t('workspace.common.retry')} />
          : list.length === 0 ? <WorkspaceEmptyState compact icon={Bell} title={t('workspace.dashboard.noActivityTitle')} description={t('workspace.dashboard.noActivityDesc')} />
            : (
              <ul className="divide-y divide-line">
                {list.map((n) => (
                  <li key={n.id} className="flex gap-3 px-5 py-3">
                    <span className={`mt-1.5 h-2 w-2 shrink-0 rounded-full ${n.read ? 'bg-slate-200' : 'bg-indigo-500'}`} aria-hidden="true" />
                    <span className="min-w-0 flex-1"><span className="block truncate text-sm font-medium text-ink">{n.title}</span><span className="line-clamp-1 text-xs text-slate-500">{n.message}</span></span>
                    <span className="shrink-0 text-[11px] text-slate-400">{formatDateTime(n.createdAt)}</span>
                  </li>
                ))}
              </ul>
            )}
    </WorkspaceCard>
  );
}

/** Most recent leave requests with their status. */
export function RecentLeaveWidget() {
  const { t } = useTranslation();
  const { currentLang } = useLanguage();
  const q = useMyLeaveRequests();
  const list = [...(q.data || [])].sort((a, b) => (a.startDate < b.startDate ? 1 : -1)).slice(0, 4);
  return (
    <WorkspaceCard title={t('workspace.dashboard.recentRequests')} action={viewAll('/leave', t('workspace.dashboard.viewAll'))} className="h-full" bodyClassName="p-0">
      {q.isLoading ? <WorkspaceLoading variant="rows" rows={3} label={t('workspace.common.loading')} />
        : q.isError ? <WorkspaceError compact title={t('workspace.leave.requestsError')} onRetry={q.refetch} retryLabel={t('workspace.common.retry')} />
          : list.length === 0 ? <WorkspaceEmptyState compact icon={CalendarClock} title={t('workspace.leave.emptyTitle')} description={t('workspace.leave.emptyDesc')} />
            : (
              <ul className="divide-y divide-line">
                {list.map((r) => (
                  <li key={r.id} className="flex items-center justify-between gap-3 px-5 py-3">
                    <span className="min-w-0"><span className="block truncate text-sm font-medium text-ink">{r.leaveTypeName}</span><span className="block text-xs text-slate-500">{fmtDate(r.startDate, currentLang, { day: 'numeric', month: 'short' })} {'\u2013'} {fmtDate(r.endDate, currentLang, { day: 'numeric', month: 'short' })} {'\u00b7'} {fmtDays(r.numberOfDays)} {t('workspace.leave.days').toLowerCase()}</span></span>
                    <StatusPill tone={LEAVE_TONE[r.status] || 'neutral'}>{t(`workspace.leave.statuses.${r.status}`, r.status)}</StatusPill>
                  </li>
                ))}
              </ul>
            )}
    </WorkspaceCard>
  );
}
