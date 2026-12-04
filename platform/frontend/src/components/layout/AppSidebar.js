import { ChevronLeft } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../../context/AuthContext';
import { getNavSections } from '../../constants/navigation';
import SidebarHeader from './SidebarHeader';
import SidebarNavigation from './SidebarNavigation';
import SidebarProfile from './SidebarProfile';

/**
 * Application sidebar shell. `collapsed` is the effective desktop state (never true on mobile).
 * Below lg it is an off-canvas drawer controlled by `mobileOpen`.
 */
export default function AppSidebar({ collapsed, onToggleCollapsed, mobileOpen, onCloseMobile, activeId, activeGroupId }) {
  const { t } = useTranslation();
  const { user } = useAuth();
  const sections = getNavSections(user);

  return (
    <aside
      id="app-sidebar"
      aria-label={t('shell.sidebar.main')}
      className={`fixed inset-y-0 start-0 z-sidebar flex h-screen w-[min(88vw,296px)] flex-col border-e border-nav-line bg-nav-bg bg-[image:radial-gradient(120%_34%_at_0%_0%,rgba(99,102,241,0.17),transparent_62%)] text-nav-text transition-[width,transform,visibility] duration-nav ease-nav motion-reduce:transition-none lg:relative lg:translate-x-0 lg:rtl:translate-x-0 ${
        collapsed ? 'lg:w-sidebar-collapsed' : 'lg:w-sidebar'
      } ${mobileOpen ? 'translate-x-0' : '-translate-x-full rtl:translate-x-full max-lg:invisible'}`}
    >
      <SidebarHeader collapsed={collapsed} onClose={onCloseMobile} />
      <SidebarNavigation collapsed={collapsed} sections={sections} activeId={activeId} activeGroupId={activeGroupId} onNavigate={onCloseMobile} />
      <SidebarProfile collapsed={collapsed} />

      {/* Edge toggle (desktop): straddles the sidebar border, like the collapse handle in Linear/Rippling. */}
      <button
        type="button"
        onClick={onToggleCollapsed}
        aria-label={collapsed ? t('shell.sidebar.expand') : t('shell.sidebar.collapse')}
        aria-expanded={!collapsed}
        aria-controls="app-sidebar"
        className="absolute -end-3 top-[22px] hidden h-6 w-6 place-items-center rounded-full border border-slate-200 bg-white text-slate-500 shadow-sm outline-none transition-colors hover:border-indigo-300 hover:text-indigo-600 focus-visible:ring-2 focus-visible:ring-indigo-500 lg:grid"
      >
        <ChevronLeft size={14} aria-hidden="true" className={`transition-transform duration-nav ease-nav motion-reduce:transition-none ${collapsed ? 'rotate-180 rtl:rotate-0' : 'rtl:rotate-180'}`} />
      </button>
    </aside>
  );
}