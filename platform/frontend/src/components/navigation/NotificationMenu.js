import { useCallback, useMemo, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { AlertCircle, Bell, BellRing, CheckCheck } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useNotifications } from '../../hooks/useNotifications';
import { useDismiss } from '../../hooks/useDismiss';
import { formatDateTime } from '../../utils/dateUtils';
import { ROUTES } from '../../constants/routes';

/** Bell + popover listing the latest notifications from the existing notifications API (loading / error / empty states included). */
export default function NotificationMenu() {
  const { t } = useTranslation();
  const { notifications, isLoading, isError, refetch, unreadCount, markReadMutation, markAllReadMutation } = useNotifications();
  const [open, setOpen] = useState(false);
  const [tab, setTab] = useState('all');
  const rootRef = useRef(null);
  const triggerRef = useRef(null);
  const close = useCallback(() => setOpen(false), []);
  useDismiss(rootRef, open, close, triggerRef);

  const list = useMemo(() => (tab === 'unread' ? notifications.filter((n) => !n.read) : notifications).slice(0, 8), [notifications, tab]);

  const tabBtn = (id, label) => (
    <button type="button" role="tab" aria-selected={tab === id} onClick={() => setTab(id)}
      className={`rounded-md px-2.5 py-1 text-xs font-medium outline-none transition-colors focus-visible:ring-2 focus-visible:ring-indigo-500 ${tab === id ? 'bg-slate-900 text-white' : 'text-slate-500 hover:bg-slate-100'}`}>
      {label}
    </button>
  );

  return (
    <div className="relative" ref={rootRef}>
      <button
        ref={triggerRef} type="button" onClick={() => setOpen((o) => !o)} aria-haspopup="dialog" aria-expanded={open}
        aria-label={`${t('shell.topbar.notifications')}${unreadCount ? ` (${unreadCount})` : ''}`}
        className="relative grid h-9 w-9 place-items-center rounded-lg text-slate-600 outline-none transition-colors hover:bg-slate-100 focus-visible:ring-2 focus-visible:ring-indigo-500"
      >
        <Bell size={18} strokeWidth={1.75} aria-hidden="true" />
        {unreadCount > 0 && <span className="absolute end-1.5 top-1.5 h-2 w-2 rounded-full bg-rose-500 ring-2 ring-white" aria-hidden="true" />}
      </button>
      {open && (
        <div role="dialog" aria-label={t('shell.topbar.notifications')} className="absolute end-0 top-11 z-popover w-[380px] max-w-[calc(100vw-1.5rem)] animate-pop overflow-hidden rounded-2xl bg-white shadow-popover ring-1 ring-slate-200">
          <div className="flex items-center justify-between gap-2 px-4 pb-2 pt-3.5">
            <div className="flex items-center gap-2">
              <h2 className="text-sm font-semibold text-slate-900">{t('shell.topbar.notifications')}</h2>
              {unreadCount > 0 && <span className="rounded-full bg-indigo-50 px-2 py-0.5 text-[11px] font-semibold text-indigo-600">{t('shell.topbar.newCount', { count: unreadCount })}</span>}
            </div>
            <button type="button" disabled={!unreadCount || markAllReadMutation.isPending} onClick={() => markAllReadMutation.mutate()}
              className="flex items-center gap-1 rounded text-xs font-medium text-indigo-600 outline-none hover:text-indigo-700 focus-visible:ring-2 focus-visible:ring-indigo-500 disabled:cursor-not-allowed disabled:text-slate-300">
              <CheckCheck size={14} aria-hidden="true" /> {t('common.markAllRead')}
            </button>
          </div>
          <div role="tablist" className="flex gap-1 border-b border-slate-100 px-3 pb-2">
            {tabBtn('all', t('shell.topbar.all'))}{tabBtn('unread', t('shell.topbar.unread'))}
          </div>
          <ul className="max-h-[22rem] divide-y divide-slate-100 overflow-y-auto">
            {isLoading && [0, 1, 2].map((i) => (
              <li key={i} className="flex animate-pulse gap-3 px-4 py-3"><span className="mt-1 h-2 w-2 rounded-full bg-slate-200" /><span className="flex-1 space-y-2"><span className="block h-3 w-2/3 rounded bg-slate-100" /><span className="block h-3 w-full rounded bg-slate-100" /></span></li>
            ))}
            {!isLoading && isError && (
              <li className="flex flex-col items-center gap-2 px-4 py-9 text-center">
                <AlertCircle size={22} className="text-rose-400" aria-hidden="true" />
                <p className="text-sm text-slate-500">{t('shell.topbar.notifError')}</p>
                <button type="button" onClick={() => refetch()} className="rounded-lg px-3 py-1.5 text-xs font-medium text-indigo-600 outline-none hover:bg-indigo-50 focus-visible:ring-2 focus-visible:ring-indigo-500">{t('shell.topbar.retry')}</button>
              </li>
            )}
            {!isLoading && !isError && list.length === 0 && (
              <li className="flex flex-col items-center gap-2 px-4 py-10 text-center text-sm text-slate-400">
                <BellRing size={22} aria-hidden="true" />{tab === 'unread' ? t('shell.topbar.noUnread') : t('common.noNotifications')}
              </li>
            )}
            {!isLoading && !isError && list.map((n) => (
              <li key={n.id}>
                <button type="button" onClick={() => !n.read && markReadMutation.mutate(n.id)}
                  className={`flex w-full gap-3 px-4 py-3 text-start outline-none transition-colors hover:bg-slate-50 focus-visible:bg-slate-50 ${n.read ? '' : 'bg-indigo-50/40'}`}>
                  <span className={`mt-1.5 h-2 w-2 shrink-0 rounded-full ${n.read ? 'bg-transparent' : 'bg-indigo-500'}`} aria-hidden="true" />
                  <span className="min-w-0 flex-1">
                    <span className="block truncate text-[13.5px] font-medium text-slate-800">{n.title}</span>
                    <span className="line-clamp-2 text-xs text-slate-500">{n.message}</span>
                    <span className="mt-1 block text-[11px] text-slate-400">{formatDateTime(n.createdAt)}</span>
                  </span>
                </button>
              </li>
            ))}
          </ul>
          <Link to={ROUTES.NOTIFICATIONS} onClick={close} className="block border-t border-slate-100 px-4 py-3 text-center text-[13px] font-medium text-indigo-600 outline-none hover:bg-slate-50 focus-visible:bg-slate-50">
            {t('shell.topbar.viewAll')}
          </Link>
        </div>
      )}
    </div>
  );
}