import { useCallback, useEffect, useMemo, useState } from 'react';
import { useLocation } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../../context/AuthContext';
import { findNavItem, getVisibleModules, isRouteMatch } from '../../constants/navigation';
import { useMediaQuery } from '../../hooks/useMediaQuery';
import storageService from '../../services/storageService';
import ContextualSidebar from '../navigation/ContextualSidebar';
import MainNavbar from '../navigation/MainNavbar';
import MobileNavigationDrawer from '../navigation/MobileNavigationDrawer';
import PageTitle from './PageTitle';

/**
 * Authenticated application shell with two-level navigation:
 *   main navbar (modules)  +  contextual sidebar (items of the selected module).
 *
 * The URL is the source of truth: the module that owns the current route is selected automatically
 * (including on refresh and back/forward). Clicking another module in the navbar only previews that
 * module's sidebar; the page does not change until a sidebar item is chosen, and the preview is
 * dropped as soon as the location changes.
 */
export default function AppLayout({ children }) {
  const location = useLocation();
  const { pathname, state } = location;
  const { t } = useTranslation();
  const { user } = useAuth();
  const isDesktop = useMediaQuery('(min-width: 1024px)');
  const [collapsedPref, setCollapsedPref] = useState(() => storageService.getSidebarCollapsed());
  const [mobileOpen, setMobileOpen] = useState(false);
  const [preview, setPreview] = useState(null);

  const modules = useMemo(() => getVisibleModules(user), [user]);
  const current = findNavItem(pathname, state?.navId);
  const ownerId = current && modules.some((m) => m.id === current.moduleId) ? current.moduleId : null;
  const selectedId = preview && modules.some((m) => m.id === preview) ? preview : ownerId || modules[0]?.id;
  const selected = modules.find((m) => m.id === selectedId);
  const activeItem = selected?.items.find((i) => isRouteMatch(pathname, i.to));

  const moduleLabel = selected ? t(`shell.modules.${selected.id}`) : 'WorkSuite';
  const ownerLabel = ownerId ? t(`shell.modules.${ownerId}`) : moduleLabel;
  const title = current ? t(`shell.nav.${current.id}`) : 'WorkSuite';
  // Chat manages its own full-height layout; My Workspace pages render their own header (title, description, actions).
  const flush = pathname.startsWith('/chat');
  const ownHeader = flush || ['/dashboard', '/profile', '/attendance', '/leave'].includes(pathname);

  useEffect(() => { setPreview(null); setMobileOpen(false); }, [location.key]);
  useEffect(() => { if (isDesktop) setMobileOpen(false); }, [isDesktop]);

  const toggleCollapsed = useCallback(() => {
    setCollapsedPref((c) => { storageService.setSidebarCollapsed(!c); return !c; });
  }, []);
  const closeMobile = useCallback(() => setMobileOpen(false), []);
  const openMobile = useCallback(() => setMobileOpen(true), []);
  const selectModule = useCallback((id) => setPreview(id === ownerId ? null : id), [ownerId]);

  return (
    <div className="flex h-screen flex-col overflow-hidden bg-canvas text-ink">
      <MainNavbar
        modules={modules} selectedId={selectedId} ownerId={ownerId} onSelectModule={selectModule} moduleLabel={moduleLabel}
        collapsed={collapsedPref} onToggleCollapsed={toggleCollapsed} onOpenDrawer={openMobile} drawerOpen={mobileOpen}
      />
      <div className="flex min-h-0 flex-1">
        <ContextualSidebar
          module={selected} modules={modules} ownerId={ownerId}
          collapsed={isDesktop && collapsedPref} mobileOpen={mobileOpen} onCloseMobile={closeMobile}
          onSelectModule={selectModule} activeItemId={activeItem?.id}
        />
        <MobileNavigationDrawer open={mobileOpen} onClose={closeMobile} containerId="app-sidebar" />
        <main id="main-content" className={`app-scroll min-h-0 min-w-0 flex-1 ${flush ? 'overflow-hidden' : 'overflow-y-auto'}`}>
          <div className={flush ? 'h-full' : 'mx-auto w-full max-w-[1600px] p-4 sm:p-6 lg:p-8'}>
            <PageTitle title={title} moduleLabel={ownerLabel} hidden={ownHeader} />
            {children}
          </div>
        </main>
      </div>
    </div>
  );
}