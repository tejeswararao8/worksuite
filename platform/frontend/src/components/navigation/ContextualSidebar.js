import { useCallback, useRef, useState, useEffect } from 'react';
import { X } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import ModuleSwitcher from './ModuleSwitcher';
import SidebarNavigationItem from './SidebarNavigationItem';
import SidebarProfile from './SidebarProfile';
import SidebarTooltip from './SidebarTooltip';

/**
 * Level-2 navigation: only the items of the selected module.
 * Expanded 250px, collapsed 76px (icons + tooltips). Below lg it is an off-canvas drawer that also hosts the module switcher.
 */
export default function ContextualSidebar({
  module, modules, ownerId, collapsed, mobileOpen, onCloseMobile, onSelectModule, activeItemId,
}) {
  const { t } = useTranslation();
  const [tip, setTip] = useState(null);
  const timer = useRef(null);
  const rtl = typeof document !== 'undefined' && document.documentElement.dir === 'rtl';
  const showTip = useCallback((el, label) => { clearTimeout(timer.current); setTip({ label, rect: el.getBoundingClientRect(), rtl }); }, [rtl]);
  const hideTip = useCallback(() => { timer.current = setTimeout(() => setTip(null), 80); }, []);
  useEffect(() => () => clearTimeout(timer.current), []);
  useEffect(() => { setTip(null); }, [collapsed, module?.id]);

  if (!module) return null;
  const Icon = module.icon;
  const moduleLabel = t(`shell.modules.${module.id}`);

  return (
    <aside
      id="app-sidebar"
      aria-label={moduleLabel}
      className={`fixed inset-y-0 start-0 z-sidebar flex h-screen w-[min(88vw,300px)] flex-col border-e border-nav-line bg-nav-bg bg-[image:radial-gradient(110%_30%_at_0%_0%,rgba(79,70,229,0.22),transparent_65%)] text-nav-text transition-[width,transform,visibility] duration-nav ease-nav motion-reduce:transition-none lg:relative lg:z-auto lg:h-auto lg:translate-x-0 lg:rtl:translate-x-0 ${
        collapsed ? 'lg:w-sidebar-collapsed' : 'lg:w-sidebar'
      } ${mobileOpen ? 'translate-x-0' : '-translate-x-full rtl:translate-x-full max-lg:invisible'}`}
    >
      {/* Current module identity */}
      <div className={`flex shrink-0 items-center border-b border-nav-line ${collapsed ? 'h-[72px] justify-center' : 'h-[72px] justify-between gap-3 px-5'}`}>
        <div className="flex min-w-0 items-center gap-3">
          <span className="grid h-9 w-9 shrink-0 place-items-center rounded-[10px] bg-gradient-to-br from-brand-blue via-brand-primary to-brand-violet text-white shadow-[0_4px_14px_-2px_rgba(79,70,229,0.55)] ring-1 ring-white/15" aria-hidden="true">
            <Icon size={18} strokeWidth={1.85} className="max-lg:hidden" />
            <svg className="lg:hidden" width="17" height="17" viewBox="0 0 24 24" fill="none"><path d="M3 6l4.2 12L12 8l4.8 10L21 6" stroke="#fff" strokeWidth="2.4" strokeLinecap="round" strokeLinejoin="round" /></svg>
          </span>
          {!collapsed && (
            <div className="min-w-0">
              <p className="text-[10px] font-semibold uppercase tracking-[0.14em] text-nav-muted">WorkSuite</p>
              {/* On small screens the module switcher below already names the module, so the brand name is shown here instead. */}
              <h2 className="truncate text-[15px] font-semibold leading-tight text-nav-strong"><span className="max-lg:hidden">{moduleLabel}</span><span className="lg:hidden">HRMS</span></h2>
            </div>
          )}
        </div>
        {!collapsed && (
          <button type="button" onClick={onCloseMobile} aria-label={t('shell.sidebar.close')}
            className="grid h-8 w-8 place-items-center rounded-lg text-nav-text outline-none transition-colors hover:bg-nav-hover hover:text-nav-strong focus-visible:ring-2 focus-visible:ring-nav-accent/70 lg:hidden">
            <X size={18} aria-hidden="true" />
          </button>
        )}
      </div>

      <ModuleSwitcher modules={modules} selectedId={module.id} ownerId={ownerId} onSelect={onSelectModule} />

      <nav className={`nav-scroll min-h-0 flex-1 overflow-y-auto overscroll-contain py-3 ${collapsed ? 'px-4' : 'px-3'}`} aria-label={moduleLabel}>
        <ul key={module.id} className="animate-pop space-y-1">
          {module.items.map((item) => {
            const label = t(`shell.nav.${item.id}`);
            return (
              <li key={item.id}>
                <SidebarNavigationItem
                  item={item} label={label} rail={collapsed} active={activeItemId === item.id} onNavigate={() => { setTip(null); onCloseMobile(); }}
                  {...(collapsed ? {
                    onPointerEnter: (e) => showTip(e.currentTarget, label), onPointerLeave: hideTip,
                    onFocus: (e) => showTip(e.currentTarget, label), onBlur: hideTip,
                  } : {})}
                />
              </li>
            );
          })}
        </ul>
      </nav>

      <SidebarProfile collapsed={collapsed} />
      <SidebarTooltip tip={collapsed ? tip : null} />
    </aside>
  );
}