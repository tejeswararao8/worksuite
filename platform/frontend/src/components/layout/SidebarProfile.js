import { useCallback, useRef, useState } from 'react';
import { ChevronsUpDown } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../../context/AuthContext';
import { useDismiss } from '../../hooks/useDismiss';
import { useMenuNavigation } from '../../hooks/useMenuNavigation';
import { displayName, initials, prettyRole } from '../../utils/userDisplay';
import ProfileMenuPanel from './ProfileMenuPanel';

/** Compact account panel pinned to the bottom of the sidebar; opens the shared account menu. */
export default function SidebarProfile({ collapsed }) {
  const { t } = useTranslation();
  const { user } = useAuth();
  const [open, setOpen] = useState(false);
  const rootRef = useRef(null);
  const triggerRef = useRef(null);
  const menuRef = useRef(null);
  const close = useCallback(() => setOpen(false), []);
  useDismiss(rootRef, open, close, triggerRef);
  useMenuNavigation(menuRef, open);

  const avatar = (
    <span className="relative grid h-8 w-8 shrink-0 place-items-center rounded-full bg-gradient-to-br from-indigo-500 to-sky-500 text-xs font-semibold text-white" aria-hidden="true">
      {initials(user)}
      <span className="absolute -bottom-px -end-px h-2.5 w-2.5 rounded-full bg-emerald-400 ring-2 ring-nav-bg" />
    </span>
  );

  return (
    <div ref={rootRef} className={`relative shrink-0 border-t border-nav-line ${collapsed ? 'p-3' : 'p-2.5'}`}>
      <button
        ref={triggerRef}
        type="button"
        aria-haspopup="menu"
        aria-expanded={open}
        aria-label={t('shell.sidebar.account')}
        onClick={() => setOpen((o) => !o)}
        className={`flex w-full items-center rounded-xl outline-none transition-colors hover:bg-nav-hover focus-visible:ring-2 focus-visible:ring-nav-accent/70 ${collapsed ? 'justify-center p-1.5' : 'gap-2.5 p-2'} ${open ? 'bg-nav-hover' : ''}`}
      >
        {avatar}
        {!collapsed && (
          <>
            <span className="min-w-0 flex-1 text-start">
              <span className="flex items-center gap-1.5">
                <span className="truncate text-[13px] font-semibold text-nav-strong">{displayName(user)}</span>
                {user?.role && <span className="shrink-0 rounded bg-nav-active px-1.5 py-px text-[9.5px] font-semibold uppercase tracking-wide text-nav-accent">{prettyRole(user.role)}</span>}
              </span>
              <span className="block truncate text-[11.5px] text-nav-muted">{user?.email}</span>
            </span>
            <ChevronsUpDown size={15} className="shrink-0 text-nav-muted" aria-hidden="true" />
          </>
        )}
      </button>
      {open && (
        <div ref={menuRef} className={`absolute ${collapsed ? 'bottom-3 start-[calc(100%+10px)]' : 'bottom-[calc(100%+6px)] start-2.5 end-2.5'} z-popover`}>
          <ProfileMenuPanel onClose={close} className={collapsed ? 'w-64' : ''} />
        </div>
      )}
    </div>
  );
}