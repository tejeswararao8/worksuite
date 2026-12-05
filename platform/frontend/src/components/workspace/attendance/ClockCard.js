import { useEffect, useState } from 'react';
import { CheckCircle2, Clock, LogIn, LogOut } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useLanguage } from '../../../context/LanguageContext';
import { fmtDate, fmtHours, fmtTime } from '../../../utils/format';
import { WsButton } from '../FormFields';
import StatusPill from '../StatusPill';
import { STATUS } from './attendanceConfig';

const minutesSince = (hhmm) => {
  if (!hhmm) return 0;
  const [h, m] = String(hhmm).split(':').map(Number);
  const now = new Date();
  return Math.max(0, now.getHours() * 60 + now.getMinutes() - (h * 60 + m));
};

/** Today's attendance and the clock in / out action. */
export default function ClockCard({ record, loading, onClockIn, onClockOut, busy }) {
  const { t } = useTranslation();
  const { currentLang } = useLanguage();
  const [, tick] = useState(0);
  const isIn = !!record?.clockIn && !record?.clockOut;
  const done = !!record?.clockIn && !!record?.clockOut;
  useEffect(() => {
    if (!isIn) return undefined;
    const id = setInterval(() => tick((n) => n + 1), 30000);
    return () => clearInterval(id);
  }, [isIn]);

  const mins = isIn ? minutesSince(record.clockIn) : 0;
  const stat = (Icon, label, value) => (
    <div className="min-w-[88px]">
      <p className="flex items-center gap-1.5 text-xs text-slate-500"><Icon size={13} aria-hidden="true" />{label}</p>
      <p className="mt-0.5 text-lg font-semibold tabular-nums text-ink">{value}</p>
    </div>
  );
  return (
    <section className="relative overflow-hidden rounded-2xl border border-line bg-white p-5 shadow-card sm:p-6 animate-rise">
      <div className="pointer-events-none absolute -end-16 -top-16 h-48 w-48 rounded-full bg-indigo-100/60 blur-3xl" aria-hidden="true" />
      <div className="relative flex flex-wrap items-center justify-between gap-5">
        <div>
          <p className="text-xs font-semibold uppercase tracking-wider text-slate-500">{t('workspace.attendance.today')}</p>
          <p className="mt-1 text-lg font-semibold text-ink">{fmtDate(new Date(), currentLang, { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' })}</p>
          <div className="mt-2">
            {loading ? <span className="block h-6 w-28 animate-pulse rounded-full bg-slate-100" />
              : record?.status ? <StatusPill tone={STATUS[record.status]?.tone || 'neutral'}>{t(`workspace.attendance.status.${record.status}`, record.status)}</StatusPill>
                : <StatusPill tone="neutral">{t('workspace.attendance.notClockedIn')}</StatusPill>}
          </div>
        </div>
        <div className="flex flex-wrap items-center gap-x-7 gap-y-3">
          {stat(LogIn, t('workspace.attendance.clockIn'), fmtTime(record?.clockIn))}
          {stat(LogOut, t('workspace.attendance.clockOut'), fmtTime(record?.clockOut))}
          {stat(Clock, t('workspace.attendance.worked'), isIn ? `${Math.floor(mins / 60)}h ${String(mins % 60).padStart(2, '0')}m` : fmtHours(record?.workingHours))}
        </div>
        <div>
          {!record?.clockIn && <WsButton onClick={onClockIn} disabled={busy || loading} className="min-w-[150px]"><LogIn size={16} aria-hidden="true" />{t('workspace.attendance.clockInAction')}</WsButton>}
          {isIn && <WsButton variant="danger" onClick={onClockOut} disabled={busy} className="min-w-[150px]"><LogOut size={16} aria-hidden="true" />{t('workspace.attendance.clockOutAction')}</WsButton>}
          {done && <span className="inline-flex h-10 items-center gap-2 rounded-lg bg-emerald-50 px-4 text-sm font-medium text-emerald-700"><CheckCircle2 size={16} aria-hidden="true" />{t('workspace.attendance.dayComplete')}</span>}
        </div>
      </div>
    </section>
  );
}