import { X } from 'lucide-react';
import { Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { ROUTES } from '../../constants/routes';

/** Brand header. Height matches the top bar so their bottom borders line up. */
export default function SidebarHeader({ collapsed, onClose }) {
  const { t } = useTranslation();
  return (
    <div className={`flex h-topbar shrink-0 items-center border-b border-nav-line ${collapsed ? 'justify-center px-2' : 'justify-between ps-5 pe-3'}`}>
      <Link to={ROUTES.DASHBOARD} aria-label="WorkSuite" className="flex items-center gap-2.5 rounded-lg outline-none focus-visible:ring-2 focus-visible:ring-nav-accent/70">
        <span className="grid h-8 w-8 shrink-0 place-items-center rounded-[10px] bg-gradient-to-br from-indigo-500 to-violet-500 shadow-[0_4px_14px_-2px_rgba(99,102,241,0.55)] ring-1 ring-white/15" aria-hidden="true">
          <svg width="17" height="17" viewBox="0 0 24 24" fill="none"><path d="M3 6l4.2 12L12 8l4.8 10L21 6" stroke="#fff" strokeWidth="2.4" strokeLinecap="round" strokeLinejoin="round" /></svg>
        </span>
        {!collapsed && (
          <span className="flex items-baseline gap-1.5">
            <span className="text-[16.5px] font-semibold tracking-tight text-nav-strong">WorkSuite</span>
            <span className="rounded bg-white/[0.07] px-1.5 py-px text-[9.5px] font-semibold uppercase tracking-wider text-nav-muted">HRMS</span>
          </span>
        )}
      </Link>
      {!collapsed && (
        <button type="button" onClick={onClose} aria-label={t('shell.sidebar.close')}
          className="grid h-8 w-8 place-items-center rounded-lg text-nav-text outline-none transition-colors hover:bg-nav-hover hover:text-nav-strong focus-visible:ring-2 focus-visible:ring-nav-accent/70 lg:hidden">
          <X size={18} aria-hidden="true" />
        </button>
      )}
    </div>
  );
}