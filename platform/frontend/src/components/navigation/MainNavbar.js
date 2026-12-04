import { Link } from 'react-router-dom';
import { LifeBuoy, Menu, PanelLeftClose } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { ROUTES } from '../../constants/routes';
import GlobalSearch from './GlobalSearch';
import LanguageMenu from './LanguageMenu';
import ModuleTabs from './ModuleTabs';
import NotificationMenu from './NotificationMenu';
import ProfileDropdown from './ProfileDropdown';

/**
 * Level-1 navigation: brand, sidebar toggle, primary module tabs, and the utility controls.
 * Below lg the tabs are replaced by the current module name; modules are switched inside the drawer.
 */
export default function MainNavbar({
  modules, selectedId, ownerId, onSelectModule, moduleLabel, collapsed, onToggleCollapsed, onOpenDrawer, drawerOpen,
}) {
  const { t } = useTranslation();
  const iconBtn = 'grid h-9 w-9 shrink-0 place-items-center rounded-lg text-slate-600 outline-none transition-colors hover:bg-slate-100 focus-visible:ring-2 focus-visible:ring-brand-primary';
  return (
    <header className="sticky top-0 z-topbar flex h-topbar shrink-0 items-center gap-2 border-b border-line bg-white/90 px-3 shadow-[0_1px_0_rgba(23,32,51,0.02)] backdrop-blur-md sm:px-5 lg:gap-3">
      <div className="flex shrink-0 items-center gap-1.5">
        <button type="button" onClick={onOpenDrawer} aria-label={t('shell.sidebar.open')} aria-expanded={drawerOpen} aria-controls="app-sidebar" className={`${iconBtn} lg:hidden`}>
          <Menu size={20} strokeWidth={1.75} aria-hidden="true" />
        </button>
        <Link to={ROUTES.DASHBOARD} aria-label="WorkSuite" className="flex items-center gap-2.5 rounded-lg px-1 outline-none focus-visible:ring-2 focus-visible:ring-brand-primary">
          <span className="grid h-8 w-8 place-items-center rounded-[10px] bg-gradient-to-br from-brand-blue via-brand-primary to-brand-violet shadow-[0_4px_12px_-2px_rgba(79,70,229,0.5)]" aria-hidden="true">
            <svg width="17" height="17" viewBox="0 0 24 24" fill="none"><path d="M3 6l4.2 12L12 8l4.8 10L21 6" stroke="#fff" strokeWidth="2.4" strokeLinecap="round" strokeLinejoin="round" /></svg>
          </span>
          <span className="hidden text-[16.5px] font-semibold tracking-tight text-ink sm:block lg:hidden 2xl:block">WorkSuite</span>
        </Link>
        <button
          type="button" onClick={onToggleCollapsed}
          aria-label={collapsed ? t('shell.sidebar.expand') : t('shell.sidebar.collapse')} aria-controls="app-sidebar" aria-expanded={!collapsed}
          className={`${iconBtn} hidden lg:grid`}
        >
          <PanelLeftClose size={18} strokeWidth={1.75} aria-hidden="true" className={`transition-transform duration-nav ease-nav motion-reduce:transition-none ${collapsed ? 'rotate-180 rtl:rotate-0' : 'rtl:rotate-180'}`} />
        </button>
      </div>

      <ModuleTabs modules={modules} selectedId={selectedId} ownerId={ownerId} onSelect={onSelectModule} />
      <p className="min-w-0 flex-1 truncate ps-1 text-sm font-semibold text-ink lg:hidden">{moduleLabel}</p>

      <div className="flex shrink-0 items-center gap-0.5">
        <GlobalSearch />
        <Link to="/helpdesk" aria-label={t('shell.topbar.help')} title={t('shell.topbar.help')} className={`${iconBtn} hidden 2xl:grid`}>
          <LifeBuoy size={18} strokeWidth={1.75} aria-hidden="true" />
        </Link>
        <span className="hidden sm:block"><LanguageMenu /></span>
        <NotificationMenu />
        <span className="mx-1.5 hidden h-6 w-px bg-line sm:block" aria-hidden="true" />
        <ProfileDropdown />
      </div>
    </header>
  );
}