import { useMemo, useState } from 'react';
import { ChevronLeft, ChevronRight, Eye, History } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useLanguage } from '../../../context/LanguageContext';
import { fmtDate, fmtHours, fmtTime } from '../../../utils/format';
import StatusPill from '../StatusPill';
import WorkspaceCard from '../WorkspaceCard';
import WorkspaceEmptyState from '../WorkspaceEmptyState';
import { STATUS, SUMMARY_KEYS } from './attendanceConfig';

const PAGE = 10;

/** Table of the month's attendance records with status filter and client-side pagination. */
export default function AttendanceHistory({ records, onView }) {
  const { t } = useTranslation();
  const { currentLang } = useLanguage();
  const [filter, setFilter] = useState('');
  const [page, setPage] = useState(0);
  const rows = useMemo(() => records.filter((r) => !filter || r.status === filter).sort((a, b) => (a.date < b.date ? 1 : -1)), [records, filter]);
  const pages = Math.max(1, Math.ceil(rows.length / PAGE));
  const shown = rows.slice(page * PAGE, page * PAGE + PAGE);
  const th = 'whitespace-nowrap px-4 py-3 text-start text-xs font-semibold uppercase tracking-wide text-slate-500';

  return (
    <WorkspaceCard
      title={t('workspace.attendance.history')} bodyClassName="p-0"
      action={(
        <select aria-label={t('workspace.attendance.filterStatus')} value={filter} onChange={(e) => { setFilter(e.target.value); setPage(0); }}
          className="h-9 rounded-lg border border-slate-300 bg-white px-2.5 text-[13px] text-slate-700 outline-none focus:border-brand-primary focus:ring-2 focus:ring-brand-primary/20">
          <option value="">{t('workspace.attendance.allStatuses')}</option>
          {[...SUMMARY_KEYS, 'WEEKEND'].map((k) => <option key={k} value={k}>{t(`workspace.attendance.status.${k}`)}</option>)}
        </select>
      )}
    >
      {rows.length === 0 ? (
        <WorkspaceEmptyState icon={History} title={t('workspace.attendance.historyEmpty')} description={t('workspace.attendance.historyEmptyDesc')} />
      ) : (
        <>
          <div className="app-scroll overflow-x-auto">
            <table className="w-full min-w-[640px] text-sm">
              <thead className="border-b border-line bg-slate-50/70">
                <tr>
                  <th scope="col" className={th}>{t('workspace.attendance.date')}</th>
                  <th scope="col" className={th}>{t('workspace.attendance.clockIn')}</th>
                  <th scope="col" className={th}>{t('workspace.attendance.clockOut')}</th>
                  <th scope="col" className={th}>{t('workspace.attendance.hours')}</th>
                  <th scope="col" className={th}>{t('workspace.attendance.statusCol')}</th>
                  <th scope="col" className={`${th} text-end`}>{t('workspace.attendance.actions')}</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-line">
                {shown.map((r) => (
                  <tr key={r.id || r.date} className="transition-colors hover:bg-slate-50/70">
                    <td className="whitespace-nowrap px-4 py-3 font-medium text-ink">{fmtDate(r.date, currentLang, { weekday: 'short', day: 'numeric', month: 'short' })}</td>
                    <td className="px-4 py-3 tabular-nums text-slate-600">{fmtTime(r.clockIn)}</td>
                    <td className="px-4 py-3 tabular-nums text-slate-600">{fmtTime(r.clockOut)}</td>
                    <td className="px-4 py-3 tabular-nums text-slate-600">{fmtHours(r.workingHours)}</td>
                    <td className="px-4 py-3"><StatusPill tone={STATUS[r.status]?.tone || 'neutral'}>{t(`workspace.attendance.status.${r.status}`, r.status)}</StatusPill></td>
                    <td className="px-4 py-3 text-end">
                      <button type="button" onClick={() => onView(r.date)} className="inline-flex h-8 items-center gap-1.5 rounded-lg px-2.5 text-[13px] font-medium text-indigo-600 outline-none hover:bg-indigo-50 focus-visible:ring-2 focus-visible:ring-brand-primary">
                        <Eye size={14} aria-hidden="true" />{t('workspace.attendance.view')}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <div className="flex items-center justify-between gap-3 border-t border-line px-4 py-3 text-sm text-slate-500">
            <span>{t('workspace.common.pageOf', { page: page + 1, pages })}</span>
            <div className="flex gap-1">
              <button type="button" disabled={page === 0} onClick={() => setPage((p) => p - 1)} aria-label={t('workspace.common.previous')} className="grid h-8 w-8 place-items-center rounded-lg outline-none hover:bg-slate-100 focus-visible:ring-2 focus-visible:ring-brand-primary disabled:opacity-40"><ChevronLeft size={16} className="rtl:rotate-180" aria-hidden="true" /></button>
              <button type="button" disabled={page >= pages - 1} onClick={() => setPage((p) => p + 1)} aria-label={t('workspace.common.next')} className="grid h-8 w-8 place-items-center rounded-lg outline-none hover:bg-slate-100 focus-visible:ring-2 focus-visible:ring-brand-primary disabled:opacity-40"><ChevronRight size={16} className="rtl:rotate-180" aria-hidden="true" /></button>
            </div>
          </div>
        </>
      )}
    </WorkspaceCard>
  );
}