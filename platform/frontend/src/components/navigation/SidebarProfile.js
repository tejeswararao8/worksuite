import { useCallback, useRef, useState } from 'react';
import { LogOut } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../../context/AuthContext';
import { useDismiss } from '../../hooks/useDismiss';
import { useMenuNavigation } from '../../hooks/useMenuNavigation';
import { displayName, initials, prettyRole } from '../../utils/userDisplay';
import ProfileMenuPanel from './ProfileMenuPanel';

/** Bottom account panel: avatar, name, role, email, account menu, and a direct logout button. */
export default function SidebarProfile({ collapsed }) {
  const { t } = useTranslation();
  const { user, logout } = useAuth();
  const [open, setOpen] = useState(false);
  const rootRef = useRef(null);
  const triggerRef = useRef(null);
  const menuRef = useRef(null);
  const close = useCallback(() => setOpen(false), []);
  useDismiss(rootRef, open, close, triggerRef);
  useMenuNavigation(menuRef, open);

  const avatar = (
    <span className="relative grid h-9 w-9 shrink-0 place-items-center rounded-full bg-gradient-to-br from-brand-blue to-brand-violet text-xs font-semibold text-white" aria-hidden="true">
      {initials(user)}
      <span className="absolute -bottom-px -end-px h-2.5 w-2.5 rounded-full bg-emerald-400 ring-2 ring-nav-bg" />
    </span>
  );

  return (
    <div ref={rootRef} className={`relative shrink-0 border-t border-nav-line ${collapsed ? 'flex flex-col items-center gap-1 p-3' : 'flex items-center gap-1 p-2.5'}`}>
      <button
        ref={triggerRef} type="button" aria-haspopup="menu" aria-expanded={open} aria-label={t('shell.sidebar.account')} onClick={() => setOpen((o) => !o)}
        className={`flex min-w-0 items-center rounded-xl outline-none transition-colors hover:bg-nav-hover/70 focus-visible:ring-2 focus-visible:ring-nav-accent/70 ${collapsed ? 'p-1' : 'flex-1 gap-2.5 p-2'} ${open ? 'bg-nav-hover/70' : ''}`}
      >
        {avatar}
        {!collapsed && (
          <span className="min-w-0 flex-1 text-start">
            <span className="flex items-center gap-1.5">
              <span className="truncate text-[13px] font-semibold text-nav-strong">{displayName(user)}</span>
              {user?.role && <span className="shrink-0 rounded bg-nav-active/50 px-1.5 py-px text-[9.5px] font-semibold uppercase tracking-wide text-nav-accent">{prettyRole(user.role)}</span>}
            </span>
            <span className="block truncate text-[11.5px] text-nav-muted">{user?.email}</span>
          </span>
        )}
      </button>
      <button
        type="button" onClick={logout} aria-label={t('shell.sidebar.logout')} title={t('shell.sidebar.logout')}
        className="grid h-9 w-9 shrink-0 place-items-center rounded-lg text-nav-muted outline-none transition-colors hover:bg-red-500/15 hover:text-red-300 focus-visible:ring-2 focus-visible:ring-red-400"
      >
        <LogOut size={17} strokeWidth={1.75} className="rtl:rotate-180" aria-hidden="true" />
      </button>
      {open && (
        <div ref={menuRef} className={`absolute z-popover ${collapsed ? 'bottom-3 start-[calc(100%+10px)]' : 'bottom-[calc(100%+6px)] start-2.5 end-2.5'}`}>
          <ProfileMenuPanel onClose={close} className={collapsed ? 'w-64' : ''} />
        </div>
      )}
    </div>
  );
}