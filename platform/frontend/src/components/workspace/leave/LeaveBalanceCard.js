import { CalendarDays } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { ACCENTS, fmtDays, num } from './leaveConfig';

/** One leave category: remaining days up front, used / pending / total underneath. */
export default function LeaveBalanceCard({ balance, index }) {
  const { t } = useTranslation();
  const a = ACCENTS[index % ACCENTS.length];
  const total = num(balance.totalDays) + num(balance.carriedForwardDays);
  const used = num(balance.usedDays);
  const pending = num(balance.pendingDays);
  const remaining = balance.remainingDays ?? Math.max(0, total - used - pending);
  const usedPct = total > 0 ? Math.min(100, (used / total) * 100) : 0;
  const pendingPct = total > 0 ? Math.min(100 - usedPct, (pending / total) * 100) : 0;
  return (
    <article className="rounded-2xl border border-line bg-white p-4 shadow-card transition-all duration-150 hover:-translate-y-0.5 hover:shadow-card-hover motion-reduce:transition-none motion-reduce:hover:translate-y-0">
      <div className="flex items-center gap-2.5">
        <span className={`grid h-8 w-8 shrink-0 place-items-center rounded-lg ${a.icon}`} aria-hidden="true"><CalendarDays size={16} strokeWidth={1.85} /></span>
        <h3 className="truncate text-sm font-medium text-slate-600" title={balance.leaveTypeName}>{balance.leaveTypeName}</h3>
      </div>
      <p className="mt-3 flex items-baseline gap-1.5">
        <span className="text-3xl font-semibold tabular-nums tracking-tight text-ink">{fmtDays(remaining)}</span>
        <span className="text-xs text-slate-500">{total > 0 ? t('workspace.leave.ofDays', { total: fmtDays(total) }) : t('workspace.leave.noAllocation')}</span>
      </p>
      <div
        className="mt-3 flex h-1.5 overflow-hidden rounded-full bg-slate-100" role="progressbar" aria-valuemin={0} aria-valuemax={total} aria-valuenow={used}
        aria-label={t('workspace.leave.usedOf', { used: fmtDays(used), total: fmtDays(total) })}
      >
        <div className={`h-full ${a.bar} transition-all duration-nav ease-nav`} style={{ width: `${usedPct}%` }} />
        <div className={`h-full ${a.soft} transition-all duration-nav ease-nav`} style={{ width: `${pendingPct}%` }} />
      </div>
      <p className="mt-2 flex justify-between text-xs text-slate-500">
        <span>{t('workspace.leave.used')}: <b className="font-semibold text-slate-700">{fmtDays(used)}</b></span>
        {pending > 0 && <span>{t('workspace.leave.pending')}: <b className="font-semibold text-slate-700">{fmtDays(pending)}</b></span>}
      </p>
    </article>
  );
}
