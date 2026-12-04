import { useCallback, useRef, useState } from 'react';
import { ChevronDown } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../../context/AuthContext';
import { useDismiss } from '../../hooks/useDismiss';
import { useMenuNavigation } from '../../hooks/useMenuNavigation';
import { displayName, initials, prettyRole } from '../../utils/userDisplay';
import ProfileMenuPanel from './ProfileMenuPanel';

/** Top bar account button + dropdown (shares its panel with the sidebar profile). */
export default function ProfileDropdown() {
  const { t } = useTranslation();
  const { user } = useAuth();
  const [open, setOpen] = useState(false);
  const rootRef = useRef(null);
  const triggerRef = useRef(null);
  const menuRef = useRef(null);
  const close = useCallback(() => setOpen(false), []);
  useDismiss(rootRef, open, close, triggerRef);
  useMenuNavigation(menuRef, open);

  return (
    <div className="relative" ref={rootRef}>
      <button ref={triggerRef} type="button" aria-haspopup="menu" aria-expanded={open} aria-label={t('shell.topbar.account')} onClick={() => setOpen((o) => !o)}
        className="flex h-10 items-center gap-2.5 rounded-lg ps-1 pe-1.5 outline-none transition-colors hover:bg-slate-100 focus-visible:ring-2 focus-visible:ring-indigo-500 2xl:pe-2.5">
        <span className="grid h-8 w-8 place-items-center rounded-full bg-gradient-to-br from-indigo-500 to-sky-500 text-xs font-semibold text-white" aria-hidden="true">{initials(user)}</span>
        <span className="hidden min-w-0 text-start 2xl:block">
          <span className="block max-w-[140px] truncate text-[13px] font-semibold leading-tight text-slate-800">{displayName(user)}</span>
          <span className="block max-w-[140px] truncate text-[11px] leading-tight text-slate-500">{prettyRole(user?.role)}</span>
        </span>
        <ChevronDown size={14} className={`hidden text-slate-400 transition-transform duration-nav ease-nav sm:block ${open ? 'rotate-180' : ''}`} aria-hidden="true" />
      </button>
      {open && (
        <div ref={menuRef} className="absolute end-0 top-11 w-72">
          <ProfileMenuPanel onClose={close} />
        </div>
      )}
    </div>
  );
}