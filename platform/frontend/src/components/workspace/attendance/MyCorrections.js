import { useState } from 'react';
import { ChevronLeft, ChevronRight, FileClock } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useLanguage } from '../../../context/LanguageContext';
import { useMyCorrections } from '../../../hooks/useWorkspace';
import { errorInfo } from '../../../utils/apiError';
import { fmtDate, fmtTime } from '../../../utils/format';
import StatusPill from '../StatusPill';
import WorkspaceCard from '../WorkspaceCard';
import WorkspaceEmptyState from '../WorkspaceEmptyState';
import WorkspaceError from '../WorkspaceError';
import WorkspaceLoading from '../WorkspaceLoading';

const TONE = { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' };
const SIZE = 5;

/** The signed-in employee's attendance correction requests and their review status (server-paged). */
export default function MyCorrections() {
  const { t } = useTranslation();
  const { currentLang } = useLanguage();
  const [page, setPage] = useState(0);
  const q = useMyCorrections(page, SIZE);
  const rows = q.data?.content || [];
  const pages = Math.max(1, q.data?.totalPages || 1);

  let body;
  if (q.isLoading) body = <WorkspaceLoading variant="rows" rows={3} label={t('workspace.common.loading')} />;
  else if (q.isError) body = <WorkspaceError compact title={t('workspace.attendance.corrections.loadError')} description={errorInfo(q.error).message} onRetry={q.refetch} retryLabel={t('workspace.common.retry')} />;
  else if (rows.length === 0) body = <WorkspaceEmptyState compact icon={FileClock} title={t('workspace.attendance.corrections.emptyTitle')} description={t('workspace.attendance.corrections.emptyDesc')} />;
  else body = (
    <>
      <ul className="divide-y divide-line">
        {rows.map((r) => (
          <li key={r.id} className="flex flex-wrap items-center justify-between gap-3 px-5 py-3">
            <div className="min-w-0">
              <p className="text-sm font-medium text-ink">{fmtDate(r.date, currentLang, { weekday: 'short', day: 'numeric', month: 'short', year: 'numeric' })}</p>
              <p className="text-xs text-slate-500">
                {[r.requestedClockIn && `${t('workspace.attendance.clockIn')} ${fmtTime(r.requestedClockIn, currentLang)}`,
                  r.requestedClockOut && `${t('workspace.attendance.clockOut')} ${fmtTime(r.requestedClockOut, currentLang)}`].filter(Boolean).join(' \u00b7 ')}
              </p>
              <p className="mt-0.5 truncate text-xs text-slate-400">{r.reason}</p>
              {r.status === 'REJECTED' && r.remarks && <p className="mt-0.5 text-xs text-rose-600">{r.remarks}</p>}
            </div>
            <StatusPill tone={TONE[r.status] || 'neutral'}>{t(`workspace.attendance.corrections.status.${r.status}`)}</StatusPill>
          </li>
        ))}
      </ul>
      {pages > 1 && (
        <div className="flex items-center justify-end gap-2 border-t border-line px-4 py-2.5 text-xs text-slate-500">
          <span>{t('workspace.common.pageOf', { page: page + 1, pages })}</span>
          <button type="button" disabled={page === 0 || q.isFetching} onClick={() => setPage((p) => p - 1)} aria-label={t('workspace.common.previous')}
            className="grid h-8 w-8 place-items-center rounded-lg outline-none hover:bg-slate-100 focus-visible:ring-2 focus-visible:ring-brand-primary disabled:opacity-40"><ChevronLeft size={15} className="rtl:rotate-180" aria-hidden="true" /></button>
          <button type="button" disabled={page >= pages - 1 || q.isFetching} onClick={() => setPage((p) => p + 1)} aria-label={t('workspace.common.next')}
            className="grid h-8 w-8 place-items-center rounded-lg outline-none hover:bg-slate-100 focus-visible:ring-2 focus-visible:ring-brand-primary disabled:opacity-40"><ChevronRight size={15} className="rtl:rotate-180" aria-hidden="true" /></button>
        </div>
      )}
    </>
  );

  return <WorkspaceCard title={t('workspace.attendance.corrections.title')} subtitle={t('workspace.attendance.corrections.desc')} bodyClassName="p-0">{body}</WorkspaceCard>;
}
