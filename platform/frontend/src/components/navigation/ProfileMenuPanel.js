import { Bell, LifeBuoy, LogOut, UserCircle } from 'lucide-react';
import { Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../../context/AuthContext';
import { ROUTES } from '../../constants/routes';
import { displayName, initials, prettyRole } from '../../utils/userDisplay';

const ROW = 'flex w-full items-center gap-3 rounded-lg px-3 py-2 text-start text-[13.5px] text-slate-700 outline-none transition-colors hover:bg-slate-50 focus-visible:bg-slate-100';

/** Shared account menu content (top bar dropdown and sidebar profile). Only existing routes and the existing logout. */
export default function ProfileMenuPanel({ onClose, className = '' }) {
  const { t } = useTranslation();
  const { user, logout } = useAuth();
  return (
    <div role="menu" aria-label={t('shell.topbar.account')} className={`z-popover animate-pop rounded-2xl bg-white p-2 text-slate-800 shadow-popover ring-1 ring-slate-200 ${className}`}>
      <div className="flex items-center gap-3 border-b border-slate-100 px-3 pb-3 pt-2">
        <span className="grid h-10 w-10 shrink-0 place-items-center rounded-full bg-gradient-to-br from-indigo-500 to-sky-500 text-sm font-semibold text-white" aria-hidden="true">{initials(user)}</span>
        <div className="min-w-0">
          <p className="truncate text-sm font-semibold text-slate-900">{displayName(user)}</p>
          <p className="truncate text-xs text-slate-500">{user?.email}</p>
        </div>
      </div>
      {user?.role && (
        <p className="px-3 pt-2.5 text-[11px] font-medium text-slate-400">
          {t('shell.topbar.signedIn')} <span className="ms-1 rounded-md bg-indigo-50 px-1.5 py-0.5 text-[11px] font-semibold text-indigo-600">{prettyRole(user.role)}</span>
        </p>
      )}
      <div className="py-1.5">
        <Link role="menuitem" to={ROUTES.PROFILE} onClick={onClose} className={ROW}><UserCircle size={17} strokeWidth={1.75} className="text-slate-400" aria-hidden="true" />{t('shell.topbar.profile')}</Link>
        <Link role="menuitem" to={ROUTES.NOTIFICATIONS} onClick={onClose} className={ROW}><Bell size={17} strokeWidth={1.75} className="text-slate-400" aria-hidden="true" />{t('shell.topbar.notifications')}</Link>
        <Link role="menuitem" to="/helpdesk" onClick={onClose} className={ROW}><LifeBuoy size={17} strokeWidth={1.75} className="text-slate-400" aria-hidden="true" />{t('shell.topbar.support')}</Link>
      </div>
      <div className="border-t border-slate-100 pt-1.5">
        <button role="menuitem" type="button" onClick={() => { onClose(); logout(); }} className={`${ROW} text-rose-600 hover:bg-rose-50 focus-visible:bg-rose-50`}>
          <LogOut size={17} strokeWidth={1.75} className="rtl:rotate-180" aria-hidden="true" />{t('shell.sidebar.logout')}
        </button>
      </div>
    </div>
  );
}