import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Bell, CheckCheck, ChevronLeft, ChevronRight, Trash2 } from 'lucide-react';
import { useNotifications } from '../../hooks/useNotifications';
import { Button, Badge } from '../../components/ui';
import ConfirmModal from '../../components/workspace/ConfirmModal';
import WorkspaceEmptyState from '../../components/workspace/WorkspaceEmptyState';
import WorkspaceError from '../../components/workspace/WorkspaceError';
import WorkspaceLoading from '../../components/workspace/WorkspaceLoading';
import { errorInfo } from '../../utils/apiError';
import { formatDateTime } from '../../utils/dateUtils';
import { NOTIFICATION_TYPE_COLOR } from '../../constants/enums';

const SIZE = 20;

export default function NotificationsPage() {
  const { t } = useTranslation();
  const [page, setPage] = useState(0);
  const [toDelete, setToDelete] = useState(null);
  const {
    notifications, isLoading, isError, error, isFetching, refetch, totalPages, unreadCount,
    markReadMutation, markAllReadMutation, removeMutation,
  } = useNotifications({ page, size: SIZE });
  const pages = Math.max(1, totalPages || 1);

  let body;
  if (isLoading) body = <WorkspaceLoading variant="rows" rows={5} label={t('workspace.common.loading')} />;
  else if (isError) body = <WorkspaceError title={t('workspace.notifications.loadError')} description={errorInfo(error).message} onRetry={refetch} retryLabel={t('workspace.common.retry')} />;
  else if (notifications.length === 0) body = <WorkspaceEmptyState icon={Bell} title={t('common.noNotifications')} description={t('workspace.notifications.empty')} />;
  else body = (
    <ul className="space-y-2">
      {notifications.map((n) => (
        <li key={n.id}
          className={`flex items-start gap-3 rounded-xl border bg-white p-4 transition-colors ${n.read ? 'border-slate-200 opacity-70' : 'border-indigo-200 bg-indigo-50/30'}`}>
          <button type="button" className="min-w-0 flex-1 text-start outline-none focus-visible:ring-2 focus-visible:ring-brand-primary rounded-md"
            onClick={() => !n.read && markReadMutation.mutate(n.id)} disabled={markReadMutation.isPending}>
            <div className="mb-1 flex items-center gap-2">
              <Badge label={n.type} color={NOTIFICATION_TYPE_COLOR[n.type] || 'gray'} />
              {!n.read && <span className="h-2 w-2 rounded-full bg-indigo-500" aria-hidden="true" />}
            </div>
            <p className="text-sm font-medium text-slate-800">{n.title}</p>
            <p className="mt-0.5 text-sm text-slate-500">{n.message}</p>
            <p className="mt-1 text-xs text-slate-400">{formatDateTime(n.createdAt)}</p>
          </button>
          <button type="button" onClick={() => setToDelete(n)} aria-label={t('workspace.notifications.remove')}
            className="grid h-8 w-8 shrink-0 place-items-center rounded-lg text-slate-400 outline-none hover:bg-rose-50 hover:text-rose-600 focus-visible:ring-2 focus-visible:ring-brand-primary">
            <Trash2 size={15} aria-hidden="true" />
          </button>
        </li>
      ))}
    </ul>
  );

  return (
    <div className="max-w-3xl space-y-4">
      <div className="flex justify-end">
        <Button variant="secondary" onClick={() => markAllReadMutation.mutate()} disabled={markAllReadMutation.isPending || !unreadCount}>
          <CheckCheck size={16} /> {t('common.markAllRead')}
        </Button>
      </div>

      {body}

      {pages > 1 && (
        <div className="flex items-center justify-end gap-2 text-xs text-slate-500">
          <span>{t('workspace.common.pageOf', { page: page + 1, pages })}</span>
          <button type="button" disabled={page === 0 || isFetching} onClick={() => setPage((p) => p - 1)} aria-label={t('workspace.common.previous')}
            className="grid h-8 w-8 place-items-center rounded-lg outline-none hover:bg-slate-100 focus-visible:ring-2 focus-visible:ring-brand-primary disabled:opacity-40"><ChevronLeft size={15} className="rtl:rotate-180" aria-hidden="true" /></button>
          <button type="button" disabled={page >= pages - 1 || isFetching} onClick={() => setPage((p) => p + 1)} aria-label={t('workspace.common.next')}
            className="grid h-8 w-8 place-items-center rounded-lg outline-none hover:bg-slate-100 focus-visible:ring-2 focus-visible:ring-brand-primary disabled:opacity-40"><ChevronRight size={15} className="rtl:rotate-180" aria-hidden="true" /></button>
        </div>
      )}

      <ConfirmModal
        open={!!toDelete} tone="danger" busy={removeMutation.isPending}
        title={t('workspace.notifications.removeTitle')} message={t('workspace.notifications.removeMessage')}
        confirmLabel={t('common.delete')} cancelLabel={t('common.cancel')}
        onConfirm={() => removeMutation.mutate(toDelete.id, { onSuccess: () => setToDelete(null) })}
        onCancel={() => !removeMutation.isPending && setToDelete(null)}
      />
    </div>
  );
}
