import { useCallback, useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import SidebarFlyout from './SidebarFlyout';
import SidebarGroup from './SidebarGroup';
import SidebarItem from './SidebarItem';

/**
 * The scrollable navigation area: captioned sections containing flat links and expandable groups.
 * In collapsed mode every entry becomes an icon with a tooltip (single links) or flyout menu (groups).
 */
export default function SidebarNavigation({ collapsed, sections, activeId, activeGroupId, onNavigate }) {
  const { t } = useTranslation();
  const [openGroups, setOpenGroups] = useState(() => new Set(activeGroupId ? [activeGroupId] : []));
  const [flyout, setFlyout] = useState(null);
  const timer = useRef(null);
  const rtl = typeof document !== 'undefined' && document.documentElement.dir === 'rtl';

  // Keep the group containing the current page expanded.
  useEffect(() => {
    if (!activeGroupId) return;
    setOpenGroups((prev) => (prev.has(activeGroupId) ? prev : new Set(prev).add(activeGroupId)));
  }, [activeGroupId]);

  const toggleGroup = (id) => setOpenGroups((prev) => {
    const next = new Set(prev);
    if (next.has(id)) next.delete(id); else next.add(id);
    return next;
  });

  const show = useCallback((el, payload) => {
    clearTimeout(timer.current);
    setFlyout({ ...payload, rect: el.getBoundingClientRect(), rtl });
  }, [rtl]);
  const hide = useCallback(() => { timer.current = setTimeout(() => setFlyout(null), 110); }, []);
  const keep = useCallback(() => clearTimeout(timer.current), []);
  useEffect(() => () => clearTimeout(timer.current), []);
  useEffect(() => { if (!collapsed) setFlyout(null); }, [collapsed]);
  useEffect(() => {
    if (!flyout) return undefined;
    const onKey = (e) => { if (e.key === 'Escape') setFlyout(null); };
    document.addEventListener('keydown', onKey);
    return () => document.removeEventListener('keydown', onKey);
  }, [flyout]);

  const afterNavigate = () => { setFlyout(null); onNavigate?.(); };
  const target = (e) => e.currentTarget;

  const railItem = (item) => (
    <SidebarItem
      item={item} level="rail" label={t(`shell.nav.${item.id}`)} active={activeId === item.id} onNavigate={afterNavigate}
      onPointerEnter={(e) => show(target(e), { single: item })} onPointerLeave={hide}
      onFocus={(e) => show(target(e), { single: item })} onBlur={hide}
    />
  );

  const railGroup = (group) => {
    const hasActive = group.id === activeGroupId;
    const Icon = group.icon;
    return (
      <button
        type="button"
        aria-haspopup="true"
        aria-expanded={flyout?.group?.id === group.id}
        aria-label={t(`shell.groups.${group.id}`)}
        onPointerEnter={(e) => show(target(e), { group })} onPointerLeave={hide}
        onClick={(e) => (flyout?.group?.id === group.id ? setFlyout(null) : show(target(e), { group }))}
        onFocus={(e) => show(target(e), { group })}
        className={`relative mx-auto grid h-10 w-10 place-items-center rounded-lg outline-none transition-colors duration-150 focus-visible:ring-2 focus-visible:ring-nav-accent/70 ${
          hasActive ? 'bg-nav-active text-nav-accent' : 'text-nav-muted hover:bg-nav-hover hover:text-nav-strong'
        }`}
      >
        {hasActive && <span className="absolute inset-y-1.5 -start-4 w-[3px] rounded-e-full bg-nav-accent" aria-hidden="true" />}
        <Icon size={18} strokeWidth={1.75} aria-hidden="true" />
      </button>
    );
  };

  return (
    <nav className={`nav-scroll min-h-0 flex-1 overflow-y-auto overscroll-contain pb-3 pt-3 ${collapsed ? 'px-4' : 'px-3'}`} aria-label={t('shell.sidebar.main')}>
      {sections.map((section, si) => {
        const captionId = `nav-caption-${section.id}`;
        return (
          <div key={section.id} className={si === 0 ? '' : collapsed ? 'mt-2.5 border-t border-nav-line pt-2.5' : 'mt-5'}>
            {!collapsed && (
              <h2 id={captionId} className="mb-1.5 px-3 text-[10.5px] font-semibold uppercase tracking-[0.09em] text-nav-muted">{t(section.captionKey)}</h2>
            )}
            <ul className="space-y-0.5" aria-labelledby={collapsed ? undefined : captionId}>
              {section.groups.flatMap((group) => {
                const single = group.items.length === 1 ? group.items[0] : null;
                if (section.flat) {
                  return group.items.map((item) => (
                    <li key={item.id}>
                      {collapsed ? railItem(item)
                        : <SidebarItem item={item} label={t(`shell.nav.${item.id}`)} active={activeId === item.id} onNavigate={afterNavigate} />}
                    </li>
                  ));
                }
                return [(
                  <li key={group.id}>
                    {collapsed ? (single ? railItem(single) : railGroup(group))
                      : single ? <SidebarItem item={single} label={t(`shell.nav.${single.id}`)} active={activeId === single.id} onNavigate={afterNavigate} />
                        : (
                          <SidebarGroup
                            group={group} open={openGroups.has(group.id)} onToggle={() => toggleGroup(group.id)}
                            activeId={activeId} hasActive={group.id === activeGroupId} onNavigate={afterNavigate}
                          />
                        )}
                  </li>
                )];
              })}
            </ul>
          </div>
        );
      })}
      <SidebarFlyout flyout={collapsed ? flyout : null} activeId={activeId} onEnter={keep} onLeave={hide} onNavigate={afterNavigate} />
    </nav>
  );
}