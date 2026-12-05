import { useEffect, useMemo, useState } from 'react';
import { CalendarPlus, ChevronLeft, ChevronRight, Pencil, Search, XCircle } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useLanguage } from '../../../context/LanguageContext';
import { fmtDate, shortId, todayISO } from '../../../utils/format';
import StatusPill from '../StatusPill';
import WorkspaceEmptyState from '../WorkspaceEmptyState';
import { WsButton } from '../FormFields';
import { fmtDays, LEAVE_TONE } from './leaveConfig';

const PAGE = 10;

/** My leave requests with search, pagination and cancel. `statusFilter` narrows by status (tab). */
export default function LeaveRequestTable({ requests, statusFilter, onCancel, onEdit, onApply }) {
  const { t } = useTranslation();
  const { currentLang } = useLanguage();
  const [q, setQ] = useState('');
  const [page, setPage] = useState(0);
  useEffect(() => { setPage(0); }, [statusFilter, q]);

  const rows = useMemo(() => {
    const term = q.trim().toLowerCase();
    return requests
      .filter((r) => !statusFilter || r.status === statusFilter)
      .filter((r) => !term || `${r.leaveTypeName} ${r.reason ?? ''} ${r.id}`.toLowerCase().includes(term))
      .sort((a, b) => (a.startDate < b.startDate ? 1 : -1));
  }, [requests, statusFilter, q]);
  const pages = Math.max(1, Math.ceil(rows.length / PAGE));
  const shown = rows.slice(page * PAGE, page * PAGE + PAGE);
  const th = 'whitespace-nowrap px-4 py-3 text-start text-xs font-semibold uppercase tracking-wide text-slate-500';
  const today = todayISO();
  const filtered = !!q || !!statusFilter;

  return (
    <div>
      <div className="border-b border-line p-3 sm:px-4">
        <div className="relative max-w-xs">
          <Search size={15} className="pointer-events-none absolute start-3 top-1/2 -translate-y-1/2 text-slate-400" aria-hidden="true" />
          <input
            type="search" value={q} onChange={(e) => setQ(e.target.value)} placeholder={t('workspace.leave.search')} aria-label={t('workspace.leave.search')}
            className="h-9 w-full rounded-lg border border-slate-300 bg-white ps-9 pe-3 text-sm outline-none placeholder:text-slate-400 focus:border-brand-primary focus:ring-2 focus:ring-brand-primary/20"
          />
        </div>
      </div>
      {rows.length === 0 ? (
        <WorkspaceEmptyState
          icon={CalendarPlus}
          title={filtered ? t('workspace.leave.emptyFilteredTitle') : t('workspace.leave.emptyTitle')}
          description={filtered ? t('workspace.leave.emptyFilteredDesc') : t('workspace.leave.emptyDesc')}
          action={!filtered ? <WsButton onClick={onApply}><CalendarPlus size={15} aria-hidden="true" />{t('workspace.leave.apply')}</WsButton> : null}
        />
      ) : (
        <>
          <div className="app-scroll overflow-x-auto">
            <table className="w-full min-w-[760px] text-sm">
              <thead className="border-b border-line bg-slate-50/70">
                <tr>
                  <th scope="col" className={th}>{t('workspace.leave.requestId')}</th>
                  <th scope="col" className={th}>{t('workspace.leave.type')}</th>
                  <th scope="col" className={th}>{t('workspace.leave.from')}</th>
                  <th scope="col" className={th}>{t('workspace.leave.to')}</th>
                  <th scope="col" className={th}>{t('workspace.leave.days')}</th>
                  <th scope="col" className={th}>{t('workspace.leave.reason')}</th>
                  <th scope="col" className={th}>{t('workspace.leave.status')}</th>
                  <th scope="col" className={`${th} text-end`}>{t('workspace.leave.actions')}</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-line">
                {shown.map((r) => (
                  <tr key={r.id} className="transition-colors hover:bg-slate-50/70">
                    <td className="whitespace-nowrap px-4 py-3 font-mono text-xs text-slate-500">{shortId(r.id)}</td>
                    <td className="whitespace-nowrap px-4 py-3 font-medium text-ink">{r.leaveTypeName || '\u2013'}</td>
                    <td className="whitespace-nowrap px-4 py-3 text-slate-600">{fmtDate(r.startDate, currentLang)}</td>
                    <td className="whitespace-nowrap px-4 py-3 text-slate-600">{fmtDate(r.endDate, currentLang)}</td>
                    <td className="px-4 py-3 tabular-nums text-slate-600">{fmtDays(r.numberOfDays)}</td>
                    <td className="max-w-[220px] truncate px-4 py-3 text-slate-500" title={r.reason || ''}>{r.reason || '\u2013'}</td>
                    <td className="px-4 py-3"><StatusPill tone={LEAVE_TONE[r.status] || 'neutral'}>{t(`workspace.leave.statuses.${r.status}`, r.status)}</StatusPill></td>
                    <td className="px-4 py-3 text-end">
                      <div className="inline-flex items-center gap-1">
                        {r.status === 'PENDING' && onEdit && (
                          <button
                            type="button" onClick={() => onEdit(r)}
                            className="inline-flex h-8 items-center gap-1.5 rounded-lg px-2.5 text-[13px] font-medium text-slate-600 outline-none hover:bg-slate-100 focus-visible:ring-2 focus-visible:ring-brand-primary"
                          >
                            <Pencil size={14} aria-hidden="true" />{t('workspace.leave.editRequest')}
                          </button>
                        )}
                        {['PENDING', 'APPROVED'].includes(r.status) && r.endDate >= today && (
                          <button
                            type="button" onClick={() => onCancel(r)}
                            className="inline-flex h-8 items-center gap-1.5 rounded-lg px-2.5 text-[13px] font-medium text-rose-600 outline-none hover:bg-rose-50 focus-visible:ring-2 focus-visible:ring-rose-400"
                          >
                            <XCircle size={14} aria-hidden="true" />{t('workspace.leave.cancelRequest')}
                          </button>
                        )}
                      </div>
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
    </div>
  );
}
