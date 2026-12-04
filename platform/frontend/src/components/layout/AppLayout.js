import { useCallback, useEffect, useState } from 'react';
import { useLocation } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { findNavItem, NAV_CONFIG } from '../../constants/navigation';
import { useMediaQuery } from '../../hooks/useMediaQuery';
import storageService from '../../services/storageService';
import AppSidebar from './AppSidebar';
import AppTopbar from './AppTopbar';
import MobileNavigationDrawer from './MobileNavigationDrawer';

/**
 * Authenticated application shell: sidebar + top bar + scrolling content area.
 * The shell owns the viewport height (h-screen) so only the content area scrolls.
 */
export default function AppLayout({ children }) {
  const { pathname, state } = useLocation();
  const { t } = useTranslation();
  const isDesktop = useMediaQuery('(min-width: 1024px)');
  const [collapsedPref, setCollapsedPref] = useState(() => storageService.getSidebarCollapsed());
  const [mobileOpen, setMobileOpen] = useState(false);

  const current = findNavItem(pathname, state?.navId);
  const group = current ? NAV_CONFIG.find((g) => g.id === current.groupId) : null;
  // Chat manages its own full-height layout, so it gets an unpadded, non-scrolling content area.
  const flush = pathname.startsWith('/chat');
  const title = current ? t(`shell.nav.${current.id}`) : 'WorkSuite';

  useEffect(() => { setMobileOpen(false); }, [pathname]);
  useEffect(() => { if (isDesktop) setMobileOpen(false); }, [isDesktop]);

  const toggleCollapsed = useCallback(() => {
    setCollapsedPref((c) => { storageService.setSidebarCollapsed(!c); return !c; });
  }, []);
  const closeMobile = useCallback(() => setMobileOpen(false), []);
  const openMobile = useCallback(() => setMobileOpen(true), []);

  return (
    <div className="flex h-screen overflow-hidden bg-canvas text-slate-800">
      <AppSidebar
        collapsed={isDesktop && collapsedPref}
        onToggleCollapsed={toggleCollapsed}
        mobileOpen={mobileOpen}
        onCloseMobile={closeMobile}
        activeId={current?.id}
        activeGroupId={current?.groupId}
      />
      <MobileNavigationDrawer open={mobileOpen} onClose={closeMobile} containerId="app-sidebar" />
      <div className="flex min-w-0 flex-1 flex-col">
        <AppTopbar title={title} groupId={group?.id} groupSingle={group?.items.length === 1} onOpenDrawer={openMobile} drawerOpen={mobileOpen} />
        <main id="main-content" className={`app-scroll min-h-0 flex-1 ${flush ? 'overflow-hidden' : 'overflow-y-auto'}`}>
          <div className={flush ? 'h-full' : 'mx-auto w-full max-w-[1600px] p-4 sm:p-6 lg:p-8'}>{children}</div>
        </main>
      </div>
    </div>
  );
}