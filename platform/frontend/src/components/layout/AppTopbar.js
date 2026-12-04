import { Link } from 'react-router-dom';
import { LifeBuoy, Menu } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import Breadcrumbs from './Breadcrumbs';
import GlobalSearch from './GlobalSearch';
import LanguageMenu from './LanguageMenu';
import NotificationMenu from './NotificationMenu';
import ProfileDropdown from './ProfileDropdown';

/**
 * Top bar. Left: drawer toggle (mobile), breadcrumb and page title. Centre: search. Right: help, language,
 * notifications, then the account button after a single divider. Horizontal padding matches the content area.
 */
export default function AppTopbar({ title, groupId, groupSingle, onOpenDrawer, drawerOpen }) {
  const { t } = useTranslation();
  return (
    <header className="sticky top-0 z-topbar flex h-topbar shrink-0 items-center gap-2 border-b border-slate-200/80 bg-white/85 px-4 backdrop-blur-md sm:gap-3 sm:px-6 lg:px-8">
      <button type="button" onClick={onOpenDrawer} aria-label={t('shell.sidebar.open')} aria-expanded={drawerOpen} aria-controls="app-sidebar"
        className="-ms-1 grid h-9 w-9 shrink-0 place-items-center rounded-lg text-slate-600 outline-none transition-colors hover:bg-slate-100 focus-visible:ring-2 focus-visible:ring-indigo-500 lg:hidden">
        <Menu size={20} strokeWidth={1.75} aria-hidden="true" />
      </button>

      <div className="min-w-0 flex-1">
        <Breadcrumbs groupId={groupId} groupSingle={groupSingle} />
        <h1 className="truncate text-[17px] font-semibold leading-tight tracking-tight text-slate-900 sm:text-lg">{title}</h1>
      </div>

      <GlobalSearch />

      <div className="flex shrink-0 items-center gap-0.5">
        <Link to="/helpdesk" aria-label={t('shell.topbar.help')} title={t('shell.topbar.help')}
          className="hidden h-9 w-9 place-items-center rounded-lg text-slate-600 outline-none transition-colors hover:bg-slate-100 focus-visible:ring-2 focus-visible:ring-indigo-500 sm:grid">
          <LifeBuoy size={18} strokeWidth={1.75} aria-hidden="true" />
        </Link>
        <span className="hidden sm:block"><LanguageMenu /></span>
        <NotificationMenu />
        <span className="mx-2 hidden h-6 w-px bg-slate-200 sm:block" aria-hidden="true" />
        <ProfileDropdown />
      </div>
    </header>
  );
}